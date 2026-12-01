import Link from 'next/link';
import { Mascot } from '@/components/Mascot';

export default function Home() {
  return <>
    <section className="hero"><div className="eyebrow">PHÒNG LUYỆN THI / INT1433</div>
      <h1>Lập trình mạng.<br /><span>Học qua từng gói tin.</span></h1>
      <p>Đọc đề, viết Java và nhận phản hồi từ máy chủ mô phỏng TCP/UDP. Theo dõi từng bước gửi nhận với Network Debugger.</p>
      <div className="line"><Link className="button primary" href="/problems">Mở danh sách bài →</Link><Link href="/register">Tạo tài khoản</Link></div>
      <div className="hero-art"><Mascot code="PM" /></div>
    </section>
    <section className="guide" aria-label="Hướng dẫn"><article><span>01 / ĐỀ BÀI</span><h2>Đọc giao thức</h2><p>Xem cổng, định dạng và thứ tự trao đổi.</p></article>
      <article><span>02 / JAVA</span><h2>Viết và chạy thử</h2><p>Viết nhiều file, tự lưu bản nháp và chạy ca công khai.</p></article>
      <article><span>03 / KẾT QUẢ</span><h2>Đọc dòng thời gian</h2><p>Đối chiếu dữ liệu gửi nhận ở bước sai rồi thử lại.</p></article></section>
  </>;
}
