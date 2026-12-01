import Link from 'next/link';
import { redirect } from 'next/navigation';
import { viewer } from '@/lib/account';
import { listProblems, problemType, statusLabels } from '@/lib/problems';
import { Mascot } from '@/components/Mascot';

type Filters = Record<string, string | string[] | undefined>;
const fold = (value: string) => value.toLowerCase().normalize('NFD').replace(/\p{M}/gu, '').replaceAll('đ', 'd');
const pageSize = 24;
const progressLabels = { ac: 'Đã AC', tried: 'Đã thử', new: 'Chưa làm' };
const progressOf = (problem: { is_accepted: boolean | null; attempt_count: number | null }) =>
  problem.is_accepted ? 'ac' : problem.attempt_count ? 'tried' : 'new';

export default async function Problems({ searchParams }: { searchParams: Promise<Filters> }) {
  const user = await viewer();
  if (!user) redirect('/login');
  const params = await searchParams;
  const read = (key: string) => typeof params[key] === 'string' ? params[key].slice(0, 160) : '';
  const query = read('q').trim(), variant = read('variant'), progress = read('progress');
  const all = await listProblems(user);
  const variants = [...new Set(all.map(problem => problemType(problem.variant)))].sort();
  const filtered = all.filter(problem => (!query || fold(`${problem.slug} ${problem.title}`).includes(fold(query))) &&
    (!variant || problemType(problem.variant) === variant) && (!progress || progress === progressOf(problem)));
  const totalPages = Math.max(1, Math.ceil(filtered.length / pageSize));
  const page = Math.min(totalPages, Math.max(1, Math.floor(Number(read('page')) || 1)));
  const href = (number: number) => `/problems?${new URLSearchParams({ q: query, variant, progress, page: String(number) })}`;
  return <>
    <p className="eyebrow">THƯ VIỆN / LẬP TRÌNH MẠNG</p><h1>Danh sách bài tập</h1>
    <form className="filters"><label>Tìm theo mã hoặc tên<input name="q" maxLength={160} placeholder="Ví dụ: sản phẩm" defaultValue={query} /></label>
      <label>Dạng bài<select name="variant" defaultValue={variant}><option value="">Tất cả</option>{variants.map(value => <option key={value}>{value}</option>)}</select></label>
      <label>Trạng thái của tôi<select name="progress" defaultValue={progress}><option value="">Tất cả</option>{Object.entries(progressLabels).map(([key, label]) => <option key={key} value={key}>{label}</option>)}</select></label>
      <button className="primary">Lọc</button><Link href="/problems">Xóa bộ lọc</Link></form>
    {filtered.length ? <><div className="table-wrap"><table><thead><tr><th>Bài tập / Mã đề</th><th>Dạng bài</th><th>Cổng</th>
      <th>Trạng thái của tôi</th><th>Số lần làm</th></tr></thead>
      <tbody>{filtered.slice((page - 1) * pageSize, page * pageSize).map(problem => <tr key={problem.id}>
        <td><Link href={`/problems/${problem.slug}`}>{problem.title}</Link>{problem.status !== 'published' && <> <span className="tag">{statusLabels[problem.status]}</span></>}<small className="mono">{problem.slug}</small></td>
        <td><span className="tag">{problemType(problem.variant)}</span></td><td className="mono">{problem.port ?? '—'}</td>
        <td className={problem.is_accepted ? 'success' : ''}>{progressLabels[progressOf(problem)]}</td><td>{problem.attempt_count ?? 0}</td>
      </tr>)}</tbody></table></div>
      <div className="line pagination">{page > 1 && <Link href={href(page - 1)}>← Trước</Link>}<span>Trang {page}/{totalPages} · {filtered.length} bài</span>{page < totalPages && <Link href={href(page + 1)}>Sau →</Link>}</div></> :
      <div className="panel empty"><Mascot code="BA" /><p>{all.length ? 'Không tìm thấy bài phù hợp.' : 'Chưa có bài tập được công bố.'}</p>{!!all.length && <Link href="/problems">Xóa bộ lọc</Link>}</div>}
  </>;
}
