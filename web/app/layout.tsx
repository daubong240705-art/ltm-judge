import type { Metadata } from 'next';
import Link from 'next/link';
import { viewer } from '@/lib/account';
import { examGuide, unreadCount } from '@/lib/community';
import { Logout } from '@/components/AccountForm';
import { CopyButton } from '@/components/CopyCode';
import { Theme } from '@/components/Theme';
import './palette.css';
import './globals.css';

export const metadata: Metadata = { title: { default: 'LTM Judge', template: '%s · LTM Judge' }, description: 'Luyện thi lập trình mạng INT1433.' };
const project = 'https://github.com/daubong240705-art/ltm-judge';
const mascot = '/mascot/TEST/TEST_00_Idle.svg';

export default async function Layout({ children }: Readonly<{ children: React.ReactNode }>) {
  const user = await viewer();
  const [unread, guide] = await Promise.all([user ? unreadCount(user.id) : 0, examGuide()]);
  const host = process.env.EXAM_PUBLIC_HOST?.trim();
  return <html lang="vi" data-theme="dark" suppressHydrationWarning><head>
    <script dangerouslySetInnerHTML={{ __html: "try{if(localStorage.getItem('ltm-theme')==='light')document.documentElement.dataset.theme='light'}catch{}" }} />
  </head><body>
    <header className="topbar"><Link href="/" className="brand"><span className="brand-mascot" aria-hidden="true">
      <img src={mascot} alt="" width="32" height="32" /><img className="brand-success" src="/mascot/TEST/TEST_04_Success.svg" alt="" width="32" height="32" />
    </span>LTM Judge</Link>
      <nav aria-label="Điều hướng chính"><Link href="/problems">Bài tập</Link><Link href="/exam">Kiểm tra</Link><Link href="/forum">Diễn đàn</Link></nav>
      <div className="account"><Theme />{user ? <><Link className="community-bell" href="/notifications" aria-label={`Thông báo: ${unread} chưa đọc`}>
        <svg aria-hidden="true" viewBox="0 0 24 24" width="20" height="20" fill="none" stroke="currentColor" strokeWidth="1.6" strokeLinecap="round" strokeLinejoin="round"><path d="M18 8a6 6 0 0 0-12 0c0 6-3 6-3 8h18c0-2-3-2-3-8M10 20a2 2 0 0 0 4 0" /></svg>
        {unread > 0 && <span className="tag" aria-hidden="true">{unread > 99 ? '99+' : unread}</span>}</Link>
        <Link href="/profile">{user.username}</Link><Logout /></> : <Link href="/login">Đăng nhập</Link>}</div>
    </header>
    <main>{children}</main>
    <footer className="footer"><div className="footer-row">
      <span className="footer-brand"><img src={mascot} width="24" height="24" alt="" /><strong>LTM Judge — luyện thi Lập trình mạng (INT1433)</strong></span>
      <nav className="footer-nav" aria-label="Liên kết nhanh"><Link href="/problems">Bài tập</Link><Link href="/forum">Diễn đàn</Link><Link href={guide}>Hướng dẫn chuẩn bị thi</Link></nav>
      <span>Exam Server: {host ? <><code>{host}</code> <CopyButton value={host} label="Exam Server" /></> : 'Chưa cấu hình'}</span>
      <a className="footer-github" href={project} target="_blank" rel="noopener noreferrer"><svg aria-hidden="true" width="16" height="16" viewBox="0 0 24 24" fill="none" stroke="currentColor" strokeWidth="1.6" strokeLinecap="round" strokeLinejoin="round"><path d="M9 22v-3c-3 1-5-1-5-2m11 5v-3c0-1-.4-2-1-2 4-.5 6-2 6-6 0-2-.5-3-1.5-4 .3-1 .3-2-.2-3.5-1.5 0-3 1-3.5 1.5a14 14 0 0 0-5.6 0c-.5-.5-2-1.5-3.5-1.5-.5 1.5-.5 2.5-.2 3.5C4.5 8 4 9 4 11c0 4 2 5.5 6 6-.6 0-1 1-1 2" /></svg>GitHub</a>
      <span>Phiên bản <code>{process.env.NEXT_PUBLIC_APP_VERSION || 'dev'}</code></span>
    </div><small>Dự án học tập, không phải hệ thống chính thức của PTIT. Nguồn đề tham khảo: xem <a href={`${project}/tree/HEAD/sources/external`} target="_blank" rel="noopener noreferrer"><code>sources/external</code></a> trên GitHub.</small></footer>
  </body></html>;
}
