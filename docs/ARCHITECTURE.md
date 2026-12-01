# Kiến trúc hệ thống

```text
Trình duyệt → Cloudflare Tunnel → web-gateway → Web/API Next.js → PostgreSQL
                                     × /api/internal              ↑ HTTP nội bộ
Java/NetBeans → router/NAT → Exam Server Java 21 ──────────────────┘
```

## Vòng đời một lượt

1. Người dùng đăng ký với MSV. Khi mở đề đã công bố, web lưu qCode tám ký tự theo tài khoản và đề. Tài khoản cũ chưa có MSV được hướng dẫn cập nhật hồ sơ.
2. Client kết nối máy chủ luyện thi ở địa chỉ/cổng hiển thị trên đề. Exam Server đọc đúng framing rồi tra MSV và qCode bằng `POST /api/internal/resolve`. Sai định danh, cổng hoặc framing trước xác thực thì không có lịch sử.
3. Exam Server nhận catalog phiên bản `published` khi khởi động, chạy `ProblemSpec` và `flow.json` cho một bộ dữ liệu mới mỗi lượt, không tải mã người dùng. Thay đổi catalog hoặc phiên bản yêu cầu khởi động lại Exam Server.
4. Hàng đợi nền gửi `POST /api/internal/attempts` với UUID cố định qua các lần thử lại. Web ghi lịch sử và cập nhật số lượt, AC và lần cuối trong cùng transaction. Trang lịch sử chỉ hiển thị lượt của chủ tài khoản.

## Ranh giới tin cậy

- Web không xuất cổng trực tiếp. `web-gateway` là cổng loopback duy nhất cho trình duyệt/Tunnel, chặn `/api/internal` và bỏ token từ yêu cầu chuyển tiếp. Exam Server gọi `http://web:3000/api/internal/…` trên mạng Docker `exam`, với header `X-Exam-Server-Token`. Route kiểm thêm host, token, cookie và dấu hiệu proxy. Không định tuyến Tunnel trực tiếp vào container `web`.
- Exam Server không nhận `DATABASE_URL`, không có Docker socket, không chạy bằng root và có filesystem chỉ đọc ngoài `/tmp`. Không còn worker, container chấm mã hoặc phiên chạy code trên web.
- Các cổng đề thi đi thẳng qua router, không qua Tunnel và không mã hóa theo giao thức gốc. Không dùng lại MSV/qCode thật của kỳ thi hoặc gửi thông tin nhạy cảm. Router không mở cổng web, Docker hay PostgreSQL.

## Vận hành

- Bản nâng cấp bỏ bảng bản nháp, mã nguồn và kết quả chấm cũ. Sao lưu PostgreSQL và dừng worker cũ trước migration `003_exam_server.sql`; giữ tài khoản, đề, qCode và thống kê đã có.
- Hàng đợi Exam Server có sức chứa hữu hạn, lưu trong RAM; thử lại lỗi mạng/429/5xx với backoff. Khi đầy, từ chối lượt mới; khi dừng hoặc mất điện, các lượt chưa ghi có thể mất. Dùng log máy chủ để theo dõi lỗi gửi.
- Kiểm thử vòng lặp dùng Java client thật và HTTP nội bộ giả lập; kiểm thử migration, reverse proxy và NAT trên môi trường triển khai là bước riêng. Xem `README.md` để biết danh sách cổng.
