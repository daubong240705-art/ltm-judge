# Giai đoạn 2b — Hoàn tất phần thiết kế còn thiếu

Giai đoạn 2 dừng sớm. Đọc `AGENTS.md` (chú ý quy tắc 9–10), `docs/codex-tasks/phase-2.md` mục 5, `docs/PLAN.md`
(mục "Giao diện"), `docs/ARCHITECTURE.md`, `docs/DATABASE_DESIGN.md`, `docs/JUDGE_DESIGN.md`.

Việc cần làm (chỉ tài liệu, không viết code ứng dụng):
1. Viết `docs/UI_DESIGN.md` đúng yêu cầu mục 5 của `phase-2.md`: danh sách trang, bố cục từng trang (ASCII wireframe ngắn),
   luồng người dùng, trạng thái rỗng/lỗi, Network Debugger, quyền xem, và **theme**: liệt kê giá trị token dark/light từ
   `E:\GIT\AI-SOFTWARE-FACTORY-6-AI-AGENT\apps\factory-ui\src\styles\palette.css`, font, bảng mascot ↔ khu vực
   và tư thế ↔ verdict (theo `docs/PLAN.md`), đường dẫn file mascot nguồn (`src/assets/mascot/original/<CODE>/…svg`).
2. Kiểm `judge/schema/flow.schema.json` là JSON hợp lệ và mọi `problems/*/flow.json` hiện có khớp các trường schema
   (viết `scripts/check_flows.py` nhỏ, không cần thư viện ngoài, chạy nó).
3. Rà `docs/IMPLEMENTATION_CHECKLIST.md`: đảm bảo có mục cho giai đoạn 4–8 với tiêu chí đo được; thêm mục giai đoạn 9 (RMI + WS).

Báo cáo theo mẫu trong `AGENTS.md`.
