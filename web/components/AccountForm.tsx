'use client';

import Script from 'next/script';
import { useEffect, useRef, useState, type FormEvent } from 'react';
import { messageOf, mutate } from './client';

type Turnstile = { render: (node: HTMLElement, config: { sitekey: string; callback: (token: string) => void;
  'expired-callback': () => void; 'error-callback': () => void }) => string; reset: (id: string) => void; remove: (id: string) => void };
const service = () => (window as Window & { turnstile?: Turnstile }).turnstile;

export function AccountForm({ action, studentCode = '', site = '', adminSetup = false, enabled = true }:
  { action: 'register' | 'login' | 'password' | 'profile' | 'registration-setting'; studentCode?: string;
    site?: string; adminSetup?: boolean; enabled?: boolean }) {
  const [busy, setBusy] = useState(false);
  const [notice, setNotice] = useState({ error: false, text: '' });
  const [ready, setReady] = useState(false);
  const node = useRef<HTMLDivElement>(null);
  const captcha = useRef('');
  const widget = useRef<string | null>(null);
  const auth = action === 'login' || action === 'register';
  const registering = action === 'register';
  const changing = action === 'password';
  useEffect(() => {
    const api = ready && service();
    if (!api || !node.current || !site) return;
    widget.current = api.render(node.current, { sitekey: site, callback: token => { captcha.current = token; },
      'expired-callback': () => { captcha.current = ''; }, 'error-callback': () => { captcha.current = ''; } });
    return () => { if (widget.current !== null) api.remove(widget.current); widget.current = null; };
  }, [ready, site]);

  async function submit(event: FormEvent<HTMLFormElement>) {
    event.preventDefault();
    const form = event.currentTarget;
    const data = Object.fromEntries(new FormData(form));
    if ((changing || registering) && data.password !== data.confirm) {
      setNotice({ error: true, text: 'Hai mật khẩu không khớp.' });
      return;
    }
    delete data.confirm;
    setBusy(true);
    setNotice({ error: false, text: '' });
    try {
      await mutate(action, action === 'registration-setting' ? { enabled: data.enabled === 'on' } : { ...data, ...(site && { captcha: captcha.current }) });
      if (auth) window.location.assign('/problems');
      else {
        if (changing) form.reset();
        setNotice({ error: false, text: 'Đã lưu thay đổi.' });
      }
    } catch (error) {
      setNotice({ error: true, text: messageOf(error) });
      if (widget.current !== null) service()?.reset(widget.current);
      captcha.current = '';
    } finally { setBusy(false); }
  }

  return <form className="stack" onSubmit={submit}>
    {auth && <label>Tên đăng nhập<input name="username" required minLength={3} maxLength={32} autoComplete="username" pattern="[A-Za-z0-9_\-]+" /></label>}
    {changing && <label>Mật khẩu hiện tại<input name="current" required type="password" maxLength={128} autoComplete="current-password" /></label>}
    {(auth || changing) && <label>{changing ? 'Mật khẩu mới' : 'Mật khẩu'}<input name="password" required type="password" minLength={registering || changing ? 8 : undefined} maxLength={128} autoComplete={action === 'login' ? 'current-password' : 'new-password'} /></label>}
    {(registering || changing) && <label>Xác nhận mật khẩu<input name="confirm" required type="password" minLength={8} maxLength={128} autoComplete="new-password" /></label>}
    {(registering || action === 'profile') && <label>Mã sinh viên (không bắt buộc)<input name="studentCode" defaultValue={studentCode} maxLength={64} pattern="[A-Za-z0-9]+" /></label>}
    {registering && adminSetup && <details><summary>Thiết lập tài khoản quản trị</summary><label>Mã khởi tạo quản trị<input name="adminToken" type="password" maxLength={256} autoComplete="off" /></label></details>}
    {action === 'registration-setting' && <label className="line"><input name="enabled" type="checkbox" defaultChecked={enabled} /> Cho phép tạo tài khoản</label>}
    {site && <><Script src="https://challenges.cloudflare.com/turnstile/v0/api.js?render=explicit" onReady={() => setReady(true)} onError={() => setNotice({ error: true, text: 'Không tải được Turnstile.' })} /><div ref={node} /></>}
    <button className="primary" disabled={busy}>{busy ? 'Đang xử lý…' : registering ? 'Tạo tài khoản' : auth ? 'Đăng nhập' : 'Lưu thay đổi'}</button>
    {notice.text && <p className={notice.error ? 'error' : 'success'} role={notice.error ? 'alert' : 'status'}>{notice.text}</p>}
  </form>;
}

export function Logout() {
  const [error, setError] = useState('');
  const [busy, setBusy] = useState(false);
  return <><button type="button" className="quiet" disabled={busy} onClick={async () => {
    setBusy(true);
    try { await mutate('logout'); window.location.assign('/'); }
    catch (error) { setError(messageOf(error)); setBusy(false); }
  }}>Đăng xuất</button>{error && <span role="alert">{error}</span>}</>;
}
