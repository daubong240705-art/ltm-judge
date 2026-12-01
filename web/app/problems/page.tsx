import Link from 'next/link';
import { redirect } from 'next/navigation';
import { viewer } from '@/lib/account';
import { listProblems, statusLabels } from '@/lib/problems';
import { compareProblems } from '@/lib/problem-list';
import { problemGroup, protocols } from '@/lib/problem-groups';
import { pageSize, pageWindow, param, type Search } from '@/lib/pagination';
import { fold } from '@/lib/select-state';
import { Mascot } from '@/components/Mascot';
import { ProblemFilters } from '@/components/Filters';
import { Pager } from '@/components/Pager';

export const metadata = { title: 'Bài tập' };

const progressOptions = [{ value: '', label: 'Tất cả' }, { value: 'ac', label: 'Đã AC' }, { value: 'pending', label: 'Chưa AC' }];
const sortOptions = [{ value: '', label: 'Mặc định' }, { value: 'name', label: 'Tên' }, { value: 'status', label: 'Trạng thái' }];

export default async function Problems({ searchParams }: { searchParams: Promise<Search> }) {
  const user = await viewer();
  if (!user) redirect('/login');
  const params = await searchParams;
  const all = (await listProblems(user)).map(problem => ({ ...problem, group: problemGroup(problem.variant, problem.port) }));
  const variants = [...new Map(all.map(({ group }) => [group.key, group])).values()].sort((left, right) => left.order - right.order);
  const groups = [...new Set([...protocols, ...variants.map(group => group.protocol)])].map(protocol => ({
    protocol, label: protocol === 'other' ? 'Khác' : protocol.toUpperCase(), variants: variants.filter(group => group.protocol === protocol),
  })).filter(group => group.variants.length);
  const requestedVariants = [params.variant ?? []].flat();
  const search = {
    q: (param(params, 'q') ?? '').trim().slice(0, 160),
    variant: variants.filter(group => requestedVariants.some(value => [group.key, group.label, group.protocol.toUpperCase()].includes(value))).map(group => group.key),
    progress: progressOptions.find(option => option.value === params.progress)?.value ?? '',
    sort: sortOptions.find(option => option.value === params.sort)?.value ?? '',
    size: pageSize(param(params, 'size')),
  };
  const query = fold(search.q);
  const filtered = all.filter(problem => (!query || fold(`${problem.slug} ${problem.title}`).includes(query)) &&
    (!search.variant.length || search.variant.includes(problem.group.key)) &&
    (!search.progress || Boolean(problem.is_accepted) === (search.progress === 'ac'))).sort((left, right) => compareProblems(left, right, search.sort));
  const window = pageWindow(filtered.length, Number(param(params, 'page')), search.size);
  const accepted = all.filter(problem => problem.is_accepted).length;
  return <>
    <p className="eyebrow">THƯ VIỆN / LẬP TRÌNH MẠNG</p><h1>Danh sách bài tập</h1>
    <section className="panel progress-panel" aria-label="Tiến độ luyện tập">
      <strong>Đã AC {accepted} / {all.length} bài</strong>
      <div className="progress-track" role="progressbar" aria-label="Bài đã AC" aria-valuemin={0} aria-valuemax={all.length || 1} aria-valuenow={accepted}>
        <span style={{ width: `${all.length ? accepted / all.length * 100 : 0}%` }} />
      </div>
      <div className="group-progress">{groups.map(({ protocol, label, variants: children }) => {
        const entries = all.filter(problem => problem.group.protocol === protocol);
        return <details key={protocol}><summary>{label} <strong>{entries.filter(problem => problem.is_accepted).length}/{entries.length} AC</strong></summary>
          <ul>{children.map(child => {
            const matches = entries.filter(problem => problem.group.key === child.key);
            return <li key={child.key}>{child.label} <strong>{matches.filter(problem => problem.is_accepted).length}/{matches.length} AC</strong></li>;
          })}</ul></details>;
      })}</div>
    </section>
    <ProblemFilters key={JSON.stringify(search)} groups={groups} search={search} progressOptions={progressOptions} sortOptions={sortOptions} />
    <p className="muted">Hiển thị {filtered.length} / {all.length} bài</p>
    {filtered.length ? <div className="table-wrap"><table className="problem-table"><thead><tr><th>Bài tập / Mã đề</th><th>Dạng bài</th><th>Cổng</th>
      <th>Trạng thái</th><th>Số lần làm</th></tr></thead>
      <tbody>{filtered.slice(window.offset, window.end).map(problem => <tr key={problem.id} data-accepted={Boolean(problem.is_accepted)}>
        <td><Link className="problem-link" href={`/problems/${encodeURIComponent(problem.slug)}`}>{problem.title}</Link>
          {problem.status !== 'published' && <> <span className="tag">{statusLabels[problem.status]}</span></>}<small className="mono">{problem.slug}</small></td>
        <td><span className="tag protocol-pill" data-protocol={problem.group.protocol}>{problem.group.label}</span></td>
        <td className="mono">{problem.port ?? '—'}</td>
        <td>{problem.is_accepted && <strong className="success">✓ Đã AC</strong>}</td><td>{problem.attempt_count ?? 0}</td>
      </tr>)}</tbody></table></div> :
      <div className="panel empty"><Mascot code="BA" /><p>{all.length ? 'Không tìm thấy bài phù hợp.' : 'Chưa có bài tập được công bố.'}</p></div>}
    <Pager window={window} path="/problems" search={search} noun="Bài" />
  </>;
}
