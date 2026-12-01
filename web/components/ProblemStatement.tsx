import Link from 'next/link';
import type { Problem } from '@/lib/problems';
import { CopyButton, CopyCode } from './CopyCode';
import { Mascot } from './Mascot';
import { Statement } from './Statement';

function Chip({ label, value, unavailable }: { label: string; value?: string | null; unavailable?: string }) {
  return <div className="exam-chip"><span>{label}</span>{value ? <><code>{value}</code><CopyButton label={label} value={value} /></>
    : <span>{unavailable}</span>}</div>;
}

export function ProblemStatement({ problem, code, studentCode, unavailable = 'Đề chưa công bố' }: {
  problem: Pick<Problem, 'content' | 'port' | 'variant'>; code: string | null; studentCode: string | null; unavailable?: string;
}) {
  const { content, port, variant } = problem;
  const host = process.env.EXAM_PUBLIC_HOST?.trim();
  const javaFiles = [content.model, ...(variant.startsWith('rmi-') ? content.starter?.files.filter(file => file.path.startsWith('RMI/')) ?? [] : [])];
  return <article className="panel exam-panel" aria-labelledby="statement-title">
    <header className="section-head exam-head"><div className="line"><Mascot code="BA" /><h2 id="statement-title">Nội dung</h2></div>
      <div className="line exam-chips"><Chip label="Mã câu hỏi" value={code} unavailable={unavailable} />
        <Chip label="Exam Server" value={host} unavailable="Chưa cấu hình" />{port && <Chip label="Cổng" value={String(port)} />}</div>
    </header>
    <div className="exam-body statement-body">
      {!studentCode && <p><Link href="/profile">Cập nhật mã sinh viên</Link> để Exam Server nhận diện bạn.</p>}
      <Statement markdown={content.statementMarkdown} fallback={content.task} ips={content.ips} />
      {host && port && content.service && variant.startsWith('ws-') && <p>WSDL luyện thi: <CopyCode value={`http://${host}:${port}/JNPWS/${content.service}?wsdl`} /></p>}
      {content.service && variant.startsWith('rmi-') && <p>Tên đăng ký RMI: <CopyCode value={content.service} /></p>}
      {javaFiles.map(file => file && <details key={file.path}><summary>Mẫu lớp Java · {file.path}</summary><CopyCode block value={file.source} /></details>)}
    </div>
  </article>;
}
