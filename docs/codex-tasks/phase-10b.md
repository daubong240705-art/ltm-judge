# Giai đoạn 10b — Giao diện "chế độ phòng thi" + đề dễ đọc

Đọc `AGENTS.md`, `docs/codex-tasks/phase-10a.md` (đã xong: Exam Server + bảng `attempts` + API nội bộ), `docs/UI_DESIGN.md`,
`web/app/**`, `web/components/**`, `problems/*/metadata.json`, `sources/raw/*.txt`.

## Yêu cầu của chủ dự án (đã chốt)
Trang làm bài phải giống trang đề của hệ thống thi thật (tham khảo bố cục dưới), **bỏ**: khung viết code, chạy thử,
nộp bài, mục "Quy trình Client–Server", mục "Giả định", trang landing.

```
← Danh sách bài tập
┌ Nội dung ────────────────────────────── [Mã câu hỏi  hPMNXiTB ⧉] [Exam Server  <EXAM_PUBLIC_HOST> ⧉] ┐
│ Một chương trình server cho phép kết nối qua giao thức TCP tại cổng 2208 (…5s). Yêu cầu …            │
│ a. Gửi một chuỗi gồm mã sinh viên và mã câu hỏi với định dạng `studentCode;qCode`.                   │
│ Ví dụ: `B15DCCN999;EC4F899B`                                                                          │
│ b. …   Ví dụ: …                                                                                       │
│ c. …   Ví dụ: `…`                                                                                     │
│ d. Đóng kết nối và kết thúc chương trình.                                                             │
└───────────────────────────────────────────────────────────────────────────────────────────────────────┘
┌ Lịch sử giao tiếp ───────────────────────────────────────────────────────────────────────── [⟳] ┐
│ (✓) Accepted                                                              11:03:40.355 01/12/2026  │
│  | Input: …      | Expected: …      | Submitted: …                                                │
│ (✗) Wrong Answer                                                          11:03:17.227 01/12/2026  │
│  | Input: …      | Expected: …      | Submitted: …                                                │
└─────────────────────────────────────────────────────────────────────────────────────────────────────┘
```

1. **Bỏ landing:** `/` chuyển thẳng tới danh sách bài (đã đăng nhập) hoặc trang đăng nhập.
2. **Danh sách bài:** mã/tên, dạng (TCP Byte/Data/Char/Object, UDP, RMI, WS), cổng, trạng thái của tôi
   (Đã AC / Đã thử / Chưa làm), số lần làm; tìm kiếm + lọc. Bỏ cột/nhãn kỹ thuật khó hiểu.
3. **Trang đề:**
   - Header: chip **Mã câu hỏi** (qCode 8 ký tự của user) và chip **Exam Server** (`EXAM_PUBLIC_HOST`), mỗi chip có
     nút **sao chép** (clipboard, có phản hồi "Đã sao chép"). Thêm chip **Cổng** nếu đề có cổng. Mọi đoạn `code`
     (định dạng, ví dụ) cũng có nút sao chép khi rê chuột.
   - **Nội dung đề**: dùng một bản **đề đọc được** cho mỗi đề, viết lại từ đề gốc (`sources/raw` + `originalStatement`):
     sửa lỗi tách dấu do trích PDF ("giao th ức" → "giao thức"), giữ **nguyên ý, số liệu, cổng, định dạng, ví dụ** của đề gốc,
     trình bày a/b/c/d, ví dụ trong khung `code`, model class (package, tên, `serialVersionUID`, thuộc tính) trong khung code.
     Không chèn IP cụ thể của trường (thay bằng "Exam Server" ở header). Lưu vào metadata trường mới
     `statementMarkdown` (Markdown đơn giản) cho **tất cả đề published**; loader nạp trường này; web render Markdown an toàn
     (không cho HTML thô). Nếu đề gốc có chỗ mơ hồ đã được giả định, thêm **một dòng ghi chú nhỏ** cuối đề (không phải mục riêng).
   - **Lịch sử giao tiếp**: danh sách attempt mới nhất trước (verdict badge màu, thời gian tới mili-giây, Input/Expected/Submitted
     font mono, xuống dòng hợp lý), nút làm mới + tự làm mới mỗi 5s khi tab đang mở; trạng thái rỗng thân thiện
     ("Chưa có lần kết nối nào — chạy chương trình của bạn với mã câu hỏi ở trên").
     Chỉ chủ tài khoản (và admin) xem được lịch sử của mình.
4. Giữ theme (palette dark/light, font) và mascot nhỏ (TEST ở lịch sử đổi tư thế theo verdict mới nhất, BA ở đề);
   bố cục 1 cột rộng như ảnh mẫu, dễ đọc trên laptop.
5. Hồ sơ: MSV bắt buộc, có thể sửa. Trang đăng ký thêm trường MSV bắt buộc.
6. Xoá component/route/CSS không còn dùng (Monaco, editor, submissions page cũ…) và gỡ package không dùng khỏi
   `web/package.json` (không cài thêm package mới — sandbox không có mạng; Markdown dùng renderer nhỏ tự viết, an toàn).

## Kiểm thử
- `npm --prefix web run typecheck`, `npm --prefix web test` (thêm test: render Markdown không lọt HTML; quyền xem lịch sử;
  loader nạp `statementMarkdown`), `npm --prefix web run build` — chạy thật, phải pass.
- `node scripts/load-problems.mjs --check` báo mọi đề published đều có `statementMarkdown`.

Cập nhật `docs/UI_DESIGN.md`, `README.md`. Báo cáo theo mẫu trong `AGENTS.md`.
