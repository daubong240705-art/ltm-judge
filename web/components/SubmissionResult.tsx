'use client';

import { useEffect, useState } from 'react';
import type { getSubmission, Event } from '@/lib/submissions';
import { outcome } from '@/lib/verdicts';
import { Mascot } from './Mascot';

type Result = Omit<NonNullable<Awaited<ReturnType<typeof getSubmission>>>, 'files'>;
const directions: Record<string,string> = { 'S->C': 'Server → Client', 'C->S': 'Client → Server', system: 'Hệ thống' };

function Timeline({ events }: { events: Event[] }) {
  return <ol className="timeline">{events.map(event => <li key={event.seq} data-failed={event.status === 'error'}>
    <div className="line"><time className="mono">+{event.elapsedMs} ms</time><strong>{directions[event.direction] ?? 'Hệ thống'}</strong>
      <code>{event.step}</code><span className="tag">{event.type}</span></div>
    {event.status === 'error' && <strong className="error">Bước sai · {event.diagnosticCode}</strong>}
    {event.valuePreview && <><small>Dữ liệu</small><pre>{event.valuePreview}</pre></>}
    {event.expectedPreview && <><small>Mong đợi</small><pre>{event.expectedPreview}</pre></>}
    {event.hexPreview && <><small>Hex</small><pre>{event.hexPreview}</pre></>}
    {event.truncated && <small>Dữ liệu hiển thị đã được rút gọn.</small>}
  </li>)}</ol>;
}

export function SubmissionResult({ initial }: { initial: Result }) {
  const [result, setResult] = useState(initial);
  const [error, setError] = useState('');
  const [selected, setSelected] = useState(1);
  const pending = result.status === 'pending' || result.status === 'running';
  useEffect(() => {
    if (!pending) return;
    const controller = new AbortController();
    let timer = 0;
    async function poll() {
      try {
        const res = await fetch(`/api/submissions/${initial.id}`, { cache: 'no-store', signal: controller.signal });
        if (res.status === 404) { setError('Không còn quyền xem kết quả. Hãy kiểm tra phiên đăng nhập.'); return; }
        if (!res.ok) throw Error();
        setResult(await res.json()); setError('');
      } catch { if (!controller.signal.aborted) setError('Chưa cập nhật được kết quả; đang thử lại.'); }
      if (!controller.signal.aborted) timer = window.setTimeout(poll, 1800);
    }
    timer = window.setTimeout(poll, 1000);
    return () => { controller.abort(); window.clearTimeout(timer); };
  }, [initial.id, pending]);

  const [label, pose] = outcome(pending ? result.status : result.verdict ?? result.status);
  const test = result.tests.find(entry => entry.ordinal === selected);
  return <>
    <section className={`panel result-hero result-${pose}`}><Mascot code="TEST" state={pose} /><div aria-live="polite">
      <p className="eyebrow">{result.mode === 'run' ? 'CHẠY THỬ / CA CÔNG KHAI' : 'NỘP BÀI / TOÀN BỘ CA'}</p><h2>{label}</h2>
      {!pending && result.total !== null && <p>{result.passed}/{result.total} ca đạt{result.elapsed !== null && ` · ${result.elapsed} ms`}</p>}
    </div></section>
    {error && <p role="status" className="error">{error}</p>}
    {result.verdict === 'ce' && <section className="panel"><h2>Chẩn đoán javac</h2>
      <pre>{result.compile?.stderr || result.compile?.stdout || 'Không có thông báo chi tiết từ javac.'}</pre>
      {result.compile?.stderrTruncated && <p>Thông báo đã được rút gọn.</p>}</section>}
    {!pending && <div className="result-grid"><section className="panel"><h2>Các ca đã chạy</h2>
      {result.tests.length ? <div className="table-wrap"><table><thead><tr><th>Ca</th><th>Kết quả</th><th>Thời gian</th></tr></thead>
        <tbody>{result.tests.map(entry => <tr key={entry.ordinal}><td><button type="button" aria-pressed={selected === entry.ordinal} onClick={() => setSelected(entry.ordinal)}>
          #{entry.ordinal} · {entry.visibility === 'public' ? 'Công khai' : 'Ẩn'}</button></td>
          <td>{outcome(entry.verdict)[0]}</td><td>{entry.visibility === 'hidden' ? '≈ ' : ''}{entry.elapsed_ms} ms</td></tr>)}</tbody></table></div> : <p>Không có ca nào được chạy.</p>}
      {!!result.tests.length && result.total !== null && result.tests.length < result.total && <small>Dừng sau lỗi đầu tiên; các ca còn lại chưa chạy.</small>}
    </section><section className="panel"><p className="eyebrow">TRACE / CLIENT ↔ SERVER</p><h2>Network Debugger</h2>
      {!test ? <p>Không có sự kiện mạng để hiển thị.</p> : test.visibility === 'hidden' ?
        <p>Ca #{test.ordinal} là ca ẩn. Nội dung gửi/nhận và nhật ký không được hiển thị.</p> : <>
        <p>Ca #{test.ordinal} · <code>{test.diagnostic_code}</code></p>
        {test.public_debug?.events.length ? <Timeline events={test.public_debug.events} /> : <p>Không có sự kiện mạng cho ca này.</p>}
        {test.public_debug?.eventsTruncated && <p>Dòng thời gian đã được rút gọn.</p>}
        {(test.public_debug?.stdout || test.public_debug?.stderr) && <details><summary>Nhật ký chương trình</summary>
          <pre>{[test.public_debug.stdout, test.public_debug.stderr].filter(Boolean).join('\n')}</pre></details>}
      </>}
    </section></div>}
  </>;
}
