# Giai đoạn 12b — Làm tiếp đề còn draft, MỘT dạng mỗi lượt: `{{VARIANT}}`

Đọc `AGENTS.md` (quy tắc 1, 3, 4, 9, 10), `docs/codex-tasks/phase-12.md`, `docs/codex-tasks/phase-9b.md`, `docs/codex-tasks/phase-10c.md`,
`docs/VERIFY_REPORT.md`, `docs/EXTERNAL_IMPORT.md`, `problems/_inventory.json`, và các đề đã `published` cùng dạng làm khuôn.

**Phạm vi lượt này: chỉ các đề trong `_inventory.json` thuộc dạng `{{VARIANT}}` chưa có thư mục đề published.**
Làm từng đề đến khi `java judge/tools/VerifyProblems.java --only <id>` pass (lời giải chuẩn 10/10, ≥2 lời giải sai đúng verdict),
có `statementMarkdown` (không ghi chú kỹ thuật nội bộ máy chủ), rồi đặt `status: "published"`. Đề thiếu dữ kiện thật sự → để draft,
ghi lý do vào `docs/VERIFY_REPORT.md`.

Cập nhật mới so với giai đoạn 12: **cổng TCP 2221 ĐÃ được mở trên router** (hệ thống thi hiện hành phục vụ RMI/SOAP ở 2221).
Các đề ghi cổng 2221 phải được làm (Exam Server phục vụ thêm SOAP/RMI ở 2221 theo đúng đề; WSDL `http://<host>:2221/...` đúng như nguồn),
thêm 2221 vào danh sách cổng mà Exam Server lắng nghe (tính từ metadata) — KHÔNG sửa `docker-compose.yml` (người kiểm tra sẽ làm).

Cuối lượt: chạy `VerifyProblems --only {{VARIANT}}`, `SelfTest`, `python scripts/check_statements.py`, `python scripts/check_flows.py` (chạy thật).
Chỉ sửa `problems/`, `judge/src`, `judge/tools`, `docs/`, `scripts/`. Không commit. Báo cáo ngắn: đề đã published / còn draft (lý do).
