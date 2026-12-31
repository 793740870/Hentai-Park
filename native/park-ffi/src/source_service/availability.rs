use super::*;
use serde_json::{json, Value};
use std::collections::{HashMap, HashSet};

#[derive(Clone, Copy, PartialEq)]
enum Outcome {
    Available,
    Attention,
    Unsupported,
    Failed,
    Network,
    Uncertain,
}

// QuickJS 会保留插件错误码，不能把下载流程中的通用 Unavailable 直接作为停用依据。
fn feed_error(error: &Value) -> Outcome {
    let code = error["code"].as_str().unwrap_or_default();
    match code {
        "UNSUPPORTED" | "INCOMPATIBLE" => return Outcome::Unsupported,
        "HTTP" | "NETWORK" | "TIMEOUT" | "PARSE" | "NOT_FOUND" => {}
        // 登录、验证、限流、本地存储和未知插件错误都需要用户处理。
        _ => return Outcome::Attention,
    }
    if matches!(
        error["diagnostics"]["reason"].as_str(),
        Some("PROXY" | "PRIVATE_ADDRESS" | "FIREWALL_BLOCKED" | "TLS_CERTIFICATE")
    ) {
        return Outcome::Attention;
    }
    // 部分插件仅通过消息参数传递状态码，运行时将参数统一转为字符串。
    let status = [&error["status"], &error["params"]["status"]]
        .into_iter()
        .find_map(|v| v.as_u64().or_else(|| v.as_str()?.parse().ok()));
    match status {
        Some(401 | 402 | 403 | 407 | 423 | 429 | 451 | 511) => Outcome::Attention,
        // 临时网关故障可能同时影响多个站点。允许重试，不据此停用。
        Some(408 | 425 | 500..=599) => Outcome::Uncertain,
        Some(404 | 410) => Outcome::Failed,
        _ => match code {
            "NETWORK" | "TIMEOUT" => Outcome::Network,
            "PARSE" | "NOT_FOUND" => Outcome::Failed,
            _ => Outcome::Attention,
        },
    }
}

impl SourceService {
    fn probe_feed(&self, row: &Value, request: &Request) -> Result<Outcome> {
        let key = row["key"].as_str().ok_or(SourceFailure::Storage)?;
        let call = request.invocation(10);
        let manifest = self.catalog.management_manifest(key, call.clone())?;
        let Some(feeds) = manifest["feeds"].as_array() else {
            return Ok(Outcome::Unsupported);
        };
        // 检测不依赖用户已登录，也不替用户选择分类目录。
        let Some(feed) = feeds
            .iter()
            .filter(|v| v["directory"]["mode"] != "page")
            .min_by_key(|v| {
                if v["key"] == manifest["anonymousDefaultFeed"] {
                    0
                } else if v["key"] == manifest["defaultFeed"] {
                    1
                } else {
                    2
                }
            })
        else {
            return Ok(Outcome::Unsupported);
        };
        let mut options = json!({});
        for option in feed["options"].as_array().into_iter().flatten() {
            if let (Some(name), Some(value)) = (option["key"].as_str(), option.get("default")) {
                options[name] = value.clone();
            }
        }
        let args = [
            feed["key"].clone(),
            json!({"page":1,"offset":0,"options":options,"common":{}}),
        ];
        let response = self.catalog.check_feed(
            key,
            &args,
            call,
            row["sha256"].as_str().filter(|s| !s.is_empty()),
        )?;
        if response["ok"] != true {
            return Ok(feed_error(&response["error"]));
        }
        let page = &response["value"];
        if page["items"].is_array() || page["sections"].is_array() {
            Ok(Outcome::Available)
        } else {
            Ok(Outcome::Failed)
        }
    }

    fn check_one(&self, row: &Value, request: &Request) -> Result<Outcome> {
        use SourceFailure::*;
        let attempt = || match self.probe_feed(row, request) {
            Ok(result) => Ok(result),
            Err(_) if request.cancelled.is_cancelled() => Err(Cancelled),
            Err(Unsupported) => Ok(Outcome::Unsupported),
            // 单站脚本丢失或本地状态损坏不影响其他站点，不作为网络失效依据。
            Err(
                LoginRequired | Configuration | ConfirmationRequired | AccessDenied
                | FirewallBlocked | AddressRejected | Proxy | Limit | Cancelled | Storage
                | Unavailable,
            ) => Ok(Outcome::Attention),
            Err(Network | Connection | Dns | Timeout | ReceiveTimeout) => Ok(Outcome::Network),
            Err(Parse | NotFound) => Ok(Outcome::Failed),
        };
        let first = attempt()?;
        if !matches!(
            first,
            Outcome::Failed | Outcome::Network | Outcome::Uncertain
        ) {
            return Ok(first);
        }
        let second = attempt()?;
        // 只有同类故障连续出现两次才可能停用。复测成功或提示用户操作时以复测为准。
        Ok(match second {
            Outcome::Failed | Outcome::Network if second != first => Outcome::Uncertain,
            _ => second,
        })
    }
}

#[uniffi::export]
impl SourceService {
    /// 仅检测用户本次指定的站点，最多四个并发任务。取消时不提交部分检测结果。
    pub fn check_site_availability(
        &self,
        keys: Vec<String>,
        request: Arc<Request>,
    ) -> Result<Vec<String>> {
        let selected: HashSet<_> = keys.into_iter().collect();
        let registry = self.catalog.management(&plugins::budget(&request))?;
        let rows: Vec<_> = registry["sources"]
            .as_array()
            .ok_or(SourceFailure::Storage)?
            .iter()
            .filter(|row| {
                row["key"]
                    .as_str()
                    .is_some_and(|key| selected.contains(key))
                    && (row["enabled"] != false || row["disabledByCheck"] == true)
            })
            .collect();
        let results = site_batch::run(&request, rows.len(), 4, |index| {
            let row = rows[index];
            Ok((row, self.check_one(row, &request)?))
        })?;
        let online = results
            .iter()
            .any(|(_, outcome)| *outcome == Outcome::Available);
        let mut checks = HashMap::new();
        for (row, result) in results {
            let status = match result {
                Outcome::Available => "available",
                Outcome::Attention => "attention",
                Outcome::Unsupported => "unsupported",
                Outcome::Uncertain => "uncertain",
                Outcome::Network if !online => "uncertain",
                Outcome::Failed | Outcome::Network => "unavailable",
            };
            let key = row["key"].as_str().ok_or(SourceFailure::Storage)?;
            checks.insert(key.to_owned(), (row.clone(), status));
        }
        Ok(self
            .catalog
            .save_site_checks(&checks, &plugins::budget(&request))?)
    }
}
