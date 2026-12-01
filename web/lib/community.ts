import { z } from 'zod';
import type { PoolClient } from 'pg';
import { db, transaction } from './db';
import { denied, HttpError, missing, quota } from './http';
import type { Viewer } from './security';
import { canDelete, canEdit, canModerate, canReply, canStartThread, checkedBody, communityQuota, mentionNames, notificationRecipients, replyShape, uuid } from './community-policy';
import { categoryKeys, type Category } from './community-categories';
import { pageWindow, type PageSize } from './pagination';

export type Ref = 'comment' | 'thread' | 'post';
export type Entry = { id: string; parent_id: string | null; user_id: string; username: string; body: string;
  has_spoiler: boolean; created_at: Date; edited_at: Date | null; deleted_at: Date | null; author_role?: Viewer['role'] };
export type Thread = Omit<Entry, 'parent_id' | 'has_spoiler'> & { title: string; category: Category; pinned: boolean;
  locked: boolean; last_activity_at: Date; replies: number };
const discussion = {
  comment: { table: 'comments', scopeColumn: 'problem_id', extra: '' },
  post: { table: 'forum_posts', scopeColumn: 'thread_id', extra: ', false AS has_spoiler' },
} as const;
const postText = (limit: number) => z.string().trim().refine(text => !text.includes('\0') && [...text].length <= limit && text.length > 0);
const threadText = { title: postText(150).refine(text => [...text].length >= 5), body: postText(20000) };
const entryType = z.enum(['comment', 'post']);
const entryText = { body: postText(5000), spoiler: z.boolean().default(false) };
const command = z.discriminatedUnion('op', [
  z.object({ op: z.literal('new-thread'), category: z.enum(categoryKeys), ...threadText }),
  z.object({ op: z.literal('edit-thread'), id: uuid, ...threadText }),
  z.object({ op: z.literal('moderate'), id: uuid, field: z.enum(['locked', 'pinned']), value: z.boolean() }),
  z.object({ op: z.literal('new-entry'), type: entryType, scopeId: uuid, targetId: uuid.optional(), ...entryText }),
  z.object({ op: z.literal('edit-entry'), type: entryType, id: uuid, scopeId: uuid, ...entryText }),
  z.object({ op: z.literal('delete'), type: z.enum(['comment', 'post', 'thread']), id: uuid, scopeId: uuid.optional() }),
  z.object({ op: z.literal('read'), id: uuid.optional() }),
]);

function requirePermission(allowed: boolean) {
  if (!allowed) throw new HttpError(403, 'Bạn không có quyền thực hiện thao tác này.');
}

async function notify(client: PoolClient, actor: string, type: Ref, ref: string, text: string, replies: string[] = []) {
  const mentions = mentionNames(text);
  const { rows } = await client.query<{ id: string }>('SELECT id FROM users WHERE username_key=ANY($1::text[]) AND locked_at IS NULL', [mentions]);
  const recipients = [...notificationRecipients(actor, replies, rows.map(row => row.id))];
  if (!recipients.length) return;
  await client.query(`INSERT INTO notifications (user_id,actor_id,kind,ref_type,ref)
    SELECT recipient,$1,kind,$2,$3 FROM unnest($4::uuid[], $5::text[]) AS targets(recipient,kind)
    ON CONFLICT (user_id,ref_type,ref) DO NOTHING`, [actor, type, ref, recipients.map(([id]) => id), recipients.map(([, kind]) => kind)]);
}

async function lockThread(client: PoolClient, id: string) {
  const { rows: [thread] } = await client.query<Thread>('SELECT * FROM forum_threads WHERE id=$1 AND deleted_at IS NULL FOR UPDATE', [id]);
  if (!thread) throw missing();
  return thread;
}

async function findEntry(client: PoolClient, type: 'comment' | 'post', scopeId: string, id: string) {
  const { table, scopeColumn } = discussion[type];
  const { rows: [entry] } = await client.query<Entry>(`SELECT entry.*, users.username FROM ${table} entry JOIN users ON users.id=entry.user_id
    WHERE entry.${scopeColumn}=$1 AND entry.id=$2 AND entry.deleted_at IS NULL`, [scopeId, id]);
  if (!entry) throw missing();
  return entry;
}

export async function mutateCommunity(sessionUser: Viewer, payload: unknown) {
  const parsed = command.safeParse(payload);
  if (!parsed.success) throw new HttpError(400, 'Dữ liệu không hợp lệ. Tiêu đề cần 5–150 ký tự, chủ đề tối đa 20.000 và bình luận hoặc trả lời tối đa 5.000 ký tự.');
  const data = parsed.data;
  if (data.op === 'read') {
    await db.query('UPDATE notifications SET read_at=now() WHERE user_id=$1 AND read_at IS NULL AND ($2::uuid IS NULL OR id=$2)', [sessionUser.id, data.id ?? null]);
    return {};
  }
  if (data.op.startsWith('new-') || data.op.startsWith('edit-')) await communityQuota(quota, sessionUser.id);
  return transaction(async client => {
    const { rows: [user] } = await client.query<Viewer>('SELECT id, username, student_code, role FROM users WHERE id=$1 AND locked_at IS NULL FOR SHARE', [sessionUser.id]);
    if (!user) throw denied();
    if (data.op === 'new-thread') {
      requirePermission(canStartThread(user, data.category));
      const { rows: [{ id }] } = await client.query<{ id: string }>(`INSERT INTO forum_threads (category,title,body,user_id)
        VALUES ($1,$2,$3,$4) RETURNING id`, [data.category, data.title, data.body, user.id]);
      await notify(client, user.id, 'thread', id, `${data.title}\n\n${data.body}`);
      return { id };
    }
    if (data.op === 'edit-thread' || data.op === 'moderate' || (data.op === 'delete' && data.type === 'thread')) {
      if (data.op === 'moderate') requirePermission(canModerate(user));
      const thread = await lockThread(client, data.id);
      if (data.op === 'moderate') {
        const field = data.field === 'locked' ? 'locked' : 'pinned';
        await client.query(`UPDATE forum_threads SET ${field}=$2 WHERE id=$1`, [data.id, data.value]);
      } else if (data.op === 'edit-thread') {
        requirePermission(canEdit(user, thread.user_id));
        await client.query('UPDATE forum_threads SET title=$2,body=$3,edited_at=now() WHERE id=$1', [data.id, data.title, data.body]);
        await notify(client, user.id, 'thread', data.id, `${data.title}\n\n${data.body}`);
      } else {
        requirePermission(canDelete(user, thread.user_id));
        await client.query("UPDATE forum_threads SET deleted_at=now(),body='' WHERE id=$1", [data.id]);
      }
      return {};
    }
    const { type, scopeId } = data;
    if (!scopeId || type === 'thread') throw missing();
    const { table, scopeColumn } = discussion[type];
    const thread = type === 'post' ? await lockThread(client, scopeId) : undefined;
    if (type === 'comment') {
      const { rowCount } = await client.query(`SELECT id FROM problems WHERE id=$1 AND EXISTS
        (SELECT 1 FROM problem_versions WHERE problem_id=$1 AND status='published') FOR UPDATE`, [scopeId]);
      if (!rowCount) throw missing();
    }
    if (data.op === 'new-entry') {
      if (thread && !canReply(thread.locked)) throw new HttpError(409, 'Chủ đề đã khoá, không thể trả lời.');
      const target = data.targetId ? await findEntry(client, type, scopeId, data.targetId) : undefined;
      const reply = target ? replyShape(target, data.body) : { parent: null, body: data.body };
      const text = checkedBody(reply.body, 5000);
      const { rows: [{ id }] } = await client.query<{ id: string }>(`INSERT INTO ${table} (${scopeColumn},user_id,parent_id,body${type === 'comment' ? ',has_spoiler' : ''})
        VALUES ($1,$2,$3,$4${type === 'comment' ? ',$5' : ''}) RETURNING id`,
      [scopeId, user.id, reply.parent, text, ...(type === 'comment' ? [data.spoiler] : [])]);
      if (thread) await client.query('UPDATE forum_threads SET last_activity_at=greatest(last_activity_at,now()) WHERE id=$1', [scopeId]);
      await notify(client, user.id, type, id, text, [...(target ? [target.user_id] : []), ...(thread ? [thread.user_id] : [])]);
      return { id };
    }
    const entry = await findEntry(client, type, scopeId, data.id);
    if (data.op === 'edit-entry') {
      requirePermission(canEdit(user, entry.user_id));
      await client.query(`UPDATE ${table} SET body=$2,edited_at=now()${type === 'comment' ? ',has_spoiler=$3' : ''} WHERE id=$1`,
        [data.id, data.body, ...(type === 'comment' ? [data.spoiler] : [])]);
      await notify(client, user.id, type, data.id, data.body);
    } else {
      requirePermission(canDelete(user, entry.user_id));
      await client.query(`UPDATE ${table} SET deleted_at=now(),body='' WHERE id=$1`, [data.id]);
    }
    return {};
  });
}

export async function listDiscussion(type: 'comment' | 'post', scopeId: string, page: number, size: PageSize, oldest: boolean, root?: string, target?: string) {
  const { table, scopeColumn, extra } = discussion[type];
  const direction = oldest ? 'ASC' : 'DESC';
  const fields = `entry.*, users.username, users.role AS author_role${extra}`;
  const rootFilter = `FROM ${table} entry JOIN users ON users.id=entry.user_id
    WHERE entry.${scopeColumn}=$1 AND entry.parent_id IS NULL AND ($2::uuid IS NULL OR entry.id=$2)
    AND (entry.deleted_at IS NULL OR EXISTS (SELECT 1 FROM ${table} child WHERE child.${scopeColumn}=$1 AND child.parent_id=entry.id AND child.deleted_at IS NULL))`;
  const { rows: [count] } = await db.query<{ total: number; visible: number }>(`SELECT
    (${root ? `SELECT count(*)::int FROM ${table} WHERE ${scopeColumn}=$1 AND parent_id=$2 AND deleted_at IS NULL` : `SELECT count(*)::int ${rootFilter}`}) AS total,
    (SELECT count(*)::int FROM ${table} WHERE ${scopeColumn}=$1 AND deleted_at IS NULL
      AND ($2::uuid IS NULL OR id=$2 OR parent_id=$2)) AS visible`, [scopeId, root ?? null]);
  const window = pageWindow(count.total, page, size);
  const { rows: roots } = await db.query<Entry>(`SELECT ${fields} ${rootFilter}
    ORDER BY entry.created_at ${direction}, entry.id ${direction} LIMIT $3 OFFSET $4`,
  [scopeId, root ?? null, root ? 1 : window.limit, root ? 0 : window.offset]);
  const { rows: replies } = await db.query<Entry>(`SELECT child.* FROM unnest($1::uuid[]) AS roots(root_id)
    CROSS JOIN LATERAL (SELECT ${fields} FROM ${table} entry JOIN users ON users.id=entry.user_id
      WHERE entry.${scopeColumn}=$2 AND entry.parent_id=roots.root_id AND entry.deleted_at IS NULL
      ORDER BY (entry.id IS NOT DISTINCT FROM $3::uuid) DESC, entry.created_at ${direction}, entry.id ${direction} LIMIT $4 OFFSET $5) child
    ORDER BY (child.id IS NOT DISTINCT FROM $3::uuid) DESC, child.created_at ${direction}, child.id ${direction}`,
  [roots.map(entry => entry.id), scopeId, target ?? null, root ? window.limit : 6, root ? window.offset : 0]);
  return { window, count: count.visible, groups: roots.map(entry => {
    const children = replies.filter(reply => reply.parent_id === entry.id);
    return { entry, replies: root ? children : children.slice(0, 5), more: !root && children.length > 5 };
  }) };
}

export async function listThreads(category: Category | undefined, search: string, page: number, size: PageSize) {
  const filter = `FROM forum_threads t JOIN users u ON u.id=t.user_id WHERE t.deleted_at IS NULL
    AND ($1::text IS NULL OR t.category=$1) AND strpos(lower(t.title),lower($2))>0`;
  const params = [category ?? null, search];
  const { rows: [count] } = await db.query<{ total: number }>(`SELECT count(*)::int AS total ${filter}`, params);
  const window = pageWindow(count.total, page, size);
  const { rows } = await db.query<Thread>(`SELECT t.id,t.title,t.category,t.user_id,t.pinned,t.locked,t.last_activity_at,u.username,
    (SELECT count(*)::int FROM forum_posts p WHERE p.thread_id=t.id AND p.deleted_at IS NULL) AS replies
    ${filter} ORDER BY t.pinned DESC,t.last_activity_at DESC,t.id DESC LIMIT $3 OFFSET $4`, [...params, window.limit, window.offset]);
  return { rows, window };
}

export async function getThread(id: string) {
  const { rows } = await db.query<Thread>(`SELECT t.*,u.username FROM forum_threads t JOIN users u ON u.id=t.user_id
    WHERE t.id=$1 AND t.deleted_at IS NULL`, [id]);
  return rows[0];
}

export async function unreadCount(userId: string) {
  const { rows } = await db.query<{ count: number }>('SELECT count(*)::int AS count FROM notifications WHERE user_id=$1 AND read_at IS NULL', [userId]);
  return rows[0].count;
}

export async function listNotifications(userId: string, page: number, size: PageSize) {
  const { rows: [count] } = await db.query<{ total: number }>('SELECT count(*)::int AS total FROM notifications WHERE user_id=$1', [userId]);
  const window = pageWindow(count.total, page, size);
  const { rows } = await db.query<{ id: string; username: string; read_at: Date | null; created_at: Date; kind: 'mention' | 'reply';
    ref_type: Ref; ref: string; slug: string | null; root: string | null; thread_id: string | null }>(`SELECT n.*,u.username,
    p.slug,coalesce(c.parent_id,c.id,fp.parent_id,fp.id) AS root,t.id AS thread_id
    FROM notifications n JOIN users u ON u.id=n.actor_id
    LEFT JOIN comments c ON n.ref_type='comment' AND n.ref=c.id AND c.deleted_at IS NULL
    LEFT JOIN problems p ON p.id=c.problem_id AND EXISTS (SELECT 1 FROM problem_versions WHERE problem_id=p.id AND status='published')
    LEFT JOIN forum_posts fp ON n.ref_type='post' AND n.ref=fp.id AND fp.deleted_at IS NULL
    LEFT JOIN forum_threads t ON t.id=CASE WHEN n.ref_type='thread' THEN n.ref ELSE fp.thread_id END AND t.deleted_at IS NULL
    WHERE n.user_id=$1 ORDER BY n.created_at DESC,n.id DESC LIMIT $2 OFFSET $3`, [userId, window.limit, window.offset]);
  return { rows, window };
}

export async function examGuide() {
  const { rows: [thread] } = await db.query<{ id: string }>(`SELECT id FROM forum_threads
    WHERE category='exam-prep' AND pinned AND deleted_at IS NULL AND seed_key LIKE 'exam-guide-%' ORDER BY seed_key LIMIT 1`);
  return thread ? `/forum/${thread.id}` : '/forum?category=exam-prep';
}
