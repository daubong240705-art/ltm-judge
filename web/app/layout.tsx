import type { Metadata } from 'next';
import Link from 'next/link';
import { viewer } from '@/lib/account';
import { Logout } from '@/components/AccountForm';
import { Theme } from '@/components/Theme';
import './palette.css';
import './globals.css';

export const metadata: Metadata = { title: { default: 'LTM Judge', template: '%s · LTM Judge' }, description: 'Luyện thi lập trình mạng INT1433.' };

export default async function Layout({ children }: Readonly<{ children: React.ReactNode }>) {
  const user = await viewer();
  return <html lang="vi" data-theme="dark" suppressHydrationWarning><head>
    <script dangerouslySetInnerHTML={{ __html: "try{if(localStorage.getItem('ltm-theme')==='light')document.documentElement.dataset.theme='light'}catch{}" }} />
  </head><body>
    <header className="topbar"><Link href="/" className="brand"><span>◈</span> LTM Judge</Link>
      <nav aria-label="Điều hướng chính"><Link href="/problems">Bài tập</Link>
        {user && <Link href="/submissions">Lịch sử</Link>}
      </nav><div className="account"><Theme />{user ? <><Link href="/profile">{user.username}</Link><Logout /></> : <Link href="/login">Đăng nhập</Link>}</div>
    </header>
    <main>{children}</main>
    <footer className="footer"><span>INT1433 · Lập trình mạng</span><span>Java 21 / TCP &amp; UDP</span></footer>
  </body></html>;
}
