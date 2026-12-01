import Link from 'next/link';
import { CommunityForm } from '@/components/CommunityForm';
import { CommunityTime } from '@/components/Discussion';
import { FilterForm, SearchField } from '@/components/Filters';
import { Pager } from '@/components/Pager';
import { Select } from '@/components/Select';
import { pageSize, param, type Search } from '@/lib/pagination';
import { Mascot } from '@/components/Mascot';
import { viewer } from '@/lib/account';
import { listThreads } from '@/lib/community';
import { categories, categoryKeys } from '@/lib/community-categories';
import { canModerate } from '@/lib/community-policy';

export const metadata = { title: 'Diễn đàn' };

export default async function Forum({ searchParams }: { searchParams: Promise<Search> }) {
  const search = await searchParams;
  const category = categoryKeys.find(key => key === param(search, 'category'));
  const query = (param(search, 'q') ?? '').replace(/\0/g, '').trim().slice(0, 150);
  const size = pageSize(param(search, 'size'));
  const [user, { rows: threads, window }] = await Promise.all([viewer(), listThreads(category, query, Number(param(search, 'page')), size)]);
  const filters = { category, q: query, size };
  const chips = [...(category ? [{ key: 'category', label: categories[category] }] : []), ...(query ? [{ key: 'q', label: `Tìm: ${query}` }] : [])];
  return <div className="community-page">
    <header className="line"><Mascot code="PM" /><div><h1>Diễn đàn</h1><p className="muted">Chuẩn bị thi, đặt câu hỏi và chia sẻ kinh nghiệm luyện đề.</p></div></header>
    <section className="panel community-panel" aria-label="Danh sách chủ đề">
      <FilterForm key={JSON.stringify(filters)} path="/forum" search={filters} chips={chips}>
        <SearchField initial={query} label="Tìm theo tiêu đề" maxLength={150} placeholder="Nhập từ khoá…" />
        <Select inline label="Chuyên mục" name="category" initial={category ?? ''} options={[{ value: '', label: 'Tất cả chuyên mục' },
          ...categoryKeys.map(key => ({ value: key, label: categories[key] }))]} />
      </FilterForm>
      {user ? <details className="community-control"><summary>Tạo chủ đề</summary>
        <CommunityForm command={{ op: 'new-thread' }} label="Đăng chủ đề" thread admin={canModerate(user)} redirectTo="new-thread" />
      </details> : <p><Link href="/login">Đăng nhập</Link> để tạo chủ đề.</p>}
      {!threads.length && <p className="muted">Không tìm thấy chủ đề.</p>}
      <ul className="community-list">{threads.map(thread => <li key={thread.id}>
        <div className="line"><Link className="community-title" href={`/forum/${thread.id}`}>{thread.title}</Link>
          {thread.pinned && <span className="tag">Đã ghim</span>}{thread.locked && <span className="tag">Đã khoá</span>}</div>
        <div className="line community-meta"><span>{categories[thread.category]}</span><span>{thread.username}</span>
          <span>{thread.replies} trả lời</span><span>Hoạt động: <CommunityTime date={thread.last_activity_at} /></span></div>
      </li>)}</ul>
      <Pager window={window} path="/forum" search={filters} noun="Chủ đề" />
    </section>
  </div>;
}
