import { useEffect, useRef, useState } from 'react';
import { showToast } from '@hentai-park/design-system';
import { api, type DownloadTask, type MediaChoiceItem } from '../api.js';
import { navigateClick } from '../app/app-context.js';
import { t } from '../i18n.js';
import { dedupeDownload } from '../native.js';
import { errorMessage, useAsync, useServerVersion } from '../page-ui.js';

export interface MediaDownloadButtonProps {
  source: string;
  workId: string;
  chapterId: string;
  mediaKind: 'video' | 'voice' | 'article';
  navigate: (to: string) => void;
  className?: string;
  mediaChoices?: MediaChoiceItem[];
  activeChoiceId?: string;
  offlineTaskId?: string;
  compact?: boolean;
  label?: string;
  disabled?: boolean;
}

const DownloadIcon = () => (
  <svg width="15" height="15" viewBox="0 0 24 24" fill="none" stroke="currentColor" strokeWidth="2" strokeLinecap="round" strokeLinejoin="round" aria-hidden="true">
    <path d="M12 3v12m0 0-4-4m4 4 4-4" />
    <path d="M4 17v2a2 2 0 0 0 2 2h12a2 2 0 0 0 2-2v-2" />
  </svg>
);

const CheckIcon = () => (
  <svg width="15" height="15" viewBox="0 0 24 24" fill="none" stroke="currentColor" strokeWidth="2.2" strokeLinecap="round" strokeLinejoin="round" aria-hidden="true">
    <path d="M20 6 9 17l-5-5" />
  </svg>
);

export function MediaDownloadButton({
  source,
  workId,
  chapterId,
  mediaKind,
  navigate,
  className = 'chip media-dl-trigger',
  mediaChoices,
  activeChoiceId,
  offlineTaskId,
  compact = false,
  label: customLabel,
  disabled = false,
}: MediaDownloadButtonProps) {
  const [open, setOpen] = useState(false);
  const [busy, setBusy] = useState(false);
  const [justQueued, setJustQueued] = useState<DownloadTask | null>(null);
  const wrapRef = useRef<HTMLDivElement>(null);
  const version = useServerVersion();

  const taskState = useAsync(() => api.downloads({ limit: 100 }), [source, workId, version]);

  const matchingTasks = (taskState.data?.items ?? []).filter(
    (item) =>
      !item.damaged &&
      item.source === source &&
      item.workId === workId &&
      (item.chapterId === chapterId || item.chapterId === '_' || mediaKind === 'article'),
  );

  const activeTask =
    matchingTasks.find((item) => item.chapterId === chapterId && item.status !== 'cancelled') ??
    matchingTasks.find((item) => item.status === 'completed') ??
    matchingTasks.find((item) => item.status === 'running' || item.status === 'queued') ??
    matchingTasks[0] ??
    justQueued;

  useEffect(() => {
    if (!open) return;
    const onPointer = (e: MouseEvent) => {
      if (wrapRef.current && !wrapRef.current.contains(e.target as Node)) setOpen(false);
    };
    const onKey = (e: KeyboardEvent) => {
      if (e.key === 'Escape') setOpen(false);
    };
    document.addEventListener('mousedown', onPointer);
    document.addEventListener('keydown', onKey);
    return () => {
      document.removeEventListener('mousedown', onPointer);
      document.removeEventListener('keydown', onKey);
    };
  }, [open]);

  const enqueue = async (variant = 'original') => {
    if (busy) return;
    setBusy(true);
    try {
      const payload = { source, workId, chapterId, variant };
      const task = await dedupeDownload(payload, () => api.createDownload(payload));
      setJustQueued(task);
      setOpen(false);
      window.dispatchEvent(new Event('hp:invalidate'));
      showToast(t('已加入后台下载队列'), 'success', {
        actionLabel: t('查看下载'),
        onAction: () => navigate('/downloads'),
      });
    } catch (err) {
      showToast(errorMessage(err), 'danger');
    } finally {
      setBusy(false);
    }
  };

  const completedTaskId = activeTask?.status === 'completed' ? activeTask.taskId : offlineTaskId;
  const isRunning = activeTask?.status === 'running' || activeTask?.status === 'queued';
  const isFailed = activeTask?.status === 'failed' || activeTask?.status === 'paused';
  const progressPct =
    activeTask && activeTask.totalCount > 0
      ? Math.min(99, Math.round((activeTask.completedCount / activeTask.totalCount) * 100))
      : 0;

  const hasVideoChoices = mediaKind === 'video' && (mediaChoices?.length ?? 0) > 1;
  const hasCompletedMenu = Boolean(completedTaskId);
  const needsMenu = hasCompletedMenu || hasVideoChoices;

  const onPrimaryClick = () => {
    if (busy || disabled) return;
    if (isRunning) {
      navigate('/downloads');
      return;
    }
    if (isFailed && activeTask) {
      setBusy(true);
      void api
        .downloadAction(activeTask.taskId, activeTask.status === 'paused' ? 'resume' : 'retry')
        .then(() => {
          window.dispatchEvent(new Event('hp:invalidate'));
          showToast(t('已恢复后台下载'), 'success');
        })
        .catch((err) => showToast(errorMessage(err), 'danger'))
        .finally(() => setBusy(false));
      return;
    }
    if (needsMenu) {
      setOpen((v) => !v);
      return;
    }
    void enqueue('original');
  };

  let label = customLabel ?? (mediaKind === 'article' && !compact ? t('下载全部内容') : t('下载'));
  if (busy) label = t('正在提交…');
  else if (completedTaskId) label = t('已离线');
  else if (isRunning) label = progressPct > 0 ? `${t('下载中')} ${progressPct}%` : t('下载中');
  else if (isFailed) label = activeTask?.status === 'paused' ? t('继续下载') : t('重试下载');

  return (
    <div ref={wrapRef} className="media-dl-wrap">
      <button
        type="button"
        className={`${className}${completedTaskId ? ' is-downloaded' : ''}${isRunning ? ' is-downloading' : ''}`}
        disabled={disabled || busy}
        aria-expanded={needsMenu ? open : undefined}
        aria-haspopup={needsMenu ? 'menu' : undefined}
        onClick={onPrimaryClick}
      >
        {completedTaskId ? <CheckIcon /> : <DownloadIcon />}
        <span>{label}</span>
      </button>

      {open ? (
        <div className="media-dl-popover" role="menu">
          {completedTaskId ? (
            <>
              <div className="media-dl-popover-head">{t('离线资源已就绪')}</div>
              <a
                role="menuitem"
                className="media-dl-option"
                href={'/offline/' + encodeURIComponent(completedTaskId)}
                onClick={(e) => {
                  setOpen(false);
                  navigateClick(e, navigate, '/offline/' + encodeURIComponent(completedTaskId));
                }}
              >
                <span>{t('使用离线文件打开')}</span>
              </a>
              <a
                role="menuitem"
                className="media-dl-option"
                href={api.downloadExportUrl(completedTaskId, 'raw')}
                download
                onClick={() => setOpen(false)}
              >
                <span>{t('保存文件到本地')}</span>
              </a>
              <a
                role="menuitem"
                className="media-dl-option"
                href="/downloads"
                onClick={(e) => {
                  setOpen(false);
                  navigateClick(e, navigate, '/downloads');
                }}
              >
                <span>{t('查看下载任务')}</span>
              </a>
            </>
          ) : hasVideoChoices && mediaChoices ? (
            <>
              <div className="media-dl-popover-head">{t('选择下载清晰度')}</div>
              {mediaChoices.map((choice) => (
                <button
                  key={choice.id}
                  type="button"
                  role="menuitem"
                  className={`media-dl-option${choice.id === activeChoiceId ? ' is-current' : ''}`}
                  disabled={busy}
                  onClick={() => void enqueue(choice.quality ? `${choice.quality}p` : 'original')}
                >
                  <span>{choice.label}</span>
                  {choice.id === activeChoiceId ? <small>{t('当前播放')}</small> : null}
                </button>
              ))}
            </>
          ) : null}
        </div>
      ) : null}
    </div>
  );
}
