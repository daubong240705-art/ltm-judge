import Link from 'next/link';
import { notFound } from 'next/navigation';
import { Mascot } from '@/components/Mascot';
import { WorkspaceEditor } from '@/components/WorkspaceEditor';
import { viewer } from '@/lib/account';
import { db } from '@/lib/db';
import { blankWorkspace, type SourceFile } from '@/lib/files';
import { difficultyLabels, getProblem, questionCode, statusLabels, type Problem } from '@/lib/problems';

const ops: Record<string, string> = { expectCode: 'Client → Server · Gửi định danh', send: 'Server → Client · Gửi dữ liệu',
  expect: 'Client → Server · Trả kết quả', expectClose: 'Client · Kết thúc', repeat: 'Lặp các bước' };

function Steps({ steps }: { steps: Problem['content']['steps'] }) {
  return <ol className="steps">{steps.map((step, index) => <li key={`${step.name}-${index}`}>
    <strong>{step.op === 'call' ? (step.direction === 'request' ? 'Gọi để nhận dữ liệu' : 'Gọi để nộp kết quả') : ops[step.op] ?? step.op}</strong>{' '}
    <code>{step.op === 'call' ? `${step.service}.${step.method}` : step.name}</code>
    {step.type && <span className="tag">{step.type}</span>}
    {step.timeoutMs !== undefined && <small>Giới hạn bước: {step.timeoutMs} ms</small>}
    {step.steps && <Steps steps={step.steps} />}
  </li>)}</ol>;
}

export default async function ProblemPage({ params }: { params: Promise<{ slug: string }> }) {
  const { slug } = await params;
  const user = await viewer();
  const problem = await getProblem(slug, user);
  if (!problem) notFound();
  const { content } = problem;
  const starter = content.starter ?? blankWorkspace;
  const draft = user && (await db.query<{ files: SourceFile[]; main_class: string | null }>(
    'SELECT files,main_class FROM drafts WHERE user_id=$1 AND problem_version_id=$2', [user.id, problem.id])).rows[0];
  const identity = user?.student_code && `${user.student_code};${questionCode(user, problem)}`;
  const ips = content.ips ?? (process.env.EXAM_IPS || '203.162.10.109,36.50.135.242,172.188.19.218').split(',').map(ip => ip.trim()).filter(Boolean);
  const soap = problem.variant.startsWith('ws-'), rmi = problem.variant.startsWith('rmi-');
  return <>
    <Link className="breadcrumb" href="/problems">← Danh sách bài</Link><p className="eyebrow mono">{slug} / V{problem.version}</p>
    <h1>{problem.title}</h1><div className="line problem-tags"><span className="tag">{problem.variant}</span>
      <span className="tag">{difficultyLabels[problem.difficulty ?? ''] ?? 'Chưa phân loại'}</span>
      {problem.status !== 'published' && <span className="tag">{statusLabels[problem.status]}</span>}</div>
    <div className="problem-grid"><article className="panel statement">
      <div className="section-head"><div><p className="eyebrow">01 / GIAO THỨC</p><h2>Đề bài</h2></div><Mascot code="BA" /></div>
      <p className="statement-text">{content.task}</p>
      {!!content.sources?.length && <details className="original"><summary>Xem đề gốc</summary>
        {content.original ? <p className="statement-text">{content.original}</p> : <p>Chưa có trích đoạn cho nguồn này.</p>}
        <ul>{content.sources.map(source => <li key={`${source.file}:${source.ref}`}>{source.file} · {source.ref}</li>)}</ul></details>}
      <div className="connection"><h3>Thông tin kết nối</h3><dl><dt>IP thi (mô phỏng)</dt><dd><code>{ips.join(', ')}</code></dd>
        <dt>Cổng</dt><dd><code>{problem.port}</code></dd>
        {rmi && <><dt>Tên binding</dt><dd><code>{content.service}</code></dd></>}
        {soap && <><dt>WSDL trong sandbox</dt><dd><code>{`http://${ips[0]}:${problem.port}/JNPWS/${content.service}?wsdl`}</code></dd></>}
        <dt>Định danh của bạn</dt><dd>{identity ? <code>{problem.variant.startsWith('udp-') ? ';' : ''}{identity}</code> :
          user ? <Link href="/profile">Thêm mã sinh viên</Link> : <Link href="/login">Đăng nhập để xem</Link>}</dd></dl>
        <small>Không kết nối máy thi thật. Bộ chấm mô phỏng các IP này trong sandbox.</small>
        {soap && <small>Bộ chấm có sẵn client SOAP trong package <code>vn.medianews</code>. Không cần tự sinh stub.</small>}
        {rmi && <small>Giữ interface và model đúng package <code>RMI</code>; gọi với hai tham số riêng: mã sinh viên và mã đề.</small>}
        {user && !user.student_code && <small>Cần mã sinh viên để chạy thử hoặc nộp bài.</small>}</div>
      <h3>Quy trình Client–Server</h3><Steps steps={content.steps} />
      <h3>Ví dụ</h3>{content.examples.length ? content.examples.map((example, index) => <pre key={index}>{`Nhận: ${example.input}\nTrả:  ${example.output}`}</pre>) : <p className="muted">Đề không có ví dụ dữ liệu trong metadata.</p>}
      {!!content.issues.length && <><h3>Giả định và lưu ý</h3><ul>{content.issues.map(issue => <li key={issue}>{issue}</li>)}</ul></>}
    </article>
    {user ? <WorkspaceEditor key={problem.id} slug={slug} versionId={problem.id} starter={starter} model={content.model}
      initial={draft ? { files: draft.files, mainClass: draft.main_class ?? '' } : starter} /> : <section className="panel empty"><Mascot code="BE" />
        <h2>Viết và chạy mã Java</h2><p>Đăng nhập để lưu bản nháp và gửi mã vào bộ chấm.</p><Link className="button primary" href="/login">Đăng nhập →</Link></section>}
    </div>
  </>;
}
