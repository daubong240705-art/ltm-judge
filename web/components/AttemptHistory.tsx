'use client';

import { useCallback, useEffect, useRef, useState } from 'react';
import type { AttemptHistory as History } from '@/lib/attempts';
import { outcome } from '@/lib/verdicts';
import { Mascot } from './Mascot';

const attemptTime = new Intl.DateTimeFormat('en-GB', { timeZone: 'Asia/Ho_Chi_Minh', day: '2-digit', month: '2-digit',
  year: 'numeric', hour: '2-digit', minute: '2-digit', second: '2-digit', fractionalSecondDigits: 3, hourCycle: 'h23' });
function timestamp(value: string) {
  const parts = Object.fromEntries(attemptTime.formatToParts(new Date(value)).map(part => [part.type, part.value]));
  return `${parts.hour}:${parts.minute}:${parts.second}.${parts.fractionalSecond} ${parts.day}/${parts.month}/${parts.year}`;
}

export function AttemptHistory({ slug, initial }: { slug: string; initial: History }) {
  const [history, setHistory] = useState(initial);
  const [cursor, setCursor] = useState<string | null>(null);
  const [latestVerdict, setLatestVerdict] = useState<string | undefined>(initial.entries[0]?.verdict);
  const [error, setError] = useState('');
  const [busy, setBusy] = useState(false);
  const active = useRef<AbortController | null>(null);

  const refresh = useCallback(async (before: string | null, verdictOnly = false) => {
    if (active.current) return;
    const controller = new AbortController();
    active.current = controller;
    setBusy(true);
    try {
      const endpoint = `/api/attempts/${encodeURIComponent(slug)}`;
      const response = await fetch(before ? `${endpoint}?before=${encodeURIComponent(before)}` : endpoint, { cache: 'no-store', signal: controller.signal });
      if (controller.signal.aborted) return;
      if (response.status === 401) {
        setHistory({ entries: [], next: null });
        setCursor(null);
        setLatestVerdict(undefined);
        setError('Phiên đăng nhập đã hết hạn. Vui lòng đăng nhập lại.');
        return;
      }
      if (!response.ok) throw Error();
      const data: History = await response.json();
      if (controller.signal.aborted) return;
      if (!verdictOnly) { setHistory(data); setCursor(before); }
      if (!before) setLatestVerdict(data.entries[0]?.verdict);
      setError('');
    } catch {
      if (!controller.signal.aborted) setError('Không tải được lịch sử. Vui lòng thử lại.');
    } finally {
      if (active.current === controller) { active.current = null; setBusy(false); }
    }
  }, [slug]);

  useEffect(() => () => { active.current?.abort(); active.current = null; }, []);
  useEffect(() => {
    const poll = () => { if (!document.hidden) void refresh(null, cursor !== null); };
    const timer = window.setInterval(poll, 5000);
    document.addEventListener('visibilitychange', poll);
    return () => { window.clearInterval(timer); document.removeEventListener('visibilitychange', poll); };
  }, [cursor, refresh]);

  return <section className="panel exam-panel" aria-labelledby="attempt-title">
    <header className="section-head exam-head"><div className="line"><Mascot code="TEST" state={latestVerdict ? outcome(latestVerdict)[1] : 'idle'} />
      <h2 id="attempt-title">Lịch sử giao tiếp</h2></div>
      <button type="button" disabled={busy} onClick={() => void refresh(cursor)} aria-label="Làm mới lịch sử" title="Làm mới lịch sử">⟳</button>
    </header>
    <div className="exam-body">
      {error && <p className="error" role="status">{error}</p>}
      {history.entries.length ? <ol className="attempt-list">{history.entries.map(entry => {
        const [label, tone] = outcome(entry.verdict);
        return <li key={entry.id} className="attempt-card" data-tone={tone}>
          <div className="section-head attempt-head"><span className="verdict">{label}</span>
            <time dateTime={entry.started_at} className="mono">{timestamp(entry.started_at)}</time></div>
          <dl className="attempt-values">{([['Input', entry.input_text], ['Expected', entry.expected_text], ['Submitted', entry.submitted_text]]).map(([name, value]) =>
            <div key={name}><dt>{name}</dt><dd className="mono">{value || '—'}</dd></div>)}</dl>
        </li>;
      })}</ol> : !error && <p className="empty muted">Chưa có lần kết nối nào — chạy chương trình của bạn với mã câu hỏi ở trên.</p>}
      {(cursor || history.next) && <div className="line pagination">
        {cursor && <button type="button" disabled={busy} onClick={() => void refresh(null)}>Về lượt mới nhất</button>}
        {history.next && <button type="button" disabled={busy} onClick={() => void refresh(history.next)}>Xem lượt cũ hơn</button>}
      </div>}
    </div>
  </section>;
}
