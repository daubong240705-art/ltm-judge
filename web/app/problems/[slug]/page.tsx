import Link from 'next/link';
import { notFound, redirect } from 'next/navigation';
import { AttemptHistory } from '@/components/AttemptHistory';
import { Discussion, type Search } from '@/components/Discussion';
import { ProblemStatement } from '@/components/ProblemStatement';
import { viewer } from '@/lib/account';
import { problemHistoryPage } from '@/lib/attempts';
import { pageSize, param } from '@/lib/pagination';
import { getProblem, storeQuestionCode, statusLabels } from '@/lib/problems';
import { problemGroup } from '@/lib/problem-groups';

export default async function ProblemPage({ params, searchParams }: { params: Promise<{ slug: string }>; searchParams: Promise<Search> }) {
  const { slug } = await params;
  const user = await viewer();
  if (!user) redirect('/login');
  const problem = await getProblem(slug, user);
  if (!problem) notFound();
  const group = problemGroup(problem.variant, problem.port);
  const search = await searchParams;
  const path = `/problems/${encodeURIComponent(slug)}`;
  const attemptPage = Number(param(search, 'attemptPage'));
  const attemptSize = pageSize(param(search, 'attemptSize'));
  const [code, initial] = await Promise.all([
    problem.status === 'published' ? storeQuestionCode(user, problem) : null,
    problemHistoryPage(user.id, slug, attemptPage, attemptSize),
  ]);
  return <div className="exam-page">
    <nav className="breadcrumb line" aria-label="Đường dẫn"><Link className="button quiet" href="/problems">Bài tập</Link><span aria-hidden="true">›</span>
      <span aria-current="page">{problem.title}</span></nav>
    <div className="line problem-tags"><span className="tag protocol-pill" data-protocol={group.protocol}>{group.label}</span>
      {problem.status !== 'published' && <span className="tag">{statusLabels[problem.status]}</span>}</div>
    <h1>{problem.title}</h1>
    <ProblemStatement problem={problem} code={code} studentCode={user.student_code} />
    <AttemptHistory key={`${slug}:${param(search, 'attemptPage') ?? ''}:${attemptSize}`} slug={slug} path={path} search={search} initial={initial} />
    {problem.status === 'published' && <Discussion type="comment" scopeId={problem.problem_id} path={path} search={search} user={user} />}
  </div>;
}
