import type { Metadata } from 'next';
import Link from 'next/link';
import { viewer } from '@/lib/account';
import { unreadCount } from '@/lib/community';
import { Logout } from '@/components/AccountForm';
import { Theme } from '@/components/Theme';
import './palette.css';
import './globals.css';

export const metadata: Metadata = { title: { default: 'LTM Judge', template: '%s · LTM Judge' }, description: 'Luyện thi lập trình mạng INT1433.' };

export default async function Layout({ children }: Readonly<{ children: React.ReactNode }>) {
  const user = await viewer();
  const unread = user ? await unreadCount(user.id) : 0;
  return <html lang="vi" data-theme="dark" suppressHydrationWarning><head>
    <script dangerouslySetInnerHTML={{ __html: "try{if(localStorage.getItem('ltm-theme')==='light')document.documentElement.dataset.theme='light'}catch{}" }} />
  </head><body>
    <header className="topbar"><Link href="/" className="brand"><span>◈</span> LTM Judge</Link>
      <nav aria-label="Điều hướng chính"><Link href="/problems">Bài tập</Link><Link href="/forum">Diễn đàn</Link></nav>
      <div className="account"><Theme />{user ? <><Link className="community-bell" href="/notifications" aria-label={`Thông báo: ${unread} chưa đọc`}>
        <svg aria-hidden="true" viewBox="0 0 24 24" width="20" height="20" fill="none" stroke="currentColor" strokeWidth="1.6" strokeLinecap="round" strokeLinejoin="round"><path d="M18 8a6 6 0 0 0-12 0c0 6-3 6-3 8h18c0-2-3-2-3-8M10 20a2 2 0 0 0 4 0" /></svg>
        {unread > 0 && <span className="tag" aria-hidden="true">{unread > 99 ? '99+' : unread}</span>}</Link>
        <Link href="/profile">{user.username}</Link><Logout /></> : <Link href="/login">Đăng nhập</Link>}</div>
    </header>
    <main>{children}</main>
    <footer className="footer"><span>INT1433 · Lập trình mạng</span><span>Java 21 · TCP / UDP / RMI / WS</span></footer>
  </body></html>;
}
