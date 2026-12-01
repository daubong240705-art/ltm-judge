'use client';

import { useCallback, useEffect, useRef, useState } from 'react';
import type { AttemptPage } from '@/lib/attempts';
import type { Search } from '@/lib/pagination';
import { outcome } from '@/lib/verdicts';
import { Mascot } from './Mascot';
import { Pager } from './Pager';

const attemptTime = new Intl.DateTimeFormat('en-GB', { timeZone: 'Asia/Ho_Chi_Minh', day: '2-digit', month: '2-digit',
  year: 'numeric', hour: '2-digit', minute: '2-digit', second: '2-digit', hourCycle: 'h23' });
function timestamp(value: string) {
  const parts = Object.fromEntries(attemptTime.formatToParts(new Date(value)).map(part => [part.type, part.value]));
  return `${parts.hour}:${parts.minute}:${parts.second} ${parts.day}/${parts.month}/${parts.year}`;
}
// Bỏ phần "[hex …]" mà các lượt chạy cũ (TCP Byte) đã lưu kèm, chỉ giữ văn bản dễ đọc.
export function withoutHex(value: string | null) {
  return (value ?? '').replace(/ \[hex(?: [0-9a-f]{2})+(?: …)?\]/gi, '');
}

export function AttemptHistory({ slug, endpoint, initial, path, search, live = true }: {
  slug?: string; endpoint?: string; initial: AttemptPage; path: string; search: Search; live?: boolean;
}) {
  const [history, setHistory] = useState(initial);
  const [newEntries, setNewEntries] = useState<string[]>([]);
  const latestId = useRef(initial.latestId);
  const { page, size } = initial.window;
  const [error, setError] = useState('');
  const [busy, setBusy] = useState(false);
  const active = useRef<AbortController | null>(null);

  const refresh = useCallback(async () => {
    if (active.current) return;
    const controller = new AbortController();
    active.current = controller;
    setBusy(true);
    try {
      const url = new URL(endpoint ?? `/api/attempts/${encodeURIComponent(slug ?? '')}`, window.location.origin);
      url.searchParams.set('page', String(page));
      url.searchParams.set('size', size);
      const response = await fetch(url, { cache: 'no-store', signal: controller.signal });
      if (controller.signal.aborted) return;
      if (response.status === 401) {
        setHistory(current => ({ entries: [], window: { ...current.window, total: 0, end: 0, offset: 0, page: 1, pages: 1 } }));
        setError('Phiên đăng nhập đã hết hạn. Vui lòng đăng nhập lại.');
        return;
      }
      if (!response.ok) throw Error();
      const data: AttemptPage = await response.json();
      if (controller.signal.aborted) return;
      if (page === 1 && data.latestId !== latestId.current) {
        const priorIndex = data.entries.findIndex(entry => entry.id === latestId.current);
        setNewEntries((priorIndex < 0 ? data.entries : data.entries.slice(0, priorIndex)).map(entry => entry.id));
      }
      latestId.current = data.latestId;
      setHistory(data);
      setError('');
    } catch {
      if (!controller.signal.aborted) setError('Không tải được lịch sử. Vui lòng thử lại.');
    } finally {
      if (active.current === controller) { active.current = null; setBusy(false); }
    }
  }, [page, size, slug, endpoint]);

  useEffect(() => () => { active.current?.abort(); active.current = null; }, []);
  useEffect(() => {
    if (!live) return;
    const poll = () => { if (!document.hidden) void refresh(); };
    const timer = window.setInterval(poll, 5000);
    document.addEventListener('visibilitychange', poll);
    return () => { window.clearInterval(timer); document.removeEventListener('visibilitychange', poll); };
  }, [live, refresh]);

  return <section className="panel exam-panel" id="attempts" aria-labelledby="attempt-title">
    <header className="section-head exam-head"><div className="line"><Mascot code="TEST" state={history.latestVerdict ? outcome(history.latestVerdict)[1] : 'idle'} />
      <h2 id="attempt-title">Lịch sử giao tiếp</h2></div>
      {live && <button type="button" disabled={busy} onClick={() => void refresh()} aria-label="Làm mới lịch sử" title="Làm mới lịch sử">⟳</button>}
    </header>
    <div className="exam-body">
      {error && <p className="error" role="status">{error}</p>}
      {history.entries.length ? <ol className="attempt-list">{history.entries.map(entry => {
        const [label, tone] = outcome(entry.verdict);
        return <li key={entry.id} className="attempt-card" data-tone={tone} data-new={newEntries.includes(entry.id)}>
          <div className="section-head attempt-head"><span className="verdict">{label}</span>
            <time dateTime={entry.started_at} className="mono">{timestamp(entry.started_at)}</time></div>
          <dl className="attempt-values">{([['Input', entry.input_text], ['Expected', entry.expected_text], ['Submitted', entry.submitted_text]]).map(([name, value]) =>
            <div key={name}><dt>{name}</dt><dd className="mono">{withoutHex(value) || '—'}</dd></div>)}</dl>
        </li>;
      })}</ol> : !error && <p className="empty muted">{live ? 'Chưa có lần kết nối nào — chạy chương trình của bạn với mã câu hỏi ở trên.' : 'Chưa có lần kết nối nào.'}</p>}
      <Pager window={history.window} path={path} search={search} noun="Lượt" pageKey="attemptPage" sizeKey="attemptSize" anchor="attempts" />
    </div>
  </section>;
}
