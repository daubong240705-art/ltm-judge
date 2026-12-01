import Link from 'next/link';
import { CommunityForm } from '@/components/CommunityForm';
import { CommunityTime, communityUrl, Pager, param, type Search } from '@/components/Discussion';
import { Mascot } from '@/components/Mascot';
import { viewer } from '@/lib/account';
import { listThreads } from '@/lib/community';
import { categories, categoryKeys } from '@/lib/community-categories';
import { canModerate, pageNumber } from '@/lib/community-policy';

export const metadata = { title: 'Diễn đàn' };

export default async function Forum({ searchParams }: { searchParams: Promise<Search> }) {
  const search = await searchParams;
  const category = categoryKeys.find(key => key === param(search, 'category'));
  const query = (param(search, 'q') ?? '').replace(/\0/g, '').trim().slice(0, 150);
  const page = pageNumber(param(search, 'page'));
  const [user, threads] = await Promise.all([viewer(), listThreads(category, query, page)]);
  return <div className="community-page">
    <header className="line"><Mascot code="PM" /><div><h1>Diễn đàn</h1><p className="muted">Chuẩn bị thi, đặt câu hỏi và chia sẻ kinh nghiệm luyện đề.</p></div></header>
    <section className="panel community-panel" aria-label="Danh sách chủ đề">
      <form className="community-filter" action="/forum">
        <label>Chuyên mục<select name="category" defaultValue={category ?? ''}><option value="">Tất cả chuyên mục</option>
          {categoryKeys.map(key => <option key={key} value={key}>{categories[key]}</option>)}
        </select></label>
        <label>Tìm theo tiêu đề<input name="q" defaultValue={query} maxLength={150} placeholder="Nhập từ khoá…" /></label>
        <button type="submit">Tìm kiếm</button>
      </form>
      {user ? <details className="community-control"><summary>Tạo chủ đề</summary>
        <CommunityForm command={{ op: 'new-thread' }} label="Đăng chủ đề" thread admin={canModerate(user)} redirectTo="new-thread" />
      </details> : <p><Link href="/login">Đăng nhập</Link> để tạo chủ đề.</p>}
      {!threads.length && <p className="muted">Không tìm thấy chủ đề.</p>}
      <ul className="community-list">{threads.slice(0, 20).map(thread => <li key={thread.id}>
        <div className="line"><Link className="community-title" href={`/forum/${thread.id}`}>{thread.title}</Link>
          {thread.pinned && <span className="tag">Đã ghim</span>}{thread.locked && <span className="tag">Đã khoá</span>}</div>
        <div className="line community-meta"><span>{categories[thread.category]}</span><span>{thread.username}</span>
          <span>{thread.replies} trả lời</span><span>Hoạt động: <CommunityTime date={thread.last_activity_at} /></span></div>
      </li>)}</ul>
      <Pager page={page} more={threads.length > 20} href={next => communityUrl('/forum', { category, q: query, page: next })} />
    </section>
  </div>;
}
