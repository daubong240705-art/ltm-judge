# Giai đoạn 0 — Khởi tạo khung dự án

Đọc `AGENTS.md` và `docs/PLAN.md` trước khi làm.

## Mục tiêu
Tạo khung thư mục và file cấu hình tối thiểu cho dự án. **Chưa** viết logic, **chưa** cài package
(không chạy `npm install`, không tải Maven/Gradle dependency).

## Việc cần làm

1. Tạo cấu trúc thư mục, mỗi thư mục có `README.md` ngắn (tiếng Việt) mô tả vai trò:
   ```
   web/            Next.js (giao diện + API) — giai đoạn 6
   worker/         Node/TS lấy job từ DB, chạy sandbox — giai đoạn 4
   judge/          Java: judge harness (mock server TCP/UDP, DSL, checker) — giai đoạn 3
   judge/sandbox/  Dockerfile + entrypoint của container chấm — giai đoạn 4
   problems/       Ngân hàng đề (mỗi đề 1 thư mục) — giai đoạn 5
   scripts/        Công cụ import / verify
   docs/           Tài liệu thiết kế
   sources/raw/    (đã có) text trích từ tài liệu đề — KHÔNG sửa
   ```
2. `README.md` ở gốc: giới thiệu dự án (tiếng Việt), trạng thái "đang xây dựng", liên kết tới `docs/PLAN.md`,
   bảng các giai đoạn (lấy từ PLAN) với cột trạng thái (giai đoạn 0 = đang làm, còn lại = chưa làm).
3. `docker-compose.yml` khung với các service `db` (postgres:16-alpine, volume `pgdata`), `web`, `worker`
   — `web`/`worker` chỉ để `build:` trỏ thư mục + comment TODO, chưa cần Dockerfile chạy được.
   Postgres **không** publish port ra ngoài. Worker là service duy nhất mount `/var/run/docker.sock` (ghi comment cảnh báo).
4. `.env.example`: `POSTGRES_PASSWORD`, `DATABASE_URL`, `SESSION_SECRET`, `HIDDEN_TEST_SEED`,
   `REGISTRATION_OPEN=true`, `TURNSTILE_SITE_KEY=`, `TURNSTILE_SECRET_KEY=`, `EXAM_IPS=203.162.10.109,36.50.135.242`
   — giá trị mẫu rõ ràng là giả (`change-me`), có comment tiếng Việt.
5. `LICENSE` (MIT, năm 2026, tên chủ: `daubong240705-art`).
6. `.editorconfig` (UTF-8, LF, 2 spaces cho TS/JSON/MD, 4 spaces cho Java).

## Tiêu chí xong
- Cây thư mục đúng như trên.
- `docker compose config` chạy không lỗi (nếu máy có Docker CLI; nếu không chạy được thì ghi "CHƯA CHẠY").
- Không có file bí mật thật nào.

Báo cáo theo mẫu trong `AGENTS.md`.
