import Link from 'next/link';
import { redirect } from 'next/navigation';
import { StartExam } from '@/components/ExamControls';
import { Mascot } from '@/components/Mascot';
import { viewer } from '@/lib/account';
import { examDuration } from '@/lib/exam-time';
import { examDashboard } from '@/lib/exams';

const date = new Intl.DateTimeFormat('vi-VN', { dateStyle: 'short', timeStyle: 'short', timeZone: 'Asia/Ho_Chi_Minh' });

export default async function ExamPage() {
  const user = await viewer();
  if (!user) redirect('/login');
  const { history, ranking } = await examDashboard(user.id);
  const active = history.find(exam => exam.status === 'active');
  return <div className="exam-page timed-page">
    <section className="panel timed-intro"><div className="line"><Mascot code="LEAD" /><h1>Kiểm tra</h1></div>
      <p><strong>60 phút · 5 câu · 10 điểm</strong></p>
      <ul><li>2 câu TCP khác dạng, 1 UDP, 1 RMI và 1 WS. Đề được bốc ngẫu nhiên từ ngân hàng đã công bố.</li>
        <li>Chạy Java trên máy bạn, kết nối Exam Server bằng mã riêng của từng câu. Mã chỉ dùng được khi bài còn mở.</li>
        <li>Mỗi câu có ít nhất một lượt AC trong giờ được 2 điểm. Có thể chạy lại; điểm một câu chỉ tính một lần.</li>
        <li>Bình luận chỉ mở trên trang kiểm tra sau khi kết thúc. Đồng hồ không dừng khi rời trang.</li></ul>
      {active ? <Link className="button primary" prefetch={false} href={`/exam/${active.id}`}>Tiếp tục</Link>
        : user.student_code ? <StartExam /> : <p><Link href="/profile">Cập nhật mã sinh viên</Link> để bắt đầu.</p>}
    </section>
    <section><h2>Lịch sử kiểm tra của tôi</h2>{history.length ? <div className="table-wrap"><table>
      <thead><tr><th>Ngày</th><th>Điểm</th><th>Thời gian làm</th><th>Số câu AC</th></tr></thead>
      <tbody>{history.map(exam => <tr key={exam.id}><td><Link prefetch={false} href={`/exam/${exam.id}`}>
        <time dateTime={exam.started_at.toISOString()}>{date.format(exam.started_at)}</time></Link></td><td>{exam.score}/10</td>
        <td>{exam.finished_at ? examDuration(exam.finished_at.getTime() - exam.started_at.getTime()) : 'Đang làm'}</td><td>{exam.score / 2}/5</td></tr>)}</tbody>
    </table></div> : <p className="muted">Bạn chưa có bài kiểm tra nào.</p>}</section>
    <section><div className="line"><Mascot code="LEAD" /><h2>Bảng xếp hạng</h2></div>
      <p className="muted">Xếp theo điểm cao nhất; nếu bằng điểm, bài đạt điểm đó nhanh hơn xếp trước.</p>
      {ranking.length ? <div className="table-wrap"><table><thead><tr><th>Hạng</th><th>Tài khoản</th><th>Điểm cao nhất</th>
        <th>Thời gian làm</th><th>Số lần kiểm tra</th></tr></thead><tbody>{ranking.map((entry, index) => <tr key={entry.username}>
          <td>{index + 1}</td><td>{entry.username}</td><td>{entry.score}/10</td><td>{examDuration(entry.duration_ms)}</td><td>{entry.runs}</td>
        </tr>)}</tbody></table></div> : <p className="muted">Chưa có bài kiểm tra đã kết thúc.</p>}</section>
  </div>;
}
