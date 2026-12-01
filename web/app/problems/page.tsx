import Link from 'next/link';
import { viewer } from '@/lib/account';
import { difficultyLabels, listProblems, statusLabels } from '@/lib/problems';
import { Mascot } from '@/components/Mascot';

type Filters = Record<string, string | string[] | undefined>;
const fold = (value: string) => value.toLowerCase().normalize('NFD').replace(/\p{M}/gu, '').replaceAll('đ', 'd');
const pageSize = 24;

export default async function Problems({ searchParams }: { searchParams: Promise<Filters> }) {
  const user = await viewer();
  const params = await searchParams;
  const read = (key: string) => typeof params[key] === 'string' ? params[key].slice(0, 160) : '';
  const query = read('q').trim(), variant = read('variant'), difficulty = read('difficulty'), progress = user ? read('progress') : '';
  const all = await listProblems(user);
  const variants = [...new Set(all.map(problem => problem.variant))].sort();
  const filtered = all.filter(problem => (!query || fold(`${problem.slug} ${problem.title}`).includes(fold(query))) &&
    (!variant || problem.variant === variant) && (!difficulty || problem.difficulty === difficulty) &&
    (!progress || progress === (problem.is_accepted ? 'ac' : problem.attempt_count ? 'tried' : 'new')));
  const totalPages = Math.max(1, Math.ceil(filtered.length / pageSize));
  const page = Math.min(totalPages, Math.max(1, Math.floor(Number(read('page')) || 1)));
  const href = (number: number) => `/problems?${new URLSearchParams({ q: query, variant, difficulty, progress, page: String(number) })}`;
  return <>
    <p className="eyebrow">THƯ VIỆN / TCP &amp; UDP</p><h1>Danh sách bài tập</h1>
    <form className="filters"><label>Tìm theo mã hoặc tên<input name="q" maxLength={160} placeholder="Ví dụ: sản phẩm" defaultValue={query} /></label>
      <label>Giao thức / dạng<select name="variant" defaultValue={variant}><option value="">Tất cả</option>{variants.map(value => <option key={value}>{value}</option>)}</select></label>
      <label>Độ khó<select name="difficulty" defaultValue={difficulty}><option value="">Tất cả</option>{Object.entries(difficultyLabels).map(([key, label]) => <option key={key} value={key}>{label}</option>)}</select></label>
      {user && <label>Tiến độ<select name="progress" defaultValue={progress}><option value="">Tất cả</option><option value="new">Chưa thử</option><option value="tried">Đã thử</option><option value="ac">AC</option></select></label>}
      <button className="primary">Lọc</button><Link href="/problems">Xóa bộ lọc</Link></form>
    {filtered.length ? <><div className="table-wrap"><table><thead><tr><th>Bài tập / Mã đề</th><th>Giao thức / dạng</th><th>Độ khó</th>
      {user?.role === 'admin' && <th>Công bố</th>}{user && <><th>Tiến độ</th><th>Lần nộp</th><th>Điểm cao nhất</th></>}</tr></thead>
      <tbody>{filtered.slice((page - 1) * pageSize, page * pageSize).map(problem => <tr key={problem.id}>
        <td><Link href={`/problems/${problem.slug}`}>{problem.title}</Link><small className="mono">{problem.slug}</small></td>
        <td><span className="tag">{problem.variant}</span></td><td>{difficultyLabels[problem.difficulty ?? ''] ?? 'Chưa phân loại'}</td>
        {user?.role === 'admin' && <td>{statusLabels[problem.status]}</td>}
        {user && <><td className={problem.is_accepted ? 'success' : ''}>{problem.is_accepted ? 'AC' : problem.attempt_count ? 'Đã thử' : 'Chưa thử'}</td>
          <td>{problem.attempt_count ?? 0}</td><td>{Math.round(Number(problem.best_score ?? 0) * 100)}%</td></>}
      </tr>)}</tbody></table></div>
      <div className="line pagination">{page > 1 && <Link href={href(page - 1)}>← Trước</Link>}<span>Trang {page}/{totalPages} · {filtered.length} bài</span>{page < totalPages && <Link href={href(page + 1)}>Sau →</Link>}</div></> :
      <div className="panel empty"><Mascot code="BA" /><p>{all.length ? 'Không tìm thấy bài phù hợp.' : 'Chưa có bài tập được công bố.'}</p>{!!all.length && <Link href="/problems">Xóa bộ lọc</Link>}</div>}
  </>;
}
