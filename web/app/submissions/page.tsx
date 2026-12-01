import Link from 'next/link';
import { redirect } from 'next/navigation';
import { viewer } from '@/lib/account';
import { history } from '@/lib/submissions';
import { outcome } from '@/lib/verdicts';

const date = new Intl.DateTimeFormat('vi-VN', { dateStyle: 'short', timeStyle: 'short', timeZone: 'Asia/Ho_Chi_Minh' });

export default async function History({ searchParams }: { searchParams: Promise<{ page?: string }> }) {
  const user = await viewer();
  if (!user) redirect('/login');
  const page = Math.max(1, Math.min(10_000, Math.floor(Number((await searchParams).page) || 1)));
  const { entries, more } = await history(user, page);
  return <><p className="eyebrow">TÀI KHOẢN / BỘ CHẤM</p><h1>Lịch sử của tôi</h1>
    {entries.length ? <div className="table-wrap"><table><thead><tr><th>Bài tập</th><th>Chế độ</th><th>Kết quả</th><th>Ca đạt</th><th>Đã gửi (VN)</th></tr></thead>
      <tbody>{entries.map(entry => <tr key={entry.id}><td><Link href={`/submissions/${entry.id}`}>{entry.title ?? entry.slug}</Link></td>
        <td>{entry.mode === 'run' ? 'Chạy thử' : 'Nộp bài'}</td><td>{outcome(entry.verdict ?? entry.status)[0]}</td>
        <td>{entry.total === null ? '—' : `${entry.passed}/${entry.total}`}</td><td>{date.format(entry.created_at)}</td></tr>)}</tbody></table></div> :
      <section className="panel empty"><p>Chưa có kết quả ở trang này.</p><Link href="/problems">Xem bài tập →</Link></section>}
    <div className="line pagination">{page > 1 && <Link href={`/submissions?page=${page - 1}`}>← Trước</Link>}<span>Trang {page}</span>{more && <Link href={`/submissions?page=${page + 1}`}>Sau →</Link>}</div>
  </>;
}
