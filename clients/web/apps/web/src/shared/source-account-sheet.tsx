import { useCallback, useEffect, useState } from 'react';
import { AdaptiveSheet, confirmAction, showToast } from '@hentai-park/design-system';
import { api, request, type Source } from '../api.js';
import { pluginText, t } from '../i18n.js';
import { errorMessage } from '../page-ui.js';
import { SourceLoginControls } from '../source-login-controls.js';
import { uuid } from '../uuid.js';

type Row = Record<string, unknown>;

type AccountSpec = {
  type?: string;
  loginUrl?: string;
  registerUrl?: string;
  managedAccount?: boolean;
  fields?: Array<{ key: string; label: string; hint?: string; secret?: boolean; optional?: boolean }>;
};

/** Parses pasted Cookie strings (`k=v; k2=v2`), `Cookie:` HTTP headers, Netscape cookies, or JSON into a clean Record. */
export function parsePastedCredentials(raw: string): Record<string, string> | null {
  const trimmed = raw.trim();
  if (!trimmed) return null;
  try {
    const parsed = JSON.parse(trimmed);
    if (Array.isArray(parsed)) {
      const out: Record<string, string> = {};
      for (const item of parsed) {
        if (item && typeof item === 'object' && typeof item.name === 'string' && typeof item.value === 'string') {
          out[item.name] = item.value;
        }
      }
      if (Object.keys(out).length) return out;
    } else if (parsed && typeof parsed === 'object') {
      const out: Record<string, string> = {};
      for (const [k, v] of Object.entries(parsed)) {
        if (typeof v === 'string' || typeof v === 'number') out[k] = String(v);
      }
      if (Object.keys(out).length) return out;
    }
  } catch {
    /* Not JSON — try Netscape or header format */
  }
  const lines = trimmed.split(/\r?\n/).map((l) => l.trim()).filter(Boolean);
  if (lines.some((l) => l.split('\t').length >= 7)) {
    const out: Record<string, string> = {};
    for (const line of lines) {
      if (line.startsWith('#')) continue;
      const cols = line.split('\t');
      if (cols.length >= 7 && cols[5]) out[cols[5]] = cols[6] ?? '';
    }
    if (Object.keys(out).length) return out;
  }
  const cleaned = trimmed.replace(/^cookie\s*:\s*/i, '');
  const out: Record<string, string> = {};
  for (const part of cleaned.split(';')) {
    const eq = part.indexOf('=');
    if (eq <= 0) continue;
    const k = part.slice(0, eq).trim();
    const v = part.slice(eq + 1).trim();
    if (k) out[k] = v;
  }
  return Object.keys(out).length ? out : null;
}

export function SourceAccountSheet({
  source,
  initialRecord,
  onClose,
  onUpdated,
}: {
  source: string | null;
  initialRecord?: Source;
  onClose: () => void;
  onUpdated?: () => void;
}) {
  const open = Boolean(source);
  const [record, setRecord] = useState<Source | undefined>(initialRecord);
  const [account, setAccount] = useState<Row | undefined>();
  const [managedEnabled, setManagedEnabled] = useState(false);
  const [loading, setLoading] = useState(false);
  const [busy, setBusy] = useState(false);
  const [notice, setNotice] = useState('');
  const [credentials, setCredentials] = useState<Record<string, string>>({});
  const [cookieDraft, setCookieDraft] = useState('');

  useEffect(() => {
    setRecord(initialRecord);
    setAccount(undefined);
    setManagedEnabled(false);
    setNotice('');
    setCredentials({});
    setCookieDraft('');
  }, [source, initialRecord]);

  const reload = useCallback(
    async (signal?: AbortSignal) => {
      if (!source) return;
      const path = '/api/v1/sources/' + encodeURIComponent(source);
      setLoading(true);
      try {
        const latest = await api.source(source, signal);
        if (signal?.aborted) return;
        setRecord(latest);
        const manifest = (latest.manifest ?? {}) as Row;
        const spec = manifest.account as AccountSpec | undefined;
        if (latest.enabled && spec) {
          const [accRes, settingsRes] = await Promise.all([
            request<Row>(path + '/account', { signal }).catch(() => undefined),
            spec.managedAccount === true
              ? request<{ settings: Row }>(path + '/settings', { signal }).catch(() => undefined)
              : Promise.resolve(undefined),
          ]);
          if (signal?.aborted) return;
          if (accRes) {
            setAccount(
              accRes.account && typeof accRes.account === 'object' && !Array.isArray(accRes.account)
                ? (accRes.account as Row)
                : accRes,
            );
          }
          if (settingsRes) {
            setManagedEnabled(settingsRes.settings?.managedAccount === true);
          }
        } else {
          setAccount(undefined);
        }
      } catch (err) {
        if (!signal?.aborted) setNotice(errorMessage(err));
      } finally {
        if (!signal?.aborted) setLoading(false);
      }
    },
    [source],
  );

  useEffect(() => {
    if (!source) return;
    const abort = new AbortController();
    void reload(abort.signal);
    return () => abort.abort();
  }, [source, reload]);

  if (!source) return null;

  const manifest = (record?.manifest ?? {}) as Row;
  const siteName = pluginText(manifest, String(manifest.name ?? source));
  const accountSpec = manifest.account as AccountSpec | undefined;
  const enabled = record?.enabled !== false;

  const isLoggedIn = account?.loggedIn === true;
  const isUnverified = !isLoggedIn && account?.configured === true && account.verified === false;
  const accountName = typeof account?.name === 'string' && account.name.trim() ? account.name.trim() : '';
  const statusLabel = !enabled
    ? t('已停用')
    : isLoggedIn
      ? t('已登录')
      : isUnverified
        ? t('Cookie已保存，账号状态尚未验证')
        : loading && !account
          ? t('正在读取账号状态')
          : t('未登录');

  const notifyChanged = () => {
    window.dispatchEvent(new Event('hp:invalidate'));
    onUpdated?.();
  };

  const enableSource = async () => {
    setBusy(true);
    setNotice('');
    try {
      const res = await api.sourceAction(source, 'enable', { enabled: true });
      if (res.status !== 'completed') throw new Error(t('服务端未确认操作完成'));
      await reload();
      notifyChanged();
    } catch (err) {
      setNotice(errorMessage(err));
    } finally {
      setBusy(false);
    }
  };

  const runAccountOp = async (action: 'logout' | 'managed', enableFlag = true) => {
    setBusy(true);
    setNotice('');
    try {
      const path = '/api/v1/sources/' + encodeURIComponent(source) + '/' + action;
      await request(path, {
        method: 'POST',
        body: JSON.stringify({
          ...(action === 'managed' ? { confirmed: enableFlag, enabled: enableFlag } : {}),
          requestKey: uuid(),
        }),
      });
      await reload();
      notifyChanged();
      showToast(t('账号状态已更新。'), 'success');
    } catch (err) {
      await reload().catch(() => {});
      setNotice(errorMessage(err));
    } finally {
      setBusy(false);
    }
  };

  const submitManualLogin = async () => {
    if (!accountSpec) return;
    let payload: Record<string, string>;
    if (accountSpec.type === 'cookies') {
      const parsed = parsePastedCredentials(cookieDraft);
      if (
        !parsed ||
        Object.keys(parsed).length < 1 ||
        Object.keys(parsed).length > 100 ||
        Object.values(parsed).some((value) => typeof value !== 'string')
      ) {
        setNotice(t('未识别到有效 Cookie，支持粘贴 JSON、Cookie 请求头或 Netscape 格式。'));
        return;
      }
      payload = parsed;
    } else {
      payload = credentials;
    }
    setBusy(true);
    setNotice(t('正在提交…'));
    try {
      const res = await api.sourceAction(source, 'login', { credentials: payload });
      if (res.status !== 'completed') throw new Error(t('服务端未确认操作完成'));
      setCredentials({});
      setCookieDraft('');
      setNotice('');
      await reload();
      notifyChanged();
      showToast(t('登录凭据已保存'), 'success');
    } catch (err) {
      setNotice(errorMessage(err));
    } finally {
      setBusy(false);
    }
  };

  const pasteFromClipboard = async () => {
    try {
      const clip = await navigator.clipboard.readText();
      const parsed = parsePastedCredentials(clip);
      if (!parsed) {
        setNotice(t('剪贴板中未识别到 Cookie 或键值凭据。'));
        return;
      }
      if (accountSpec?.type === 'cookies') {
        setCookieDraft(JSON.stringify(parsed, null, 2));
      } else {
        setCredentials((prev) => ({ ...prev, ...parsed }));
      }
      setNotice('');
      showToast(t('已从剪贴板解析凭据'), 'success');
    } catch {
      setNotice(t('浏览器拒绝读取剪贴板，请直接在输入框内粘贴。'));
    }
  };

  const hasWebLogin = typeof accountSpec?.loginUrl === 'string' && accountSpec.loginUrl.length > 0;
  const hasManualForm = Boolean(accountSpec && (accountSpec.type === 'cookies' || (accountSpec.fields?.length ?? 0) > 0));

  const manualFormBody = hasManualForm ? (
    <form
      className="account-sheet-form"
      onSubmit={(e) => {
        e.preventDefault();
        void submitManualLogin();
      }}
    >
      <div className="account-sheet-manual-head">
        <p className="muted">{t('登录信息会经本实例发送给原站，登录会话会保存在本实例。')}</p>
        <button type="button" className="chip" disabled={busy} onClick={() => void pasteFromClipboard()}>
          {t('从剪贴板解析')}
        </button>
      </div>
      {accountSpec?.type === 'cookies' ? (
        <label>
          <span>{t('Cookie 凭据')}</span>
          <textarea
            aria-label={t('站点Cookie JSON')}
            value={cookieDraft}
            onChange={(e) => setCookieDraft(e.target.value)}
            autoComplete="off"
            spellCheck={false}
            rows={4}
            required
            placeholder="session_id=...; cf_clearance=..."
          />
          <small className="muted">
            {t('支持直接粘贴浏览器 Cookie 字符串、JSON 或 Netscape 格式。登录成功后自动清空输入。')}
          </small>
        </label>
      ) : (
        accountSpec?.fields?.map((field) => (
          <label key={field.key}>
            <span>{pluginText(manifest, field.label)}</span>
            <input
              type={field.secret ? 'password' : 'text'}
              value={credentials[field.key] ?? ''}
              onChange={(e) => setCredentials({ ...credentials, [field.key]: e.target.value })}
              autoComplete="off"
              required={!field.optional}
              placeholder={field.hint ? pluginText(manifest, field.hint) : undefined}
            />
          </label>
        ))
      )}
      <div className="action-row" style={{ margin: 0 }}>
        <button className="primary-link" disabled={busy} type="submit">
          {t('登录站点')}
        </button>
      </div>
    </form>
  ) : null;

  return (
    <AdaptiveSheet
      open={open}
      title={`${siteName} · ${t('站点登录')}`}
      closeLabel={t('关闭')}
      onClose={onClose}
    >
      <div className="account-sheet-body">
        <div className="account-sheet-status-row">
          <p role="status" style={{ margin: 0 }}>
            <strong>{statusLabel}</strong>
            {accountName ? ` · ${accountName}` : ''}
          </p>
          {!enabled ? (
            <button type="button" className="primary-link" disabled={busy} onClick={() => void enableSource()}>
              {t('启用站点')}
            </button>
          ) : null}
        </div>

        {enabled ? (
          <div className="account-sheet-actions">
            {hasWebLogin ? (
              <SourceLoginControls
                source={source}
                onCompleted={() => {
                  void reload()
                    .then(() => notifyChanged())
                    .catch((err) => setNotice(errorMessage(err)));
                }}
              />
            ) : null}
            <button
              type="button"
              className="chip"
              disabled={busy || loading}
              onClick={() =>
                void reload()
                  .then(() => notifyChanged())
                  .catch((err) => setNotice(errorMessage(err)))
              }
            >
              {t('刷新账号状态')}
            </button>
            {typeof accountSpec?.registerUrl === 'string' ? (
              <a className="chip" href={accountSpec.registerUrl} target="_blank" rel="noreferrer">
                {t('前往原站注册自己的账号')}
              </a>
            ) : null}
            {accountSpec?.managedAccount === true ? (
              <button
                type="button"
                className="chip"
                disabled={busy}
                onClick={async () => {
                  if (
                    await confirmAction(
                      t('确认向原站注册专用账号？凭据保存在本实例并用于自动重新登录；失败重试复用同一账号，已有手动账号不会被替换。'),
                    )
                  ) {
                    void runAccountOp('managed', true);
                  }
                }}
              >
                {t(managedEnabled ? '重试专用账号' : '启用专用自动维护账号')}
              </button>
            ) : null}
            {managedEnabled ? (
              <button type="button" className="chip" disabled={busy} onClick={() => void runAccountOp('managed', false)}>
                {t('关闭专用自动维护账号')}
              </button>
            ) : null}
            {isLoggedIn || isUnverified ? (
              <button
                type="button"
                className="chip danger-action"
                disabled={busy}
                onClick={async () => {
                  if (await confirmAction({ title: t('退出站点账号并清理会话') + '？', danger: true })) {
                    void runAccountOp('logout');
                  }
                }}
              >
                {t('退出站点账号并清理会话')}
              </button>
            ) : null}
          </div>
        ) : null}

        {notice ? <p role="status" style={{ margin: 0 }}>{notice}</p> : null}

        {enabled && hasManualForm ? (
          hasWebLogin ? (
            <details className="account-sheet-manual">
              <summary>
                {t('站点登录')} · {t('从剪贴板解析')}
              </summary>
              {manualFormBody}
            </details>
          ) : (
            <div className="account-sheet-manual-open">{manualFormBody}</div>
          )
        ) : null}
      </div>
    </AdaptiveSheet>
  );
}
