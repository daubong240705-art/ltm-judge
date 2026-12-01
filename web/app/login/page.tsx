import Link from 'next/link';
import { AccountForm } from '@/components/AccountForm';
import { turnstileSite } from '@/lib/account';

export default function Login() {
  return <section className="panel narrow"><p className="eyebrow">TÀI KHOẢN</p><h1>Đăng nhập</h1><AccountForm action="login" site={turnstileSite()} />
    <p>Chưa có tài khoản? <Link href="/register">Đăng ký</Link></p></section>;
}
