# Giai đoạn 9b — Hoàn thiện 62 đề RMI + WS còn lại

Bạn chạy trong git worktree riêng `E:\GIT\ltm-judge-p9b` (nhánh `phase-9b-wip`), song song với việc deploy ở thư mục chính.
Đọc `AGENTS.md` (quy tắc 1, 3, 4, 9, 10), `docs/JUDGE_DESIGN.md`, `docs/PROBLEM_ANALYSIS.md` (mục RMI & WS),
`docs/TESTCASE_STRATEGY.md`, `judge/README.md`, `problems/_inventory.json` (đề `scope: later`), và **7 đề mẫu đã xong**
làm khuôn: `problems/rmi-*` (4 đề) và `problems/ws-*` (3 đề).

Hệ thống đang ở **chế độ phòng thi**: người dùng chạy code trên máy mình, kết nối tới Exam Server
(`judge/src/judge/Exam*.java`, `RmiServer`, `SoapServer`, `RpcProblems`…). Đề mới phải chạy được qua Exam Server.

## Mục tiêu
Mỗi đề RMI/WS còn lại trong `_inventory.json` thành đề chấm được, **cùng cấu trúc với 7 đề mẫu**: metadata (có `statementMarkdown`
dễ đọc theo quy tắc của `docs/codex-tasks/phase-10c.md`), flow (`call`), `ProblemSpec` (generator + lời giải chuẩn), model class
nếu có (đúng package `RMI` / `vn.medianews`, đúng `serialVersionUID`, tên + kiểu thuộc tính), lời giải tham khảo, ≥2 lời giải sai,
test public, starter.
- Hợp đồng service/hàm/kiểu phải **khớp đề gốc** và client `vn.medianews` sinh từ WSDL thật
  (`E:\GIT\INT1433_LAP_TRINH_MANG_HK20241\vn\medianews\*.java`). Model WS mới (StudentY, OrderY, EmployeeY, CustomerY, Project…) phải
  khớp các class trong thư mục đó; WSDL do mock sinh ra phải tương thích (client cũ biên dịch + gọi được không sửa).
- Cập nhật **allowlist deserialize** cho mọi model mới (không nới lỏng cho class ngoài model của đề).
- Đề trùng nhau gộp; đề thiếu dữ kiện để `draft` + lý do.
- Đề verify pass → đặt `status: "published"` (chủ dự án đã quyết định công bố mọi đề đã kiểm chứng; điểm mơ hồ ghi bằng
  một dòng `> Ghi chú: …` cuối `statementMarkdown` nếu thật sự cần).

## Cách làm
Theo lô: rmi-data → rmi-character → rmi-byte → rmi-object → ws-data → ws-character → ws-object. Sau **mỗi lô** chạy
`java judge/tools/VerifyProblems.java --only <variant>` và `java judge/tools/ExamServerTest.java` (hoặc lọc theo lô nếu có tuỳ chọn),
sửa đến khi pass mới sang lô sau. Chỉ sửa `problems/`, `judge/src`, `judge/tools`, `docs/verify/`, `docs/VERIFY_REPORT.md`,
`scripts/check_statements.py` (nếu cần). Không sửa `web/`, `db/`, `docker-compose.yml`.

## Tiêu chí xong
- `VerifyProblems` toàn bộ + `ExamServerTest` + `SelfTest` chạy thật và pass; `python scripts/check_statements.py` pass.
- Báo cáo: số đề RMI/WS `published` / `verified` / `draft` (lý do từng đề draft), model mới đã thêm vào allowlist.
Báo cáo theo mẫu trong `AGENTS.md`.
