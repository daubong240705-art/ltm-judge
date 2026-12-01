'use client';

import Editor, { loader } from '@monaco-editor/react';
import { useCallback, useEffect, useRef, useState, type FormEvent } from 'react';
import { validPath, type SourceFile, type Workspace } from '@/lib/files';
import { Mascot } from './Mascot';
import { messageOf, mutate } from './client';

loader.config({ paths: { vs: '/monaco/vs' } });

export function WorkspaceEditor({ slug, versionId, initial, starter, model }: { slug: string; versionId: string;
  initial: Workspace; starter: Workspace; model?: SourceFile }) {
  const [value, change] = useState(initial);
  const [active, select] = useState(initial.files[0].path);
  const [dialog, setDialog] = useState<'new' | 'rename' | null>(null);
  const [pathInput, setPathInput] = useState('');
  const [saveState, setSaveState] = useState('');
  const [error, setError] = useState('');
  const [saveError, setSaveError] = useState('');
  const [busy, setBusy] = useState(false);
  const [dark, setDark] = useState(true);
  const saved = useRef(initial);
  const sequence = useRef(Promise.resolve());
  const current = value.files.find(file => file.path === active) ?? value.files[0];

  useEffect(() => {
    const sync = () => setDark(document.documentElement.dataset.theme !== 'light');
    const watcher = new MutationObserver(sync);
    watcher.observe(document.documentElement, { attributes: true, attributeFilter: ['data-theme'] });
    sync();
    return () => watcher.disconnect();
  }, []);

  const save = useCallback((snapshot: Workspace) => {
    const operation = sequence.current.then(async () => {
      if (saved.current === snapshot) return;
      setSaveState('Đang lưu…'); setSaveError('');
      await mutate('draft', { slug, versionId, workspace: snapshot });
      saved.current = snapshot;
      setSaveState('Đã lưu nháp');
    });
    sequence.current = operation.catch(failure => { setSaveState('Chưa lưu được'); setSaveError(messageOf(failure)); });
    return operation;
  }, [slug, versionId]);

  useEffect(() => {
    if (value === initial || busy) return;
    const timer = window.setTimeout(() => { void save(value).catch(() => {}); }, 800);
    return () => window.clearTimeout(timer);
  }, [value, initial, busy, save]);

  useEffect(() => {
    const warn = (event: BeforeUnloadEvent) => { if (value !== saved.current) event.preventDefault(); };
    window.addEventListener('beforeunload', warn);
    return () => window.removeEventListener('beforeunload', warn);
  }, [value]);

  function setFiles(files: SourceFile[], path: string) {
    change({ ...value, files }); select(path); setError('');
  }

  function editPath(event: FormEvent) {
    event.preventDefault();
    const path = pathInput.trim();
    if (!validPath(path) || value.files.some(file => (dialog === 'new' || file.path !== current.path) && file.path.toLowerCase() === path.toLowerCase())) {
      setError('Tên phải là đường dẫn .java hợp lệ và không trùng tên.'); return;
    }
    if (dialog === 'new' && value.files.length >= 128) { setError('Chỉ hỗ trợ tối đa 128 file.'); return; }
    setFiles(dialog === 'new' ? [...value.files, { path, source: '' }] : value.files.map(file => file.path === current.path ? { ...file, path } : file), path);
    setDialog(null);
  }

  async function enqueue(mode: 'run' | 'submit') {
    setBusy(true); setError('');
    try {
      await save(value);
      const { id } = await mutate('submit', { slug, versionId, workspace: value, mode });
      window.location.assign(`/submissions/${id}`);
    } catch (failure) { setError(messageOf(failure)); setBusy(false); }
  }

  return <section className="panel workspace" aria-label="Không gian viết mã">
    <div className="section-head"><div><p className="eyebrow">02 / JAVA 21</p><h2>Không gian viết mã</h2></div><Mascot code="BE" state={busy ? 'working' : 'idle'} /></div>
    <div className="file-tabs" aria-label="Các file Java">{value.files.map(file => <button type="button" key={file.path} disabled={busy}
      aria-pressed={current.path === file.path} onClick={() => { select(file.path); setDialog(null); }}>{file.path}</button>)}</div>
    <div className="file-controls line"><button type="button" disabled={busy} onClick={() => { setPathInput(''); setDialog('new'); setError(''); }}>+ File</button>
      <button type="button" disabled={busy} onClick={() => { setPathInput(current.path); setDialog('rename'); setError(''); }}>Đổi tên</button>
      <button type="button" disabled={busy || value.files.length === 1} onClick={() => {
        if (!window.confirm(`Xóa ${current.path}?`)) return;
        const files = value.files.filter(file => file.path !== current.path); setFiles(files, files[0].path); setDialog(null);
      }}>Xóa file</button>
      <button type="button" disabled={busy} onClick={() => {
        if (window.confirm('Thay tất cả file hiện tại bằng mã khởi đầu?')) { change({ ...starter }); select(starter.files[0].path); setDialog(null); setError(''); }
      }}>Khôi phục mã khởi đầu</button>
    </div>
    {dialog && <form className="line file-controls" onSubmit={editPath}><label>Đường dẫn file<input autoFocus value={pathInput} onChange={event => setPathInput(event.target.value)} placeholder="ví dụ: app/Main.java" required /></label>
      <button disabled={busy}>Lưu tên</button><button type="button" onClick={() => setDialog(null)}>Hủy</button></form>}
    {model && !value.files.some(file => file.path.toLowerCase() === model.path.toLowerCase()) && <div className="file-controls">
      <button disabled={busy || value.files.length >= 128} type="button" onClick={() => setFiles([...value.files, model], model.path)}>+ Thêm lớp mẫu {model.path}</button></div>}
    <div className="editor"><Editor height="460px" language="java" theme={dark ? 'vs-dark' : 'light'} path={`file:///${current.path.split('/').map(encodeURIComponent).join('/')}`}
      value={current.source} onChange={source => { if (!busy) change(previous => ({ ...previous, files: previous.files.map(file => file.path === current.path ? { ...file, source: source ?? '' } : file) })); }}
      options={{ fontSize: 14, minimap: { enabled: false }, scrollBeyondLastLine: false, automaticLayout: true, readOnly: busy, ariaLabel: `Mã nguồn ${current.path}` }}
      loading={<p>Đang tải Monaco…</p>} /></div>
    <div className="file-controls"><label>Lớp chứa <code>main</code> (để trống để tự tìm)<input disabled={busy} value={value.mainClass}
      onChange={event => change({ ...value, mainClass: event.target.value })} placeholder="ví dụ: app.Main" /></label></div>
    <div className="workspace-actions line"><button type="button" disabled={busy} onClick={() => enqueue('run')}>▷ Chạy thử</button>
      <button type="button" className="primary" disabled={busy} onClick={() => enqueue('submit')}>Nộp bài →</button>
      <span className="muted" role="status">{saveState || 'Tự lưu nháp'}</span></div>
    {saveError && <p className="error file-controls" role="alert">{saveError} <button type="button" disabled={busy} onClick={() => { void save(value).catch(() => {}); }}>Lưu lại</button></p>}
    {error && <p className="error file-controls" role="alert">{error}</p>}
  </section>;
}
