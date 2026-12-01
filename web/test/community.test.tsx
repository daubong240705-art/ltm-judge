import { renderToStaticMarkup } from 'react-dom/server';
import { beforeEach, describe, expect, it, vi } from 'vitest';
import { EntryBody } from '../components/Discussion';
import { CommentPreview, CommunityForm } from '../components/CommunityForm';
import { characterCount, formatComment } from '../lib/comment-editor';
import { mutateCommunity } from '../lib/community';
import { canDelete, canEdit, canModerate, canReply, canStartThread, checkedBody, communityQuota, mentionNames } from '../lib/community-policy';
import { quota } from '../lib/http';
import type { Viewer } from '../lib/security';

const { query } = vi.hoisted(() => ({ query: vi.fn() }));
vi.mock('../lib/db', () => ({ db: { query }, transaction: (work: (client: { query: typeof query }) => unknown) => work({ query }) }));
vi.mock('../lib/http', async importOriginal => ({ ...await importOriginal<typeof import('../lib/http')>(), quota: vi.fn() }));
vi.mock('next/navigation', () => ({ useRouter: () => ({}) }));

const user: Viewer = { id: '8afa44bc-27f9-4183-8a09-27a4aa036d35', username: 'student', role: 'user', student_code: null };
const admin: Viewer = { ...user, id: 'a95632cf-4222-4e21-a68b-58a0a455c01c', username: 'admin', role: 'admin' };
const scope = '05c506bb-ac84-4bfd-97fb-8871401cad3d';
const root = 'caed904e-5fb2-4b49-ae76-019606191db2';
const target = '30d665ae-0464-416d-8427-f5a1b52be8f1';
const reply = '24f817b3-d48d-4055-83dd-1f67617c8440';

beforeEach(() => {
  query.mockReset();
  vi.mocked(quota).mockReset().mockResolvedValue(undefined);
});

it('grants only owners edit access and only admins moderation and announcement rights', () => {
  expect(canEdit(user, user.id)).toBe(true);
  expect(canEdit(admin, user.id)).toBe(false);
  expect(canDelete(admin, user.id)).toBe(true);
  expect(canDelete(user, user.id)).toBe(true);
  expect(canDelete(user, admin.id)).toBe(false);
  expect(canModerate(user)).toBe(false);
  expect(canModerate(admin)).toBe(true);
  expect(canStartThread(user, 'announcements')).toBe(false);
  expect(canStartThread(admin, 'announcements')).toBe(true);
  expect(canReply(true)).toBe(false);
});

it('renders spoilers closed and omits the deleted body', () => {
  const spoiler = renderToStaticMarkup(<EntryBody body="Lời giải" spoiler deleted={false} />);
  expect(spoiler).toContain('<details class="community-spoiler"><summary>');
  expect(spoiler).not.toMatch(/<details[^>]+\bopen\b/);
  expect(spoiler).toContain('Lời giải');
  const deleted = renderToStaticMarkup(<EntryBody body="Không hiện" spoiler deleted />);
  expect(deleted).toContain('Bình luận đã bị xoá');
  expect(deleted).not.toContain('Không hiện');
});

it('counts Unicode characters and ignores duplicate, code and email mentions', () => {
  expect(checkedBody('😀'.repeat(5000), 5000)).toHaveLength(10000);
  expect(() => checkedBody('😀'.repeat(5001), 5000)).toThrow();
  expect(mentionNames('@Alice (@alice), a@domain.vn `@code`\n\n```java\n@inside\n```\n@Bob')).toEqual(['alice', 'bob']);
});

it('renders a shared composer with preview, Markdown controls and an optional spoiler switch', () => {
  const command = { op: 'new-entry', type: 'comment', scopeId: scope };
  const render = (body: string, type = 'comment') => renderToStaticMarkup(<CommunityForm
    command={{ ...command, type }} label="Gửi" initialBody={body} spoiler={type === 'comment' ? false : undefined} />);
  const empty = render('  ');
  expect(empty).toContain('Xem trước');
  expect(empty).toContain('aria-label="Khối mã"');
  expect(empty).toContain('role="switch"');
  expect(empty).toMatch(/<button[^>]*type="submit"[^>]*disabled/);
  expect(render('😀'.repeat(5001))).toMatch(/data-over="true"/);
  const reply = render('Nội dung', 'post');
  expect(reply).not.toContain('role="switch"');
  expect(reply).not.toMatch(/<button[^>]*type="submit"[^>]*disabled/);
  expect(characterCount(' 😀 ')).toBe(1);
  expect(formatComment('😀 mã', 3, 5, 'code')).toEqual({ text: '😀 `mã`', selectionStart: 4, selectionEnd: 6 });
});

it('renders comment preview without executable HTML, active unsafe links or images', () => {
  const markup = renderToStaticMarkup(<CommentPreview body={'**Đậm** [hợp lệ](https://example.com) [sai](javascript:alert%281%29)\n\n<img src=x onerror=alert(1)> ![ảnh](https://example.com/a.png)'} />);
  expect(markup).toContain('<strong>Đậm</strong>');
  expect(markup).toContain('href="https://example.com/"');
  expect(markup).toContain('&lt;img');
  expect(markup).not.toMatch(/<img|href="javascript:/i);
});

it('uses the shared minute and day quota and short-circuits rejected writes', async () => {
  const check = vi.fn().mockResolvedValue(undefined);
  await communityQuota(check, user.id);
  expect(check.mock.calls).toEqual([['community-minute', user.id, 5, 60], ['community-day', user.id, 100, 86400]]);
  vi.mocked(quota).mockRejectedValueOnce({ status: 429 });
  await expect(mutateCommunity(user, { op: 'new-entry', type: 'comment', scopeId: scope, body: 'Bình luận' })).rejects.toMatchObject({ status: 429 });
  expect(query).not.toHaveBeenCalled();
});

describe('community mutations', () => {
  it('flattens a reply to a reply, adds @name and notifies once even when mentioned', async () => {
    query.mockResolvedValueOnce({ rows: [user] }).mockResolvedValueOnce({ rowCount: 1 })
      .mockResolvedValueOnce({ rows: [{ id: target, parent_id: root, user_id: admin.id, username: admin.username }] })
      .mockResolvedValueOnce({ rows: [{ id: reply }] }).mockResolvedValueOnce({ rows: [{ id: admin.id }, { id: user.id }] })
      .mockResolvedValueOnce({ rowCount: 1 });
    await expect(mutateCommunity(user, { op: 'new-entry', type: 'comment', scopeId: scope, targetId: target, body: 'Cảm ơn @student', spoiler: true }))
      .resolves.toEqual({ id: reply });
    expect(query).toHaveBeenNthCalledWith(4, expect.stringContaining('INSERT INTO comments'), [scope, user.id, root, '@admin Cảm ơn @student', true]);
    expect(query).toHaveBeenNthCalledWith(6, expect.stringContaining('INSERT INTO notifications'), [user.id, 'comment', reply, [admin.id], ['reply']]);
  });

  it('notifies the topic owner on a direct forum reply', async () => {
    query.mockResolvedValueOnce({ rows: [user] }).mockResolvedValueOnce({ rows: [{ locked: false, user_id: admin.id }] })
      .mockResolvedValueOnce({ rows: [{ id: reply }] }).mockResolvedValueOnce({ rowCount: 1 })
      .mockResolvedValueOnce({ rows: [] }).mockResolvedValueOnce({ rowCount: 1 });
    await mutateCommunity(user, { op: 'new-entry', type: 'post', scopeId: scope, body: 'Cảm ơn' });
    expect(query).toHaveBeenNthCalledWith(6, expect.stringContaining('INSERT INTO notifications'), [user.id, 'post', reply, [admin.id], ['reply']]);
  });

  it('rejects replies to locked topics and users locked since session lookup', async () => {
    const command = { op: 'new-entry', type: 'post', scopeId: scope, body: 'Trả lời' };
    query.mockResolvedValueOnce({ rows: [user] }).mockResolvedValueOnce({ rows: [{ locked: true }] });
    await expect(mutateCommunity(user, command)).rejects.toMatchObject({ status: 409 });
    expect(query).toHaveBeenCalledTimes(2);
    query.mockReset().mockResolvedValueOnce({ rows: [] });
    await expect(mutateCommunity(user, command)).rejects.toMatchObject({ status: 401 });
    expect(query).toHaveBeenCalledTimes(1);
  });

  it.each(['pinned', 'locked'])('rejects non-admin changes to %s and permits admin changes', async field => {
    const command = { op: 'moderate', field, id: scope, value: true };
    query.mockResolvedValueOnce({ rows: [user] });
    await expect(mutateCommunity(user, command)).rejects.toMatchObject({ status: 403 });
    query.mockReset().mockResolvedValueOnce({ rows: [admin] }).mockResolvedValueOnce({ rows: [{ id: scope }] }).mockResolvedValueOnce({ rowCount: 1 });
    await mutateCommunity(admin, command);
    expect(query).toHaveBeenLastCalledWith(`UPDATE forum_threads SET ${field}=$2 WHERE id=$1`, [scope, true]);
  });
});
