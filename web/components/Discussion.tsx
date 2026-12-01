import Link from 'next/link';
import { CommunityForm } from './CommunityForm';
import { DiscussionEntryContent, DiscussionSort } from './DiscussionControls';
import { Mascot } from './Mascot';
import { Markdown } from './Statement';
import { listDiscussion, type Entry } from '@/lib/community';
import { canDelete, canEdit, canReply, inputId } from '@/lib/community-policy';
import { pageSize, param, queryUrl, type Search } from '@/lib/pagination';
import { Pager } from './Pager';
import type { Viewer } from '@/lib/security';

export type { Search } from '@/lib/pagination';

export function communityUrl(path: string, query: Record<string, string | number | undefined>, anchor?: string) {
  const params = new URLSearchParams();
  for (const [key, value] of Object.entries(query)) if (value !== undefined && value !== '') params.set(key, String(value));
  return `${path}${params.size ? `?${params}` : ''}${anchor ? `#${anchor}` : ''}`;
}

const dates = new Intl.DateTimeFormat('vi-VN', { dateStyle: 'short', timeStyle: 'short', timeZone: 'Asia/Ho_Chi_Minh' });
const fullDates = new Intl.DateTimeFormat('vi-VN', { dateStyle: 'full', timeStyle: 'long', timeZone: 'Asia/Ho_Chi_Minh' });
const relativeDates = new Intl.RelativeTimeFormat('vi-VN');
const intervals = [['year', 31536000], ['month', 2592000], ['week', 604800], ['day', 86400], ['hour', 3600], ['minute', 60]] as const;
export function CommunityTime({ date, relative = false }: { date: Date; relative?: boolean }) {
  const elapsed = Math.max(0, Math.floor((Date.now() - date.getTime()) / 1000));
  const interval = intervals.find(([, seconds]) => elapsed >= seconds);
  const label = interval ? relativeDates.format(-Math.floor(elapsed / interval[1]), interval[0]) : 'Vừa xong';
  return <time dateTime={date.toISOString()} title={fullDates.format(date)}>{relative ? label : dates.format(date)}</time>;
}

export function EntryBody({ body, spoiler, deleted }: { body: string; spoiler: boolean; deleted: boolean }) {
  if (deleted) return <p className="muted"><em>Bình luận đã bị xoá</em></p>;
  const content = <div className="statement-body"><Markdown markdown={body} /></div>;
  return spoiler ? <details className="community-spoiler"><summary><span>Hiện lời giải</span><span>Ẩn lời giải</span></summary>{content}</details> : content;
}

function DiscussionEntry({ entry, user, scopeId, type, locked }: { entry: Entry; user: Viewer | null; scopeId: string; type: 'comment' | 'post'; locked: boolean }) {
  const isComment = type === 'comment';
  const defaults = { type, scopeId };
  const tone = [...entry.username.toLowerCase()].reduce((hash, char) => (hash * 31 + char.codePointAt(0)!) % 4, 0) + 1;
  const editable = !entry.deleted_at && user;
  return <article id={`entry-${entry.id}`} className="community-entry">
    {!entry.deleted_at && <header className="line community-meta entry-header">
      <span className="entry-avatar" data-tone={tone} aria-hidden="true">{[...entry.username][0]?.toLocaleUpperCase('vi-VN')}</span>
      <strong>{entry.username}</strong>{entry.author_role === 'admin' && <span className="tag">Admin</span>}<CommunityTime date={entry.created_at} relative />
      {entry.edited_at && <span>(đã sửa)</span>}</header>}
    <DiscussionEntryContent key={entry.edited_at?.toISOString()}
      reply={editable && canReply(locked) ? { command: { ...defaults, op: 'new-entry', targetId: entry.id }, body: entry.parent_id ? `@${entry.username} ` : '', spoiler: isComment ? false : undefined } : undefined}
      edit={editable && canEdit(user, entry.user_id) ? { command: { ...defaults, op: 'edit-entry', id: entry.id }, body: entry.body, spoiler: isComment ? entry.has_spoiler : undefined } : undefined}
      remove={editable && canDelete(user, entry.user_id) ? { ...defaults, op: 'delete', id: entry.id } : undefined}>
      <EntryBody body={entry.body} spoiler={entry.has_spoiler} deleted={Boolean(entry.deleted_at)} />
    </DiscussionEntryContent>
  </article>;
}

export async function Discussion({ type, scopeId, path, search, user, locked = false }: { type: 'comment' | 'post'; scopeId: string;
  path: string; search: Search; user: Viewer | null; locked?: boolean }) {
  const oldest = param(search, 'sort') === 'oldest';
  const root = inputId(param(search, 'root'));
  const target = root ? inputId(param(search, 'entry')) : undefined;
  const { groups, window, count } = await listDiscussion(type, scopeId, Number(param(search, 'page')), pageSize(param(search, 'size')), oldest, root, target);
  const link = (query: Search) => queryUrl(path, search, { page: undefined, root: undefined, entry: undefined, ...query }, 'discussion');
  const isComment = type === 'comment';
  const entryProps = { user, scopeId, type, locked };
  return <section className="panel exam-panel community-panel discussion-panel" id="discussion" aria-label={isComment ? 'Thảo luận' : 'Trả lời'}>
    <header className="line exam-head discussion-heading">
      <Mascot code={isComment ? 'BA' : 'PM'} /><h2>{isComment ? 'Thảo luận' : 'Trả lời'}</h2>
      <span className="tag">{count} {isComment ? 'bình luận' : 'trả lời'}</span>
      <DiscussionSort key={String(oldest)} oldest={oldest} newestUrl={link({ sort: undefined, root })} oldestUrl={link({ sort: 'oldest', root })} />
    </header>
    <div className="exam-body community-discussion">
    {root && <Link href={link({})}>← Tất cả thảo luận</Link>}
    {!root && (locked ? <p className="muted">Chủ đề đã khoá, không thể trả lời.</p> : user ?
      <CommunityForm command={{ op: 'new-entry', type, scopeId }} label={isComment ? 'Gửi bình luận' : 'Gửi trả lời'} spoiler={isComment ? false : undefined} /> :
      <p className="community-invite"><Link href="/login">Đăng nhập</Link> để tham gia thảo luận.</p>)}
    {!groups.length && <div className="empty discussion-empty"><Mascot code={isComment ? 'BA' : 'PM'} /><p>{root ? 'Luồng này không còn nội dung để hiển thị.' : 'Chưa có thảo luận. Hãy mở đầu bằng một câu hỏi hoặc chia sẻ của bạn!'}</p></div>}
    {groups.map(group => <div className="community-group" key={group.entry.id}>
      <DiscussionEntry {...entryProps} entry={group.entry} />
      {group.replies.length > 0 && <div className="community-replies">{group.replies.map(reply => <DiscussionEntry {...entryProps} entry={reply} key={reply.id} />)}
        {!root && group.more && <Link href={link({ root: group.entry.id })}>Xem thêm trả lời →</Link>}</div>}
    </div>)}
    <Pager window={window} path={path} search={search} noun={root ? 'Trả lời' : 'Thảo luận'} anchor="discussion" />
    </div>
  </section>;
}
