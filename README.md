# ltm-judge

**Trạng thái: đang xây dựng.**

`ltm-judge` là website luyện thi môn Lập trình mạng (INT1433) của PTIT. Người học sẽ có thể đọc đề, viết Java trên web và nộp bài để chấm. Bộ chấm sẽ dựng máy chủ giả lập TCP/UDP để chương trình kết nối và kiểm tra dữ liệu trao đổi.

Xem [kế hoạch phát triển](docs/PLAN.md) để biết phạm vi và tiêu chí kiểm tra từng giai đoạn.

| Giai đoạn | Nội dung | Trạng thái |
| --- | --- | --- |
| 0 | Khởi tạo | Đang làm |
| 1 | Phân tích đề | Chưa làm |
| 2 | Thiết kế | Chưa làm |
| 3 | Bộ chấm (Java) | Chưa làm |
| 4 | Sandbox và worker | Chưa làm |
| 5 | Ngân hàng đề TCP và UDP | Chưa làm |
| 6 | Website | Đã triển khai mã; chờ kiểm thử tích hợp |
| 7 | ~~Ôn tập, thi thử và quản trị~~ | Đã bỏ |
| 8 | Triển khai máy chủ nhà | Chưa làm |
| 9 | RMI và dịch vụ web | Chưa làm |

## Chạy môi trường phát triển bằng Compose

1. Sao chép `.env.example` thành `.env`; đặt mật khẩu PostgreSQL và cập nhật `DATABASE_URL` tương ứng, tạo `SESSION_SECRET` và `HIDDEN_TEST_SEED` ngẫu nhiên, khác nhau. Không commit `.env`.
2. Dùng Docker Linux hỗ trợ `volume-subpath`. Chạy `docker compose --profile sandbox-build build sandbox`, rồi `docker compose up --build`.
3. Mở `http://localhost:3000` (hoặc đồng bộ `APP_ORIGIN` và `WEB_PORT` khi đổi cổng). Compose chạy migration và nạp đề trước khi khởi động web/worker; PostgreSQL không publish cổng và chỉ worker có Docker socket.
4. Đăng ký tài khoản đầu tiên khi môi trường còn riêng tư; tài khoản này là admin nếu không đặt `ADMIN_USERNAME`. Sáu đề hiện đều là bản nháp nên chỉ admin thấy và thử được. Không tự công bố đề chưa kiểm chứng.

Dùng `docker compose --env-file .env.example config --quiet` để kiểm tra cú pháp mà không chạy dịch vụ. Xem [hướng dẫn web](web/README.md) để biết cách chỉnh đăng ký, Turnstile và chạy kiểm thử.
