import Link from 'next/link';
import { notFound } from 'next/navigation';
import { CommunityAction, CommunityForm } from '@/components/CommunityForm';
import { CommunityTime, Discussion, type Search } from '@/components/Discussion';
import { Mascot } from '@/components/Mascot';
import { Markdown } from '@/components/Statement';
import { viewer } from '@/lib/account';
import { getThread } from '@/lib/community';
import { categories } from '@/lib/community-categories';
import { canDelete, canEdit, canModerate, inputId } from '@/lib/community-policy';

export default async function ForumThread({ params, searchParams }: { params: Promise<{ id: string }>; searchParams: Promise<Search> }) {
  const id = inputId((await params).id);
  if (!id) notFound();
  const [user, thread, search] = await Promise.all([viewer(), getThread(id), searchParams]);
  if (!thread) notFound();
  return <div className="community-page">
    <Link className="breadcrumb button quiet" href="/forum">‹ Diễn đàn</Link>
    <article className="panel community-panel">
      <header className="line"><Mascot code="PM" /><div><span className="tag">{categories[thread.category]}</span><h1>{thread.title}</h1></div></header>
      <div className="line community-meta"><strong>{thread.username}</strong><CommunityTime date={thread.created_at} />
        {thread.edited_at && <span>(đã sửa)</span>}{thread.pinned && <span className="tag">Đã ghim</span>}
        {thread.locked && <span className="tag">Đã khoá</span>}</div>
      <div className="statement-body"><Markdown markdown={thread.body} /></div>
      {user && <div className="community-tools">
        {canEdit(user, thread.user_id) && <details className="community-control"><summary>Sửa chủ đề</summary>
          <CommunityForm key={thread.edited_at?.toISOString()} command={{ op: 'edit-thread', id }} label="Lưu chỉnh sửa"
            thread initialTitle={thread.title} initialBody={thread.body} />
        </details>}
        {canModerate(user) && <>
          <CommunityAction command={{ op: 'moderate', id, field: 'pinned', value: !thread.pinned }}>{thread.pinned ? 'Bỏ ghim' : 'Ghim'}</CommunityAction>
          <CommunityAction command={{ op: 'moderate', id, field: 'locked', value: !thread.locked }}>{thread.locked ? 'Mở khoá' : 'Khoá'}</CommunityAction>
        </>}
        {canDelete(user, thread.user_id) && <CommunityAction command={{ op: 'delete', type: 'thread', id }} confirm="Xoá chủ đề và ẩn toàn bộ trả lời?" redirectTo="/forum">Xoá chủ đề</CommunityAction>}
      </div>}
    </article>
    <section className="panel community-panel" id="discussion"><h2>Trả lời</h2>
      <Discussion type="post" scopeId={id} path={`/forum/${id}`} search={search} user={user} locked={thread.locked} />
    </section>
  </div>;
}
