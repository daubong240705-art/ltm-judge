# Giai đoạn 6 — Website (tài khoản, làm bài, nộp bài, kết quả, Network Debugger)

Đọc `AGENTS.md`, `docs/PLAN.md`, `docs/ARCHITECTURE.md`, `docs/DATABASE_DESIGN.md`, `docs/UI_DESIGN.md`,
`docs/JUDGE_DESIGN.md`, `worker/README.md`. Worker + sandbox (giai đoạn 4) và ngân hàng đề (giai đoạn 5) đã có.

## Phạm vi
Next.js 15 (App Router) + TypeScript trong `web/`, PostgreSQL qua thư viện `pg` (KHÔNG dùng Prisma), Monaco Editor.

**Phụ thuộc đã được cài sẵn** trong `web/node_modules` (xem `web/package.json`): next, react, react-dom, pg, @node-rs/argon2,
monaco-editor, @monaco-editor/react, zod, typescript, vitest, @types/*. Sandbox của bạn KHÔNG có mạng: **không thêm package mới**;
nếu thật sự cần, ghi vào báo cáo. Monaco phải chạy **offline/self-host** (cấu hình loader trỏ `monaco-editor` trong node_modules,
không tải từ CDN). Không dùng `next/font/google` (tải mạng) — tự host font.

**Cơ sở dữ liệu:** chuyển `worker/schema.sql` thành migration đầu tiên trong `db/migrations/001_init.sql` (dùng chung cho web + worker),
thêm các migration tiếp theo cho bảng của web (sessions, settings, drafts, rate_limits, …) theo `docs/DATABASE_DESIGN.md`;
viết `db/migrate.mjs` (chạy tuần tự, ghi bảng `schema_migrations`, idempotent) và dùng nó trong Compose thay cho
mount `schema.sql` vào initdb. Cập nhật `docs/DATABASE_DESIGN.md` cho đúng (bỏ Prisma).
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
7. `web/Dockerfile` (multi-stage, `output: 'standalone'`, chạy user thường), cập nhật `docker-compose.yml` (web không mount docker.sock;
   service/lệnh chạy `db/migrate.mjs` trước web+worker; port web cấu hình bằng `WEB_PORT`, mặc định publish `127.0.0.1:${WEB_PORT:-3000}`).
8. Nạp đề: script `scripts/load-problems.mjs` đọc các thư mục `problems/*/metadata.json` (+ `_bank.json` nếu có) và upsert vào DB
   (không đưa dữ liệu test ẩn vào DB). Web chỉ hiện đề `published` cho user thường.

## Kiểm thử
- Unit test cho auth (hash, session, rate limit) và quyền xem submission.
- Chạy thật `npm --prefix web run typecheck`, `npm --prefix web test` và `npm --prefix web run build` (offline được vì package đã cài) — phải pass.
- Cập nhật `docs/IMPLEMENTATION_CHECKLIST.md`, `web/README.md`, `README.md` gốc (cách chạy dev bằng Compose).

Báo cáo theo mẫu trong `AGENTS.md`.
