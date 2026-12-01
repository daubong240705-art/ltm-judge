import { redirect } from 'next/navigation';
import { AccountForm } from '@/components/AccountForm';
import { registrationOpen, viewer } from '@/lib/account';

export default async function Profile() {
  const user = await viewer();
  if (!user) redirect('/login');
  return <><p className="eyebrow">TÀI KHOẢN / HỒ SƠ</p><h1>{user.username}</h1>
    <div className="profile-grid"><section className="panel"><h2>Thông tin cá nhân</h2>
      {!user.student_code && <p>Thêm mã sinh viên để kết nối tới máy chủ luyện thi.</p>}
      <AccountForm action="profile" studentCode={user.student_code ?? ''} /></section>
      <section className="panel"><h2>Đổi mật khẩu</h2><AccountForm action="password" /></section>
      {user.role === 'admin' && <section className="panel"><h2>Đăng ký tài khoản</h2>
        {process.env.REGISTRATION_OPEN?.toLowerCase() === 'false' ? <p>Đăng ký bị tắt theo cấu hình máy chủ.</p> : <AccountForm action="registration-setting" enabled={await registrationOpen()} />}
      </section>}</div></>;
}
