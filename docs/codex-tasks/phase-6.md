# Giai đoạn 6 — Website (tài khoản, làm bài, nộp bài, kết quả, Network Debugger)

Đọc `AGENTS.md`, `docs/PLAN.md`, `docs/ARCHITECTURE.md`, `docs/DATABASE_DESIGN.md`, `docs/UI_DESIGN.md`,
`docs/JUDGE_DESIGN.md`, `worker/README.md`. Worker + sandbox (giai đoạn 4) và ngân hàng đề (giai đoạn 5) đã có.

## Phạm vi
Next.js (App Router) + TypeScript trong `web/`, Prisma + PostgreSQL (dùng chung schema với worker), Monaco Editor.
Giao diện **tiếng Việt**, ưu tiên máy tính.

1. **Tài khoản:** đăng ký (username, mật khẩu ≥8 ký tự, MSV tuỳ chọn), đăng nhập, đăng xuất, đổi mật khẩu, hồ sơ.
   argon2id, session cookie httpOnly + SameSite=Lax + Secure khi HTTPS, CSRF cho form/API thay đổi dữ liệu.
   Rate limit đăng ký/đăng nhập/nộp bài (lưu DB). Tài khoản đầu tiên (hoặc qua biến `ADMIN_USERNAME`) là admin.
   `REGISTRATION_OPEN` + setting trong DB để admin tắt đăng ký. Turnstile bật khi có `TURNSTILE_*`.
2. **Danh sách bài:** mã, tên, giao thức/variant, độ khó, trạng thái của tôi (AC/đã thử/chưa), số lần nộp, điểm cao nhất;
   tìm kiếm + lọc. Chỉ hiện đề `published` (admin thấy cả `verified/draft`).
3. **Trang làm bài:** trái = đề chuẩn hoá (+ nút xem đề gốc), thông tin kết nối (IP thi thật, cổng, `MSV;qCode` của tôi),
   ví dụ, quy trình Client–Server, giả định; phải = Monaco nhiều file (thêm/xoá/đổi tên file, gợi ý tạo `TCP/Product.java`
   cho đề object), tự lưu nháp (DB, theo user + đề), khôi phục starter code, **Chạy thử** (chỉ test public) và **Nộp bài**
   (toàn bộ test). Mascot BE (gấu laptop) ở khu code, BA (mèo kính) ở khu đề.
4. **Kết quả:** trạng thái realtime (polling hoặc SSE) Pending → Running → verdict; bảng từng test; CE hiện lỗi javac;
   **Network Debugger**: timeline event log (chiều, kiểu, giá trị text/hex, thời điểm), đánh dấu bước sai;
   test ẩn bị che giá trị. Mascot TEST đổi tư thế theo verdict (bảng trong PLAN).
5. **Lịch sử nộp** của tôi; người A **không** xem được code/kết quả chi tiết của người B (admin xem được).
6. **Theme:** chép token từ `E:\GIT\AI-SOFTWARE-FACTORY-6-AI-AGENT\apps\factory-ui\src\styles\palette.css`
   (dark mặc định + light kem, `[data-theme]`, nút chuyển, nhớ lựa chọn), font Inter + mono tự host từ `public/fonts`
   (kèm license OFL), mascot SVG từ `src/assets/mascot/original/` (kèm LICENSE MIT gốc) vào `web/public/mascot/`,
   component `<Mascot code state />` theo `OriginalMascot.tsx` + `mascot.css` (tắt animation khi `prefers-reduced-motion`).
7. `web/Dockerfile` (multi-stage, chạy user thường), cập nhật `docker-compose.yml` (web không mount docker.sock;
   migrate Prisma khi khởi động; port web cấu hình bằng `WEB_PORT`).

## Kiểm thử
- Unit test cho auth (hash, session, rate limit) và quyền xem submission.
- Nếu cài được package: `npm run build` + test pass. Nếu sandbox không có mạng: viết đủ code + lockfile? (không bịa
  lockfile) — ghi "CHƯA CHẠY npm install/build", người kiểm tra sẽ chạy.
- Cập nhật `docs/IMPLEMENTATION_CHECKLIST.md`, `web/README.md`, `README.md` gốc (cách chạy dev bằng Compose).

Báo cáo theo mẫu trong `AGENTS.md`.
