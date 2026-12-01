'use client';

import { useState, type ReactNode } from 'react';
import { useRouter } from 'next/navigation';
import { Select } from './Select';
import { CommunityAction, CommunityForm, type Payload } from './CommunityForm';

export function DiscussionSort({ oldest, newestUrl, oldestUrl }: { oldest: boolean; newestUrl: string; oldestUrl: string }) {
  const router = useRouter();
  return <Select inline name="sort" label="Sắp xếp" initial={oldest ? 'oldest' : 'newest'}
    options={[{ value: 'newest', label: 'Mới nhất' }, { value: 'oldest', label: 'Cũ nhất' }]}
    onChange={value => router.push(value === 'oldest' ? oldestUrl : newestUrl)} />;
}

export function DiscussionEntryContent({ children, reply, edit, remove }: { children: ReactNode;
  reply?: { command: Payload; body: string; spoiler?: boolean }; edit?: { command: Payload; body: string; spoiler?: boolean }; remove?: Payload;
}) {
  const [mode, setMode] = useState<'reply' | 'edit' | null>(null);
  const close = () => setMode(null);
  return <>
    {mode === 'edit' && edit ? <CommunityForm command={edit.command} initialBody={edit.body} spoiler={edit.spoiler}
      label="Lưu chỉnh sửa" onCancel={close} onDone={close} /> : children}
    {(reply || edit || remove) && <div className="community-tools entry-actions">
      {reply && <button type="button" className="community-action" aria-expanded={mode === 'reply'}
        onClick={() => setMode(mode === 'reply' ? null : 'reply')}>Trả lời</button>}
      {edit && <button type="button" className="community-action" aria-expanded={mode === 'edit'}
        onClick={() => setMode(mode === 'edit' ? null : 'edit')}>Sửa</button>}
      {remove && <CommunityAction command={remove} confirm="Xoá nội dung này?">Xoá</CommunityAction>}
    </div>}
    {mode === 'reply' && reply && <CommunityForm command={reply.command} initialBody={reply.body} spoiler={reply.spoiler}
      label="Gửi trả lời" onCancel={close} onDone={close} />}
  </>;
}
