'use client';

import { useId, useLayoutEffect, useRef, useState, type FormEvent } from 'react';
import { useRouter } from 'next/navigation';
import { categories, categoryKeys } from '@/lib/community-categories';
import { messageOf, mutate } from './client';
import { Select } from './Select';
import { Markdown } from './Statement';
import { characterCount, commentLimit, formatComment, threadLimit } from '@/lib/comment-editor';

export type Payload = Record<string, string | boolean>;

const tools = [ ['bold', 'Đậm', 'B'], ['code', 'Mã nội tuyến', '`mã`'], ['block', 'Khối mã', '```'], ['link', 'Liên kết', '↗'] ] as const;

export function CommentPreview({ body }: { body: string }) {
  return <div className="statement-body comment-preview">{body.trim() ? <Markdown markdown={body} /> : <p className="muted">Chưa có nội dung để xem trước.</p>}</div>;
}

export function CommunityForm({ command, label, initialBody = '', initialTitle, thread = false, admin = false, spoiler,
  redirectTo, onDone, onCancel }: { command: Payload; label: string; initialBody?: string; initialTitle?: string; thread?: boolean;
  admin?: boolean; spoiler?: boolean; redirectTo?: string; onDone?: () => void; onCancel?: () => void }) {
  const router = useRouter();
  const [busy, setBusy] = useState(false);
  const [message, setMessage] = useState('');
  const [body, setBody] = useState(initialBody);
  const [hasSpoiler, setHasSpoiler] = useState(spoiler ?? false);
  const [preview, setPreview] = useState(false);
  const textarea = useRef<HTMLTextAreaElement>(null);
  const editorId = useId();
  const limit = thread ? threadLimit : commentLimit;
  const count = characterCount(body);
  useLayoutEffect(() => {
    const field = textarea.current;
    if (!field) return;
    const resize = () => { field.style.height = 'auto'; field.style.height = `${field.scrollHeight + field.offsetHeight - field.clientHeight}px`; };
    resize();
    window.addEventListener('resize', resize);
    return () => window.removeEventListener('resize', resize);
  }, [body, preview]);

  function format(kind: Parameters<typeof formatComment>[3]) {
    const field = textarea.current;
    if (!field) return;
    const next = formatComment(body, field.selectionStart, field.selectionEnd, kind);
    setBody(next.text);
    requestAnimationFrame(() => { field.focus(); field.setSelectionRange(next.selectionStart, next.selectionEnd); });
  }
  async function submit(event: FormEvent<HTMLFormElement>) {
    event.preventDefault();
    if (busy || !count || count > limit) return;
    const form = event.currentTarget;
    const fields = new FormData(form);
    setBusy(true);
    setMessage('');
    try {
      const result = await mutate('community', { ...command, ...Object.fromEntries(fields), body, spoiler: hasSpoiler });
      if (redirectTo) router.push(redirectTo === 'new-thread' ? `/forum/${result.id}` : redirectTo);
      else {
        if (command.op === 'new-entry') { setBody(initialBody); setHasSpoiler(spoiler ?? false); setPreview(false); }
        const disclosure = form.closest('details.community-control');
        if (disclosure instanceof HTMLDetailsElement) disclosure.open = false;
        setMessage('Đã lưu.');
        onDone?.();
      }
      router.refresh();
    } catch (error) { setMessage(messageOf(error)); }
    finally { setBusy(false); }
  }
  return <form className="community-form" onSubmit={submit}>
    {thread && <>
      {command.op === 'new-thread' && <Select inline label="Chuyên mục" name="category" initial="questions"
        options={categoryKeys.filter(key => admin || key !== 'announcements').map(key => ({ value: key, label: categories[key] }))} />}
      <label>Tiêu đề<input name="title" required minLength={5} defaultValue={initialTitle} /></label>
    </>}
    <div className="comment-editor">
      <div className="line comment-toolbar">
        <div className="line" role="group" aria-label="Chế độ soạn thảo">
          <button type="button" aria-pressed={!preview} onClick={() => setPreview(false)}>Soạn</button>
          <button type="button" aria-pressed={preview} onClick={() => setPreview(true)}>Xem trước</button>
        </div>
        {!preview && <div className="line" role="group" aria-label="Định dạng Markdown">{tools.map(([kind, title, icon]) =>
          <button type="button" key={kind} aria-label={title} title={title} onClick={() => format(kind)}>{icon}</button>)}</div>}
      </div>
      {preview ? <CommentPreview body={body} /> : <textarea id={editorId} ref={textarea} aria-label="Nội dung" aria-required="true" aria-describedby={`${editorId}-count`}
        name="body" rows={thread ? 8 : 3} value={body} placeholder="Viết nội dung của bạn…" onChange={event => setBody(event.target.value)} />}
    </div>
    <div className="line comment-footer">
      {spoiler !== undefined && <label className="community-check"><input name="spoiler" type="checkbox" role="switch" checked={hasSpoiler}
        onChange={event => setHasSpoiler(event.target.checked)} /> Có lời giải</label>}
      <span id={`${editorId}-count`} className="comment-count" data-over={count > limit}>{count.toLocaleString('vi-VN')} / {limit.toLocaleString('vi-VN')} ký tự</span>
      {onCancel && <button type="button" className="quiet" disabled={busy} onClick={onCancel}>Huỷ</button>}
      <button type="submit" className="primary" disabled={busy || !count || count > limit}>{busy ? 'Đang lưu…' : label}</button>
    </div>
    {message && <span role="status">{message}</span>}
  </form>;
}

export function CommunityAction({ command, children, confirm, redirectTo }: { command: Payload; children: React.ReactNode; confirm?: string; redirectTo?: string }) {
  const router = useRouter();
  const [busy, setBusy] = useState(false);
  const [error, setError] = useState('');
  const dialog = useRef<HTMLDialogElement>(null);
  const dialogTitle = useId();
  async function run() {
    setBusy(true);
    setError('');
    try {
      await mutate('community', command);
      dialog.current?.close();
      if (redirectTo) router.replace(redirectTo);
      router.refresh();
    } catch (failure) { setError(messageOf(failure)); }
    finally { setBusy(false); }
  }
  return <><button type="button" className="community-action" disabled={busy} onClick={() => {
    if (confirm) { setError(''); dialog.current?.showModal(); } else void run();
  }}>{children}</button>
    {confirm ? <dialog ref={dialog} className="panel community-dialog" aria-labelledby={dialogTitle} onCancel={event => { if (busy) event.preventDefault(); }}>
      <h3 id={dialogTitle}>{confirm}</h3><p className="muted">Không thể hoàn tác thao tác này.</p>
      {error && <p role="alert">{error}</p>}
      <div className="line"><button type="button" autoFocus disabled={busy} onClick={() => dialog.current?.close()}>Huỷ</button>
        <button type="button" className="primary" disabled={busy} onClick={run}>{busy ? 'Đang xoá…' : 'Xác nhận xoá'}</button></div>
    </dialog> : error && <span role="alert">{error}</span>}</>;
}
