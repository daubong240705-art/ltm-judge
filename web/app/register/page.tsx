import Link from 'next/link';
import { AccountForm } from '@/components/AccountForm';
import { registrationOpen, turnstileSite } from '@/lib/account';

export const dynamic = 'force-dynamic';

export default async function Register() {
  const open = await registrationOpen();
  return <section className="panel narrow"><p className="eyebrow">TÀI KHOẢN</p><h1>Đăng ký</h1>
    {open ? <AccountForm action="register" site={turnstileSite()} adminSetup={Boolean(process.env.ADMIN_USERNAME)} /> : <p>Đăng ký tài khoản đang đóng.</p>}
    <p><Link href="/login">Đến trang đăng nhập</Link></p></section>;
}
