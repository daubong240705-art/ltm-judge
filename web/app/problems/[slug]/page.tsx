import Link from 'next/link';
import { notFound, redirect } from 'next/navigation';
import { AttemptHistory } from '@/components/AttemptHistory';
import { CopyButton, CopyCode } from '@/components/CopyCode';
import { Discussion, type Search } from '@/components/Discussion';
import { Mascot } from '@/components/Mascot';
import { Statement } from '@/components/Statement';
import { viewer } from '@/lib/account';
import { problemHistoryPage } from '@/lib/attempts';
import { pageSize, param } from '@/lib/pagination';
import { getProblem, problemType, storeQuestionCode, statusLabels } from '@/lib/problems';

function Chip({ label, value, unavailable }: { label: string; value?: string | null; unavailable?: string }) {
  return <div className="exam-chip"><span>{label}</span>{value ? <><code>{value}</code><CopyButton label={label} value={value} /></>
    : <span>{unavailable}</span>}</div>;
}

export default async function ProblemPage({ params, searchParams }: { params: Promise<{ slug: string }>; searchParams: Promise<Search> }) {
  const { slug } = await params;
  const user = await viewer();
  if (!user) redirect('/login');
  const problem = await getProblem(slug, user);
  if (!problem) notFound();
  const { content, port, variant } = problem;
  const search = await searchParams;
  const path = `/problems/${encodeURIComponent(slug)}`;
  const attemptPage = Number(param(search, 'attemptPage'));
  const attemptSize = pageSize(param(search, 'attemptSize'));
  const [code, initial] = await Promise.all([
    problem.status === 'published' ? storeQuestionCode(user, problem) : null,
    problemHistoryPage(user.id, slug, attemptPage, attemptSize),
  ]);
  const host = process.env.EXAM_PUBLIC_HOST?.trim();
  const javaFiles = [content.model, ...(variant.startsWith('rmi-') ? content.starter?.files.filter(file => file.path.startsWith('RMI/')) ?? [] : [])];
  return <div className="exam-page">
    <nav className="breadcrumb line" aria-label="Đường dẫn"><Link className="button quiet" href="/problems">Bài tập</Link><span aria-hidden="true">›</span>
      <span aria-current="page">{problem.title}</span></nav>
    <div className="line problem-tags"><span className="tag">{problemType(variant)}</span>
      {problem.status !== 'published' && <span className="tag">{statusLabels[problem.status]}</span>}</div>
    <h1>{problem.title}</h1>
    <article className="panel exam-panel" aria-labelledby="statement-title">
      <header className="section-head exam-head"><div className="line"><Mascot code="BA" /><h2 id="statement-title">Nội dung</h2></div>
        <div className="line exam-chips"><Chip label="Mã câu hỏi" value={code} unavailable="Đề chưa công bố" />
          <Chip label="Exam Server" value={host} unavailable="Chưa cấu hình" />{port && <Chip label="Cổng" value={String(port)} />}</div>
      </header>
      <div className="exam-body statement-body">
        {!user.student_code && <p><Link href="/profile">Cập nhật mã sinh viên</Link> để Exam Server nhận diện bạn.</p>}
        <Statement markdown={content.statementMarkdown} fallback={content.task} ips={content.ips} />
        {host && port && content.service && variant.startsWith('ws-') && <p>WSDL luyện thi: <CopyCode value={`http://${host}:${port}/JNPWS/${content.service}?wsdl`} /></p>}
        {content.service && variant.startsWith('rmi-') && <p>Tên đăng ký RMI: <CopyCode value={content.service} /></p>}
        {javaFiles.map(file => file && <details key={file.path}><summary>Mẫu lớp Java · {file.path}</summary><CopyCode block value={file.source} /></details>)}
      </div>
    </article>
    <AttemptHistory key={`${slug}:${param(search, 'attemptPage') ?? ''}:${attemptSize}`} slug={slug} path={path} search={search} initial={initial} />
    {problem.status === 'published' && <section className="panel community-panel" id="discussion">
      <header className="line"><Mascot code="BA" /><h2>Bình luận</h2></header>
      <Discussion type="comment" scopeId={problem.problem_id} path={path} search={search} user={user} />
    </section>}
  </div>;
}
