import Link from 'next/link';
import { redirect } from 'next/navigation';
import { CommunityAction } from '@/components/CommunityForm';
import { CommunityTime, communityUrl, Pager, param, type Search } from '@/components/Discussion';
import { Mascot } from '@/components/Mascot';
import { viewer } from '@/lib/account';
import { listNotifications } from '@/lib/community';
import { pageNumber } from '@/lib/community-policy';

export const metadata = { title: 'Thông báo' };

export default async function Notifications({ searchParams }: { searchParams: Promise<Search> }) {
  const user = await viewer();
  if (!user) redirect('/login');
  const page = pageNumber(param(await searchParams, 'page'));
  const items = await listNotifications(user.id, page);
  return <div className="community-page">
    <header className="line"><Mascot code="PM" /><div><h1>Thông báo</h1><p className="muted">Các lượt trả lời và nhắc tên bạn.</p></div></header>
    <section className="panel community-panel" aria-label="Danh sách thông báo">
      {items.length > 0 ? <CommunityAction command={{ op: 'read' }}>Đánh dấu tất cả đã đọc</CommunityAction> : <p>Không có thông báo trên trang này.</p>}
      <ul className="community-list">{items.slice(0, 20).map(item => {
        const path = item.slug ? `/problems/${encodeURIComponent(item.slug)}` : item.thread_id ? `/forum/${item.thread_id}` : undefined;
        const href = path && communityUrl(path, { root: item.root ?? undefined, entry: item.root ? item.ref : undefined }, item.root ? `entry-${item.ref}` : undefined);
        return <li key={item.id}>
          <p><strong>{item.username}</strong> {item.kind === 'reply' ? 'đã trả lời bạn.' : 'đã nhắc tên bạn.'}{!item.read_at && <> <span className="tag">Chưa đọc</span></>}</p>
          <div className="line community-meta"><CommunityTime date={item.created_at} />
            {href ? <Link href={href}>Xem nội dung →</Link> : <span>Nội dung không còn khả dụng.</span>}
            {!item.read_at && <CommunityAction command={{ op: 'read', id: item.id }}>Đánh dấu đã đọc</CommunityAction>}
          </div>
        </li>;
      })}</ul>
      <Pager page={page} more={items.length > 20} href={next => communityUrl('/notifications', { page: next })} />
    </section>
  </div>;
}
