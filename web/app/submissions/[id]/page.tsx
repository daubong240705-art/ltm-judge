import Link from 'next/link';
import { notFound } from 'next/navigation';
import { SubmissionResult } from '@/components/SubmissionResult';
import { viewer } from '@/lib/account';
import { uuid } from '@/lib/files';
import { getSubmission } from '@/lib/submissions';

export default async function ResultPage({ params }: { params: Promise<{ id: string }> }) {
  const { id } = await params;
  const user = await viewer();
  const result = user && uuid.safeParse(id).success ? await getSubmission(id, user, true) : null;
  if (!result) notFound();
  const { files, ...summary } = result;
  return <div className="stack"><div><Link className="breadcrumb" href="/submissions">← Lịch sử</Link>
    <p className="eyebrow">BỘ CHẤM / KẾT QUẢ</p><h1>{result.title ?? result.slug}</h1><Link href={`/problems/${result.slug}`}>Quay lại đề bài →</Link></div>
    <SubmissionResult initial={summary} />
    {!!files.length && <section className="panel"><h2>Mã nguồn đã gửi</h2>
      {files.map(file => <details key={file.path}><summary><code>{file.path}</code></summary><pre>{file.source}</pre></details>)}</section>}
  </div>;
}
