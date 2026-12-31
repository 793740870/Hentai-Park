use super::*;
use serde_json::{json, Value};
use std::collections::{HashMap, HashSet};
use std::sync::atomic::{AtomicUsize, Ordering};

#[derive(Clone, Copy, PartialEq)]
enum Outcome {
    Available,
    Attention,
    Unsupported,
    Failed,
    Network,
    Uncertain,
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
        if response["ok"] == false
            && matches!(
                response["error"]["status"].as_u64(),
                Some(401 | 403 | 407 | 429 | 451)
            )
        {
            return Ok(Outcome::Attention);
        }
        let page = downloads::checked(response)?;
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
                | FirewallBlocked | AddressRejected | Proxy | Limit | Cancelled | Storage,
            ) => Ok(Outcome::Attention),
            Err(Network | Connection | Dns | Timeout | ReceiveTimeout) => Ok(Outcome::Network),
            Err(Parse | NotFound | Unavailable) => Ok(Outcome::Failed),
        };
        let first = attempt()?;
        if !matches!(first, Outcome::Failed | Outcome::Network) {
            return Ok(first);
        }
        let second = attempt()?;
        // 一次网络故障加一次脚本错误不足以确认站点失效。
        Ok(match (first, second) {
            (Outcome::Failed, Outcome::Network) | (Outcome::Network, Outcome::Failed) => {
                Outcome::Uncertain
            }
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
        request.begin_site_batch(rows.len());
        let next = AtomicUsize::new(0);
        let results = std::thread::scope(|scope| -> Result<Vec<_>> {
            let workers: Vec<_> = (0..rows.len().min(4))
                .map(|_| {
                    scope.spawn(|| -> Result<Vec<_>> {
                        let mut checked = Vec::new();
                        while let Some(&row) = rows.get(next.fetch_add(1, Ordering::Relaxed)) {
                            if request.cancelled.is_cancelled() {
                                return Err(SourceFailure::Cancelled);
                            }
                            checked.push((row, self.check_one(row, &request)?));
                            request.finish_site_item();
                        }
                        Ok(checked)
                    })
                })
                .collect();
            let mut all = Vec::new();
            for worker in workers {
                all.extend(worker.join().map_err(|_| SourceFailure::Storage)??);
            }
            Ok(all)
        })?;
        if request.cancelled.is_cancelled() {
            return Err(SourceFailure::Cancelled);
        }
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
