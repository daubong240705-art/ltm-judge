# Giai đoạn 11 — Bình luận dưới bài + Diễn đàn

Đọc `AGENTS.md`, `docs/PLAN.md`, `docs/UI_DESIGN.md`, `docs/DATABASE_DESIGN.md`, `db/migrations/*`, `web/**`
(đã có: tài khoản, danh sách đề, trang đề "chế độ phòng thi" + lịch sử giao tiếp, renderer Markdown an toàn tự viết).
Package đã cài sẵn; sandbox không có mạng — không thêm package mới.

## 1. Bình luận dưới từng bài (trang đề, dưới "Lịch sử giao tiếp")
- Người dùng đã đăng nhập: viết bình luận, **trả lời** bình luận (luồng 2 cấp: bình luận gốc → các trả lời; trả lời một
  trả lời thì vẫn nằm dưới bình luận gốc và tự chèn `@tên`), sửa/xoá bình luận của mình (xoá mềm: "Bình luận đã bị xoá"
  nếu còn trả lời), hiển thị "(đã sửa)".
- Ô **"Có lời giải"** khi viết: bình luận gắn cờ này hiển thị **thu gọn** ("Bình luận có chứa lời giải — bấm để xem").
- Sắp xếp mới nhất/cũ nhất; phân trang hoặc "xem thêm".
- Admin: xoá bất kỳ bình luận.

## 2. Diễn đàn (`/forum`, mục trên thanh điều hướng)
- Chuyên mục cố định: **Thông báo** (chỉ admin đăng), **Chuẩn bị thi**, **Hỏi đáp**, **Chia sẻ**.
- Danh sách chủ đề: tiêu đề, chuyên mục, tác giả, số trả lời, hoạt động gần nhất; chủ đề **ghim** lên đầu; lọc theo chuyên mục; tìm kiếm tiêu đề.
- Trang chủ đề: nội dung + trả lời (cùng mô hình 2 cấp như bình luận), sửa/xoá của mình; admin **ghim/bỏ ghim, khoá/mở khoá**, xoá.
- **Bài ghim mở đầu** (seed bằng migration hoặc script idempotent, tác giả = admin đầu tiên hoặc tài khoản hệ thống "ltm-bot"):
  chuyển 5 tài liệu `E:\GIT\INT1433_LAP_TRINH_MANG_HK20241\HUONG_DAN_THI\0{1..5}_*.md` thành 5 chủ đề ghim trong chuyên mục
  **Chuẩn bị thi** (giữ nội dung, bỏ link tương đối hỏng, bảng Markdown đổi thành danh sách nếu renderer không hỗ trợ bảng —
  hoặc bổ sung hỗ trợ bảng đơn giản vào renderer, an toàn). Chép nội dung vào `docs/forum-seed/*.md` trong repo để seed.
  Lưu ý nội dung phải khớp chế độ phòng thi hiện tại (người dùng chạy code trên máy mình, kết nối tới Exam Server ghi trên trang đề).

## 3. Thông báo
- Chuông trên thanh điều hướng: số thông báo chưa đọc khi có người **trả lời** bình luận/chủ đề của mình hoặc `@tên` mình.
- Trang danh sách thông báo, đánh dấu đã đọc. Không gửi email.

## 4. Dữ liệu & an toàn
- Migration mới: `comments` (problem_id, user_id, parent_id, body, has_spoiler, created_at, edited_at, deleted_at),
  `forum_threads` (category, title, body, user_id, pinned, locked, created_at, last_activity_at, deleted_at),
  `forum_posts` (thread_id, parent_id, user_id, body, …), `notifications` (user_id, kind, ref, read_at, created_at). Index hợp lý.
- Dùng lại renderer Markdown an toàn: **không HTML thô**, link chỉ `http/https`, `rel="nofollow noopener noreferrer"`,
  `target=_blank`; **không ảnh**; khối code có nút sao chép.
- Giới hạn: bình luận ≤ 5.000 ký tự, chủ đề ≤ 20.000, tiêu đề 5–150; rate limit (vd 5 bài/phút, 100 bài/ngày/người) dùng cơ chế quota sẵn có;
  CSRF như các mutate khác; kiểm tra quyền phía server cho mọi sửa/xoá/ghim/khoá; chủ đề khoá không nhận trả lời.
- Người bị admin khoá tài khoản không đăng được.

## 5. Giao diện
Theo theme hiện có (palette dark/light, font). Mascot: PM (cáo headset) ở diễn đàn/thông báo, BA (mèo kính) ở bình luận.
Tiếng Việt, gọn, dễ đọc trên laptop.

## Kiểm thử (chạy thật)
- Unit test: quyền sửa/xoá/ghim/khoá; spoiler; renderer chặn HTML/`javascript:`/ảnh; rate limit; thông báo khi trả lời.
- `npm --prefix web run typecheck`, `npm --prefix web test`, `npm --prefix web run build` phải pass.
- Cập nhật `docs/UI_DESIGN.md`, `docs/DATABASE_DESIGN.md`, `docs/IMPLEMENTATION_CHECKLIST.md`, `README.md`.

Báo cáo theo mẫu trong `AGENTS.md`.
