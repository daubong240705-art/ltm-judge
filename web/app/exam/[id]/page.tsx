import Link from 'next/link';
import { notFound, redirect } from 'next/navigation';
import { AttemptHistory } from '@/components/AttemptHistory';
import { Discussion } from '@/components/Discussion';
import { ExamControls, QuestionLinks } from '@/components/ExamControls';
import { Mascot } from '@/components/Mascot';
import { ProblemStatement } from '@/components/ProblemStatement';
import { viewer } from '@/lib/account';
import { examHistoryPage } from '@/lib/attempts';
import { examDuration } from '@/lib/exam-time';
import { examDetail } from '@/lib/exams';
import { pageSize, param, type Search } from '@/lib/pagination';
import { problemGroup } from '@/lib/problem-groups';

export default async function ExamDetailPage({ params, searchParams }: { params: Promise<{ id: string }>; searchParams: Promise<Search> }) {
  const user = await viewer();
  if (!user) redirect('/login');
  const { id } = await params;
  const detail = await examDetail(id, user);
  if (!detail) notFound();
  const { exam, questions, isOwner } = detail;
  const search = await searchParams;
  const selected = questions.find(question => question.position === Number(param(search, 'question'))) ?? questions[0];
  if (!selected) notFound();
  const active = exam.status === 'active';
  const path = `/exam/${id}`;
  const size = pageSize(param(search, 'attemptSize'));
  const page = param(search, 'attemptPage');
  const history = await examHistoryPage(id, selected.position, Number(page), size);
  const accepted = questions.filter(question => question.first_ac_at).map(question => question.position);
  const tabs = questions.map(question => ({ position: question.position, label: problemGroup(question.variant, question.port).label }));
  const group = problemGroup(selected.variant, selected.port);
  return <div className="exam-page timed-page">
    <nav className="breadcrumb line" aria-label="Đường dẫn"><Link className="button quiet" href="/exam">Kiểm tra</Link><span aria-hidden="true">›</span>
      <span aria-current="page">{active ? 'Đang làm bài' : 'Kết quả'}</span></nav>
    {active ? <ExamControls id={id} initial={{ status: exam.status, endsAt: exam.ends_at.getTime(), serverNow: exam.server_now.getTime(),
      score: accepted.length * 2, accepted }} isOwner={isOwner} questions={tabs} selected={selected.position} /> : <>
      <section className="panel timed-intro"><div className="line"><Mascot code="LEAD" /><h1>Kết quả: {exam.score}/10</h1></div>
        <p>{exam.status === 'expired' ? 'Hết giờ' : 'Đã nộp bài'} · Thời gian làm: <strong>{examDuration(exam.finished_at!.getTime() - exam.started_at.getTime())}</strong></p>
        <div className="table-wrap"><table><thead><tr><th>Câu</th><th>Kết quả</th><th>AC đầu tiên</th><th>Lượt chạy</th><th>Luyện tập</th></tr></thead>
          <tbody>{questions.map(question => <tr key={question.id}><th scope="row">Câu {question.position}</th>
            <td>{question.first_ac_at ? 'AC' : 'Chưa AC'}</td><td>{question.first_ac_at ? `+${examDuration(question.first_ac_at.getTime() - exam.started_at.getTime())}` : '—'}</td>
            <td>{question.run_count}</td><td><Link href={`/problems/${encodeURIComponent(question.slug)}`}>{question.title}</Link></td></tr>)}</tbody></table></div>
      </section>
      <QuestionLinks id={id} questions={tabs} selected={selected.position} accepted={accepted} />
    </>}
    <div><span className="tag protocol-pill" data-protocol={group.protocol}>{group.label}</span><h2>Câu {selected.position} · {selected.title}</h2></div>
    <ProblemStatement problem={selected} code={active ? selected.q_code : null} studentCode={user.student_code}
      unavailable={active ? undefined : 'Bài kiểm tra đã kết thúc'} />
    <AttemptHistory key={`${id}:${selected.position}:${page}:${size}:${active}`} endpoint={`/api/exam/${id}?position=${selected.position}`}
      path={path} search={search} initial={history} live={active} />
    {!active && <Discussion type="comment" scopeId={selected.problem_id} path={path} search={search} user={user} />}
  </div>;
}
