import Link from 'next/link';
import { CommunityAction, CommunityForm } from './CommunityForm';
import { Markdown } from './Statement';
import { listDiscussion, type Entry } from '@/lib/community';
import { canDelete, canEdit, canReply, inputId, pageNumber } from '@/lib/community-policy';
import type { Viewer } from '@/lib/security';

export type Search = Record<string, string | string[] | undefined>;
export const param = (search: Search, key: string) => typeof search[key] === 'string' ? search[key] : undefined;

export function communityUrl(path: string, query: Record<string, string | number | undefined>, anchor?: string) {
  const params = new URLSearchParams();
  for (const [key, value] of Object.entries(query)) if (value !== undefined && value !== '') params.set(key, String(value));
  return `${path}${params.size ? `?${params}` : ''}${anchor ? `#${anchor}` : ''}`;
}

const dates = new Intl.DateTimeFormat('vi-VN', { dateStyle: 'short', timeStyle: 'short', timeZone: 'Asia/Ho_Chi_Minh' });
export function CommunityTime({ date }: { date: Date }) {
  return <time dateTime={date.toISOString()}>{dates.format(date)}</time>;
}

export function Pager({ page, more, href }: { page: number; more: boolean; href: (page: number) => string }) {
  if (page === 1 && !more) return null;
  return <nav className="line community-pagination" aria-label="Phân trang">
    {page > 1 && <Link href={href(page - 1)}>← Trang trước</Link>}
    <span>Trang {page}</span>{more && <Link href={href(page + 1)}>Trang sau →</Link>}
  </nav>;
}

export function EntryBody({ body, spoiler, deleted }: { body: string; spoiler: boolean; deleted: boolean }) {
  if (deleted) return <p className="muted"><em>Bình luận đã bị xoá</em></p>;
  const content = <div className="statement-body"><Markdown markdown={body} /></div>;
  return spoiler ? <details className="community-spoiler"><summary>Bình luận có chứa lời giải — bấm để xem</summary>{content}</details> : content;
}

function DiscussionEntry({ entry, user, scopeId, type, locked }: { entry: Entry; user: Viewer | null; scopeId: string; type: 'comment' | 'post'; locked: boolean }) {
  const isComment = type === 'comment';
  const defaults = { type, scopeId };
  return <article id={`entry-${entry.id}`} className="community-entry">
    {!entry.deleted_at && <header className="line community-meta"><strong>{entry.username}</strong><CommunityTime date={entry.created_at} />
      {entry.edited_at && <span>(đã sửa)</span>}</header>}
    <EntryBody body={entry.body} spoiler={entry.has_spoiler} deleted={Boolean(entry.deleted_at)} />
    {!entry.deleted_at && user && <div className="community-tools">
      {canReply(locked) && <details className="community-control"><summary>Trả lời</summary>
        <CommunityForm command={{ ...defaults, op: 'new-entry', targetId: entry.id }} label="Gửi trả lời"
          initialBody={entry.parent_id ? `@${entry.username} ` : ''} spoiler={isComment ? false : undefined} />
      </details>}
      {canEdit(user, entry.user_id) && <details className="community-control"><summary>Sửa</summary>
        <CommunityForm key={entry.edited_at?.toISOString()} command={{ ...defaults, op: 'edit-entry', id: entry.id }} label="Lưu chỉnh sửa"
          initialBody={entry.body} spoiler={isComment ? entry.has_spoiler : undefined} />
      </details>}
      {canDelete(user, entry.user_id) && <CommunityAction command={{ ...defaults, op: 'delete', id: entry.id }} confirm="Xoá bình luận này?">Xoá</CommunityAction>}
    </div>}
  </article>;
}

export async function Discussion({ type, scopeId, path, search, user, locked = false }: { type: 'comment' | 'post'; scopeId: string;
  path: string; search: Search; user: Viewer | null; locked?: boolean }) {
  const oldest = param(search, 'sort') === 'oldest';
  const root = inputId(param(search, 'root'));
  const target = root ? inputId(param(search, 'entry')) : undefined;
  const page = pageNumber(param(search, 'page'));
  const { groups, more } = await listDiscussion(type, scopeId, page, oldest, root, target);
  const link = (query: Parameters<typeof communityUrl>[1]) => communityUrl(path, { sort: oldest ? 'oldest' : undefined, ...query }, 'discussion');
  const isComment = type === 'comment';
  const entryProps = { user, scopeId, type, locked };
  return <div className="community-discussion">
    <div className="line community-meta">
      {root && <Link href={link({})}>← Tất cả thảo luận</Link>}
      <span>Sắp xếp:</span>
      <Link aria-current={!oldest ? 'true' : undefined} href={link({ sort: undefined, root })}>Mới nhất</Link>
      <Link aria-current={oldest ? 'true' : undefined} href={link({ sort: 'oldest', root })}>Cũ nhất</Link>
    </div>
    {!root && (locked ? <p className="muted">Chủ đề đã khoá, không thể trả lời.</p> : user ?
      <CommunityForm command={{ op: 'new-entry', type, scopeId }} label={isComment ? 'Gửi bình luận' : 'Gửi trả lời'} spoiler={isComment ? false : undefined} /> :
      <p><Link href="/login">Đăng nhập</Link> để trả lời.</p>)}
    {!groups.length && <p className="muted">{root ? 'Không còn nội dung để hiển thị.' : 'Chưa có thảo luận trên trang này.'}</p>}
    {groups.map(group => <div className="community-group" key={group.entry.id}>
      <DiscussionEntry {...entryProps} entry={group.entry} />
      {group.replies.length > 0 && <div className="community-replies">{group.replies.map(reply => <DiscussionEntry {...entryProps} entry={reply} key={reply.id} />)}
        {!root && group.more && <Link href={link({ root: group.entry.id })}>Xem thêm trả lời →</Link>}</div>}
    </div>)}
    <Pager page={page} more={more} href={next => link({ page: next, root, entry: target })} />
  </div>;
}
