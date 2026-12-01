'use client';

import { useState, type FormEvent } from 'react';
import { useRouter } from 'next/navigation';
import { categories, categoryKeys } from '@/lib/community-categories';
import { messageOf, mutate } from './client';
import { Select } from './Select';

type Payload = Record<string, string | boolean>;

export function CommunityForm({ command, label, initialBody = '', initialTitle, thread = false, admin = false, spoiler,
  redirectTo }: { command: Payload; label: string; initialBody?: string; initialTitle?: string; thread?: boolean;
  admin?: boolean; spoiler?: boolean; redirectTo?: string }) {
  const router = useRouter();
  const [busy, setBusy] = useState(false);
  const [message, setMessage] = useState('');
  async function submit(event: FormEvent<HTMLFormElement>) {
    event.preventDefault();
    const form = event.currentTarget;
    const fields = new FormData(form);
    setBusy(true);
    setMessage('');
    try {
      const result = await mutate('community', { ...command, ...Object.fromEntries(fields), spoiler: fields.has('spoiler') });
      if (redirectTo) router.push(redirectTo === 'new-thread' ? `/forum/${result.id}` : redirectTo);
      else {
        if (command.op === 'new-entry') form.reset();
        const disclosure = form.closest('details.community-control');
        if (disclosure instanceof HTMLDetailsElement) disclosure.open = false;
        setMessage('Đã lưu.');
      }
      router.refresh();
    } catch (error) { setMessage(messageOf(error)); }
    finally { setBusy(false); }
  }
  return <form className="community-form" onSubmit={submit}>
    {thread && <>
      {command.op === 'new-thread' && <Select label="Chuyên mục" name="category" initial="questions"
        options={categoryKeys.filter(key => admin || key !== 'announcements').map(key => ({ value: key, label: categories[key] }))} />}
      <label>Tiêu đề<input name="title" required minLength={5} defaultValue={initialTitle} /></label>
    </>}
    <label>Nội dung <span className="muted">· Markdown · tối đa {thread ? '20.000' : '5.000'} ký tự</span>
      <textarea name="body" rows={thread ? 8 : 4} required defaultValue={initialBody} /></label>
    {spoiler !== undefined && <label className="community-check"><input name="spoiler" type="checkbox" defaultChecked={spoiler} /> Có lời giải</label>}
    <div className="line"><button type="submit" disabled={busy}>{busy ? 'Đang lưu…' : label}</button>
      {message && <span role="status">{message}</span>}</div>
  </form>;
}

export function CommunityAction({ command, children, confirm, redirectTo }: { command: Payload; children: React.ReactNode; confirm?: string; redirectTo?: string }) {
  const router = useRouter();
  const [busy, setBusy] = useState(false);
  const [error, setError] = useState('');
  async function run() {
    if (confirm && !window.confirm(confirm)) return;
    setBusy(true);
    setError('');
    try {
      await mutate('community', command);
      if (redirectTo) router.replace(redirectTo);
      router.refresh();
    } catch (failure) { setError(messageOf(failure)); }
    finally { setBusy(false); }
  }
  return <><button type="button" className="community-action" disabled={busy} onClick={run}>{children}</button>{error && <span role="alert">{error}</span>}</>;
}
