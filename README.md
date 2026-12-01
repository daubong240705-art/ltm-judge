# ltm-judge

**Trạng thái: đang xây dựng.**

`ltm-judge` là website luyện thi môn Lập trình mạng (INT1433) của PTIT. Đọc đề trên web, chạy chương trình Java trên máy của bạn (NetBeans hoặc IDE khác), rồi kết nối tới máy chủ luyện thi bằng thông tin trên đề. Web hiển thị kết quả và dữ liệu trao đổi; không nhận mã nguồn.

Xem [kế hoạch phát triển](docs/PLAN.md) để biết phạm vi và tiêu chí kiểm tra từng giai đoạn.

| Giai đoạn | Nội dung | Trạng thái |
| --- | --- | --- |
| 0 | Khởi tạo | Đang làm |
| 1 | Phân tích đề | Chưa làm |
| 2 | Thiết kế | Chưa làm |
| 3 | Bộ chấm (Java) | Chưa làm |
| 4 | Sandbox và worker | Đã thay bằng Exam Server |
| 5 | Ngân hàng đề TCP và UDP | Chưa làm |
| 6 | Website | Đã triển khai mã; chờ kiểm thử tích hợp |
| 7 | ~~Ôn tập, thi thử và quản trị~~ | Đã bỏ |
| 8 | Triển khai máy chủ nhà | Chưa làm |
| 9 | RMI và dịch vụ web | Chưa làm |
| 10a | Chế độ phòng thi với Exam Server | Đã kiểm thử loopback; chờ xác nhận triển khai |
| 10b | Giao diện phòng thi và lịch sử theo đề | Đã triển khai |
| 14 | Kiểm tra tổng hợp 60 phút, 5 câu | Đã triển khai mã; chờ kiểm thử tích hợp PostgreSQL |

## Chạy môi trường phát triển bằng Compose

1. Sao chép `.env.example` thành `.env`; cập nhật mật khẩu PostgreSQL và `DATABASE_URL`, tạo `SESSION_SECRET` và `EXAM_SERVER_TOKEN` ngẫu nhiên và khác nhau. Không commit `.env`.
2. Nếu nâng cấp, **dừng worker cũ và sao lưu DB trước**: migration `003_exam_server.sql` xóa vĩnh viễn bản nháp, mã nguồn và lịch sử chấm mã cũ. Chạy `node scripts/compose-up.mjs` (thêm `-d` để chạy nền); Compose migrate và nạp đề trước khi web khởi động. Script truyền mã commit ngắn vào bản build nếu có Git; cũng có thể đặt `NEXT_PUBLIC_APP_VERSION` khi chạy Compose trực tiếp.
3. Mở `http://localhost:3000` (đồng bộ `APP_ORIGIN` và `WEB_PORT` nếu đổi cổng). Đăng ký tài khoản đầu tiên với MSV trong môi trường riêng tư; tài khoản này là admin nếu không đặt `ADMIN_USERNAME`.
4. Chọn bài trong danh sách, rồi sao chép mã câu hỏi và địa chỉ Exam Server từ trang đề. Dùng MSV trong Hồ sơ. Với UDP, định danh bắt đầu bằng dấu `;`. Với RMI/SOAP, truyền MSV và mã câu hỏi thành hai tham số riêng. Xem kết quả trong **Lịch sử giao tiếp** của đề; lịch sử tự làm mới mỗi 5 giây khi tab hiển thị.

`node scripts/load-problems.mjs --check` cho biết đề nào có `statementMarkdown`. Sau khi bổ sung nội dung, nạp lại catalog để web đọc Markdown; đề chưa có Markdown vẫn hiển thị nội dung hiện có.

Chọn **Kiểm tra** (`/exam`) để làm 2 câu TCP khác dạng, 1 UDP, 1 RMI và 1 WS trong 60 phút. Mỗi câu có mã riêng và lịch sử riêng; một câu AC được 2 điểm. Rời trang không dừng đồng hồ. Kết quả, bình luận và liên kết luyện tập mở sau khi nộp hoặc hết giờ. Bảng xếp hạng dùng điểm cao nhất, ưu tiên thời gian ngắn hơn nếu bằng điểm.

Khi nâng cấp, áp dụng `005_timed_exams.sql` qua `node db/migrate.mjs` (Compose tự chạy). Để chạy các ca PostgreSQL trong `npm --prefix web test`, đặt `EXAM_TEST_DATABASE_URL` trỏ tới **DB kiểm thử** với quyền tạo schema; bộ test tạo rồi xoá một schema riêng.

Trang đề công bố có bình luận và ô **Có lời giải** để thu gọn nội dung. `/forum` có Thông báo (chỉ admin tạo chủ đề), Chuẩn bị thi, Hỏi đáp và Chia sẻ. Chuông dẫn đến `/notifications` để đọc lượt trả lời và nhắc tên; không gửi email.

Compose tự nạp 5 hướng dẫn ghim khi DB đã có admin. Nếu là cài đặt mới, sau khi tạo tài khoản quản trị viên đầu tiên, chạy `docker compose run --rm migrate node scripts/seed-forum.mjs`. Có thể chạy lại an toàn; script không ghi đè chủ đề đã sửa. Khi chạy web ngoài Compose, chạy `node db/migrate.mjs` và `node scripts/seed-forum.mjs` với `DATABASE_URL` đã cấu hình.

Dùng `docker compose config --quiet` với `.env` đã cấu hình để kiểm tra cú pháp. Kiểm thử Java cục bộ bằng `java judge/tools/ExamServerTest.java`; xem thêm [hướng dẫn bộ chấm](judge/README.md) và [hướng dẫn web](web/README.md).

## Kết nối từ Internet

- Đặt `EXAM_PUBLIC_HOST` thành IPv4 công khai hoặc tên DNS trỏ trực tiếp tới router, không bật Cloudflare Proxy; không thêm giao thức hay số cổng. RMI stub và WSDL dùng đúng địa chỉ này.
- Chuyển tiếp cùng số cổng ngoài/vào máy chủ: **TCP `1099`, `1100`, `1604–1606`, `2206–2209`, `2221`, `8080`**; **UDP `2207–2209`**. Mở tương ứng trong firewall. Đối chiếu danh sách daemon in khi khởi động; nếu danh mục thêm cổng, cập nhật Compose, firewall và router.
- Web có thể đi qua Cloudflare Tunnel trỏ vào `http://127.0.0.1:3000` của gateway. **Không** publish container `web` hoặc URL `/api/internal/*`, hoặc chuyển tiếp router vào web, Docker hay PostgreSQL. API nội bộ chỉ gọi trên mạng Docker `exam` tại `http://web:3000`, dùng `X-Exam-Server-Token`.
- Kiểm tra từ mạng ngoài trước khi cho người dùng truy cập. Giao thức thi gốc không mã hóa, không dùng MSV/qCode của kỳ thi thật và không gửi dữ liệu nhạy cảm. Nếu dùng CGNAT, chuyển tiếp trên router thôi có thể không đủ.
