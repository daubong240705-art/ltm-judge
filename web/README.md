# Website

Giao diện và API Next.js 15, dùng `pg` trên PostgreSQL chung với worker. Xem [README gốc](../README.md) để dựng môi trường bằng Compose. Compose dùng image production standalone, chạy bằng user `node`; web không nhận Docker socket hay seed test ẩn.

## Cấu hình tài khoản

- `SESSION_SECRET`: ít nhất 32 ký tự, lưu riêng; đổi khóa làm mới token CSRF và qCode chưa được lưu. Cookie phiên có thời hạn 7 ngày; đổi mật khẩu thu hồi toàn bộ phiên cũ.
- `APP_ORIGIN`: origin đúng như người dùng truy cập, không có đường dẫn hoặc dấu `/` cuối. Dùng `http://localhost:3000` cục bộ và `https://…` sau proxy HTTPS để bật cookie `Secure`. Không mở trực tiếp cổng web nếu proxy là lối vào duy nhất.
- `REGISTRATION_OPEN=false` luôn đóng đăng ký. Nếu biến môi trường cho phép, admin bật/tắt trong Hồ sơ; cài đặt lưu trong DB.
- Nếu `ADMIN_USERNAME` trống, tài khoản đầu tiên là admin. Khởi tạo khi dịch vụ còn riêng tư. Nếu đặt `ADMIN_USERNAME`, chỉ tài khoản có tên đó và nhập đúng `ADMIN_BOOTSTRAP_TOKEN` (ít nhất 32 ký tự) mới có quyền admin; không nâng quyền tài khoản đã tồn tại. Không chia sẻ mã khởi tạo này.
- Đặt đủ `TURNSTILE_SITE_KEY` và `TURNSTILE_SECRET_KEY` để bật xác minh đăng ký/đăng nhập; trình duyệt và máy chủ cần kết nối dịch vụ Cloudflare. Chỉ đặt `TRUST_CLOUDFLARE=true` khi toàn bộ yêu cầu đến từ proxy Cloudflare tin cậy, không có đường truy cập trực tiếp giả mạo header. Mặc định giới hạn theo nhóm truy cập trực tiếp và theo tên đăng nhập; qua Cloudflare phân nhóm theo IP.

## Phát triển và dữ liệu

- Chạy `npm --prefix web run dev` với `DATABASE_URL` trỏ đến PostgreSQL mà máy host truy cập được (Compose mặc định không mở cổng DB), và đặt `SESSION_SECRET`, `APP_ORIGIN` trong môi trường chạy. Cần Node 22. Khi DB đã sẵn sàng, chạy `node db/migrate.mjs` rồi `node scripts/load-problems.mjs` từ gốc repo. Với Compose đang chạy: `docker compose run --rm migrate` cập nhật migration và catalog.
- `node scripts/load-problems.mjs --check` đọc metadata và kiểm tra nguồn mà không truy cập DB. `_bank.json` tùy chọn hỗ trợ `{ "problems": { "slug": { "status": "published", "difficulty": "easy" } } }`; dùng trạng thái từ metadata nếu không có override. Chỉ người vận hành được đặt `published` sau khi kiểm chứng bản tương ứng trong sandbox; loader không tự chứng thực trạng thái.
- Monaco lấy bản AMD từ `node_modules/monaco-editor` vào `web/public/monaco` trong `predev`/`prebuild`, có worker và giấy phép cùng origin. Font Inter / JetBrains Mono và mascot đi kèm giấy phép. Không cần CDN để dùng editor/font.
- MSV không bắt buộc khi đăng ký; người dùng thêm MSV trong Hồ sơ trước khi chạy thử/nộp. Bản nháp gắn với user và phiên bản đề. Lịch sử đếm lần nộp đã chấm hợp lệ; chạy thử không tính điểm.
- Kiểm tra: `npm --prefix web run typecheck`, `npm --prefix web test`, `npm --prefix web run build`.
