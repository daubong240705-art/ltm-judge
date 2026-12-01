'use client';

import { useEffect, useState } from 'react';
import { useRouter } from 'next/navigation';
import type { ExamStatus } from '@/lib/exams';
import { examDuration } from '@/lib/exam-time';
import { messageOf, mutate } from './client';

function ExamAction({ id, disabled }: { id?: string; disabled?: boolean }) {
  const router = useRouter();
  const [busy, setBusy] = useState(false);
  const [error, setError] = useState('');
  async function act() {
    if (!window.confirm(id ? 'Nộp bài ngay? Mã câu hỏi sẽ ngừng hoạt động.' :
      'Bạn xác nhận tự làm bài? Đồng hồ 60 phút sẽ bắt đầu ngay và không thể tạm dừng.')) return;
    setBusy(true);
    setError('');
    try {
      if (id) { await mutate('exam-finish', { id }); router.refresh(); }
      else { const result = await mutate('exam-start'); router.push(`/exam/${result.id}`); }
    } catch (failure) {
      setError(messageOf(failure));
      setBusy(false);
    }
  }
  return <div className="line"><button type="button" className="primary" disabled={busy || disabled} onClick={() => void act()}>
    {id ? 'Nộp bài' : 'Bắt đầu'}</button>{error && <span className="error" role="alert">{error}</span>}</div>;
}

export function StartExam() { return <ExamAction />; }

export function ExamControls({ id, initial, isOwner, questions, selected }: { id: string; initial: ExamStatus; isOwner: boolean;
  questions: { position: number; label: string }[]; selected: number }) {
  const router = useRouter();
  const [status, setStatus] = useState(initial);
  const [remaining, setRemaining] = useState(initial.endsAt - initial.serverNow);
  const [error, setError] = useState('');
  useEffect(() => {
    const controller = new AbortController();
    let deadline = performance.now() + initial.endsAt - initial.serverNow;
    let pending = false;
    let waitingForResult = false;
    let checkedAtZero = false;
    async function sync() {
      if (pending || waitingForResult) return;
      pending = true;
      const sent = performance.now();
      try {
        const response = await fetch(`/api/exam/${id}`, { cache: 'no-store', signal: controller.signal });
        if (response.status === 401 || response.status === 404) {
          waitingForResult = true;
          router.refresh();
          return;
        }
        if (!response.ok) throw Error();
        const current: ExamStatus = await response.json();
        if (controller.signal.aborted) return;
        const received = performance.now();
        deadline = (sent + received) / 2 + current.endsAt - current.serverNow;
        setRemaining(Math.max(0, deadline - received));
        setStatus(current);
        setError('');
        if (current.status !== 'active') { waitingForResult = true; router.refresh(); }
      } catch {
        if (!controller.signal.aborted) setError('Chưa đồng bộ được với máy chủ. Đang thử lại.');
      } finally { pending = false; }
    }
    const visible = () => { if (!document.hidden) void sync(); };
    void sync();
    const poll = window.setInterval(visible, 5000);
    const clock = window.setInterval(() => {
      const milliseconds = Math.max(0, deadline - performance.now());
      setRemaining(milliseconds);
      if (!milliseconds && !checkedAtZero) { checkedAtZero = true; void sync(); }
    }, 200);
    document.addEventListener('visibilitychange', visible);
    return () => {
      controller.abort();
      window.clearInterval(poll);
      window.clearInterval(clock);
      document.removeEventListener('visibilitychange', visible);
    };
  }, [id, initial.endsAt, initial.serverNow, router]);

  return <div className="panel timed-toolbar">
    <div className="section-head line"><div className="line"><span>Thời gian còn lại</span>
      <strong className="mono timed-countdown" role="timer" data-tone={remaining <= 60000 ? 'critical' : remaining <= 600000 ? 'warning' : 'normal'}>
        {examDuration(remaining, Math.ceil)}</strong><strong>Điểm: {status.score}/10</strong></div>
      {isOwner && <ExamAction id={id} disabled={status.status !== 'active'} />}</div>
    {error && <p className="error" role="status">{error}</p>}
    <QuestionLinks id={id} questions={questions} selected={selected} accepted={status.accepted} />
  </div>;
}

export function QuestionLinks({ id, questions, selected, accepted }: { id: string; questions: { position: number; label: string }[];
  selected: number; accepted: number[] }) {
  return <nav className="line timed-questions" aria-label="Các câu kiểm tra">{questions.map(question =>
    <a className="button" key={question.position} href={`/exam/${id}?question=${question.position}`} aria-current={question.position === selected ? 'page' : undefined}>
      Câu {question.position} · {question.label} {accepted.includes(question.position) && <span className="success" aria-label="Đã AC">✓</span>}
    </a>)}</nav>;
}
