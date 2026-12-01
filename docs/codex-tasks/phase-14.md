# Giai đoạn 14 — Chế độ Kiểm tra 60 phút / 5 câu (bấm giờ như thi)

Đọc `AGENTS.md`, `docs/ARCHITECTURE.md`, `docs/JUDGE_DESIGN.md`, `docs/UI_DESIGN.md`, `docs/DATABASE_DESIGN.md`, `db/migrations/*`,
`web/**`, `judge/src/judge/Exam*.java` (Exam Server tra qCode qua API nội bộ của web). Package web đã cài sẵn, sandbox không có mạng:
không thêm package. Hệ thống đang ở **chế độ phòng thi** (người dùng chạy code Java trên máy mình, kết nối Exam Server).

## Quyết định của chủ dự án (đã chốt)
- Mỗi bài kiểm tra: **5 câu, 60 phút**, luôn **tổng hợp**: **2 TCP** (khác dạng con nhau, vd Byte + Object), **1 UDP**, **1 RMI**, **1 WS**,
  bốc ngẫu nhiên trong các đề `published`. Tránh lặp đề của bài kiểm tra gần nhất của chính người đó nếu còn đề khác.
- Trong giờ: giao diện **giống phòng thi**: đề + Mã câu hỏi + Exam Server + Cổng (có nút sao chép) + **Lịch sử giao tiếp** đầy đủ
  (verdict, Input/Expected/Submitted) — **ẩn bình luận/thảo luận** của đề cho tới khi bài kiểm tra kết thúc.
- Điểm: mỗi câu có ít nhất một lần **AC trong thời gian làm bài** = **2 điểm** (tối đa 10). Lưu lịch sử các lần kiểm tra; có **bảng xếp hạng**.

## Thiết kế bắt buộc
1. **qCode riêng cho từng câu của từng bài kiểm tra** (8 ký tự như qCode hiện có, duy nhất), **chỉ hợp lệ trong lúc bài kiểm tra đang diễn ra**.
   Hết giờ hoặc đã nộp bài → Exam Server coi là qCode không hợp lệ (đóng kết nối, **không ghi lịch sử**), giống phòng thi đóng.
   Lần chạy hợp lệ được ghi vào lịch sử gắn với câu của bài kiểm tra (không trộn với lịch sử luyện tập).
   Cập nhật API nội bộ tra qCode để nhận cả qCode luyện tập lẫn qCode kiểm tra (MSV vẫn phải khớp chủ tài khoản).
   Giữ tương thích Exam Server; nếu phải sửa Java thì sửa tối thiểu và cập nhật `ExamServerTest`.
2. **Thời gian do server quyết định**: `ends_at = started_at + 60 phút` lưu DB; đồng hồ trên trình duyệt chỉ hiển thị (đồng bộ theo giờ server,
   không tin giờ máy client). Bài kiểm tra tự kết thúc khi quá `ends_at` (tính lúc đọc/ghi, không cần cron). Mỗi người chỉ có **1** bài đang làm.
3. Migration mới: `exams` (id, user_id, started_at, ends_at, finished_at, status, score), `exam_problems` (exam_id, position 1–5,
   problem_version_id, q_code UNIQUE, first_ac_at), và liên kết lịch sử với câu kiểm tra (vd cột `exam_problem_id` trong `attempts`).
   Index hợp lý. Ràng buộc quyền: chỉ chủ bài kiểm tra (và admin) xem được chi tiết.

## Giao diện (tiếng Việt, theo theme/mascot hiện có, mục **"Kiểm tra"** trên thanh điều hướng)
- `/exam`: giới thiệu luật (60 phút, 5 câu, cơ cấu đề, cách tính điểm, qCode riêng chỉ dùng trong giờ), nút **Bắt đầu** (hộp thoại xác nhận
  tự làm); nếu đang có bài dở → nút **Tiếp tục**. Bên dưới: **lịch sử kiểm tra** của tôi (ngày, điểm, thời gian làm, số câu AC) và
  **bảng xếp hạng** (điểm cao nhất của mỗi người; hoà thì ai đạt điểm đó với thời gian làm ngắn hơn đứng trước; kèm số lần kiểm tra).
- `/exam/[id]` khi đang làm: thanh trên **dính** (sticky) có đồng hồ đếm ngược `mm:ss` (đổi màu khi còn ≤10 phút và ≤1 phút), điểm hiện tại,
  nút **Nộp bài** (xác nhận). Danh sách 5 câu dạng tab/thanh bên (Câu 1–5, dạng bài, ✓ khi đã AC). Nội dung câu đang chọn giống trang đề
  phòng thi (đề `statementMarkdown`, chip sao chép Mã câu hỏi **của bài kiểm tra** / Exam Server / Cổng, lịch sử giao tiếp tự làm mới 5s).
  Rời trang rồi quay lại vẫn tiếp tục đúng giờ.
- Khi kết thúc (hết giờ hoặc nộp): trang **kết quả**: điểm /10, thời gian làm, từng câu (AC hay không, thời điểm AC đầu tiên tính từ lúc bắt đầu,
  số lần chạy), liên kết sang trang luyện tập của từng đề, mở lại bình luận. Mascot LEAD (gà vương miện) ở trang kiểm tra/xếp hạng.
- Danh sách bài & trang đề luyện tập giữ nguyên.

## Kiểm thử (chạy thật)
- Unit test: bốc đề đúng cơ cấu (2 TCP khác dạng con, 1 UDP, 1 RMI, 1 WS; không trùng đề), tính điểm, tự kết thúc khi quá giờ,
  qCode kiểm tra bị từ chối sau giờ / sau nộp bài, chỉ 1 bài đang làm, quyền xem (người khác không xem được), bảng xếp hạng sắp đúng.
- `npm --prefix web run typecheck`, `npm --prefix web test`, `npm --prefix web run build` (người kiểm tra build lại nếu sandbox chặn).
- Nếu sửa Java: `java judge/tools/ExamServerTest.java` phải pass.
- Cập nhật `docs/UI_DESIGN.md`, `docs/DATABASE_DESIGN.md`, `docs/IMPLEMENTATION_CHECKLIST.md`, `README.md`.

Báo cáo theo mẫu trong `AGENTS.md`.
