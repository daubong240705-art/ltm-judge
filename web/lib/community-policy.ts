import { z } from 'zod';
import { HttpError } from './http';
import type { Viewer } from './security';
import type { Category } from './community-categories';

export const uuid = z.string().uuid();
export const inputId = (value?: string) => uuid.safeParse(value).success ? value : undefined;
export const pageNumber = (value?: string) => /^\d{1,5}$/.test(value ?? '') ? Math.max(1, Number(value)) : 1;
export const canEdit = (user: Viewer, owner: string) => user.id === owner;
export const canDelete = (user: Viewer, owner: string) => canEdit(user, owner) || canModerate(user);
export const canModerate = (user: Viewer) => user.role === 'admin';
export const canStartThread = (user: Viewer, category: Category) => category !== 'announcements' || canModerate(user);
export const canReply = (locked: boolean) => !locked;

export async function communityQuota(check: (scope: string, id: string, limit: number, seconds: number) => Promise<void>, id: string) {
  await check('community-minute', id, 5, 60);
  await check('community-day', id, 100, 86400);
}

export function mentionNames(text: string) {
  const prose = text.replace(/^\s*(`{3,}|~{3,})[^\n]*\n[\s\S]*?(?:^\s*\1[ \t]*$|(?![\s\S]))/gm, ' ')
    .replace(/(`+)[^\n]+?\1(?!`)/g, ' ').replace(/!?\[[^\]\n]*\]\([^\s\n]*\)/g, ' ');
  return [...new Set([...prose.matchAll(/(?<![\p{L}\p{N}_@./-])@([a-z0-9_-]{3,32})(?![\p{L}\p{N}_-])/giu)]
    .map(match => match[1].toLowerCase()))];
}

export function replyShape(target: { id: string; parent_id: string | null; username: string }, body: string) {
  const prefix = `@${target.username}`;
  return { parent: target.parent_id ?? target.id,
    body: target.parent_id && !body.startsWith(`${prefix} `) ? `${prefix} ${body}` : body };
}

export function notificationRecipients(actor: string, replies: string[], mentions: string[]) {
  const recipients = new Map<string, 'reply' | 'mention'>();
  for (const id of mentions) if (id !== actor) recipients.set(id, 'mention');
  for (const id of replies) if (id !== actor) recipients.set(id, 'reply');
  return recipients;
}

export function checkedBody(text: string, max: number) {
  if ([...text].length > max) throw new HttpError(400, `Nội dung không được vượt quá ${max.toLocaleString('vi-VN')} ký tự.`);
  return text;
}
