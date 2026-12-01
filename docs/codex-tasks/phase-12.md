# Giai đoạn 12 — Mở rộng ngân hàng đề (RMI/WS còn lại + nguồn ngoài)

Bạn chạy trong git worktree `E:\GIT\ltm-judge-p12` (nhánh `phase-12-wip`); thư mục chính đang chạy production.
Đọc `AGENTS.md` (quy tắc 1, 3, 4, 9, 10), `docs/JUDGE_DESIGN.md`, `docs/PROBLEM_ANALYSIS.md`, `docs/TESTCASE_STRATEGY.md`,
`judge/README.md`, `problems/_inventory.json`, các đề đã có trong `problems/` (khuôn mẫu), và
`docs/codex-tasks/phase-9b.md` + `docs/codex-tasks/phase-10c.md` (quy tắc viết `statementMarkdown`).

Hệ thống ở **chế độ phòng thi** (người dùng chạy code trên máy mình, kết nối Exam Server). Mọi đề mới phải chạy qua Exam Server.

## Phần A — Nhập nguồn ngoài + lọc trùng
Nguồn mới trong `sources/external/` (xem `sources/external/README.md`): `dbpshit-client/master_jnp_questions_bank.json` (86 đề),
`all_jnp_public_questions.json`, `nvbangg-DBPTIT/README.md` (37 đề), `manhvu-CODE/README.md`.
- **Chỉ lấy các dạng đã có**: TCP Byte/Data/Character/Object, UDP (data/string/object), RMI (byte/character/data/object),
  WS (data/character/object — SOAP qua `vn.medianews`). **Bỏ qua**: TCP_NIO, TCP_GZIP, REST_*, GRPC_*, SOAP_* (kiểu mới), MIXED.
- So khớp với 128 đề trong `_inventory.json` (theo nội dung yêu cầu, không chỉ theo tên): đề trùng → thêm nguồn vào mục cũ;
  đề mới → thêm mục mới vào `_inventory.json` (`scope: v1` cho TCP/UDP, `later` cho RMI/WS), ghi `sources` trỏ tới file external.
- Đề có cổng lạ ngoài các cổng đang dùng (TCP 1604–1606, 2206–2209; UDP 2207–2209; RMI 1099/1100; SOAP 8080): **không** mở cổng mới —
  để `draft` kèm lý do (router chỉ mở các cổng trên).
- Xuất bảng tổng kết vào `docs/EXTERNAL_IMPORT.md`: mỗi đề nguồn → trùng với đề nào / đề mới / bị loại (lý do).

## Phần B — RMI + WS (theo `docs/codex-tasks/phase-9b.md`)
Làm toàn bộ đề RMI/WS chưa có bộ chấm (62 đề cũ + đề mới từ phần A), theo lô và tiêu chí của `phase-9b.md`.

## Phần C — TCP/UDP mới từ phần A
Làm các đề TCP/UDP mới theo đúng khuôn giai đoạn 5 (spec, lời giải chuẩn, ≥2 lời giải sai, test public, starter, `statementMarkdown`).

## Quy tắc chung
- Đề verify pass → `status: "published"`. Đề trùng/thiếu dữ kiện/cổng lạ → `draft` + lý do.
- Cập nhật allowlist deserialize cho mọi model mới (chỉ đúng model của đề).
- Sau mỗi lô: `java judge/tools/VerifyProblems.java --only <variant>`; cuối cùng chạy toàn bộ `VerifyProblems`, `SelfTest`,
  `ExamServerTest`, `python scripts/check_statements.py`, `python scripts/check_flows.py` — chạy thật, phải pass.
- Chỉ sửa `problems/`, `judge/src`, `judge/tools`, `docs/`, `scripts/`, `sources/external/` (không sửa nội dung nguồn). Không sửa `web/`, `db/`, `docker-compose.yml`.

Báo cáo theo mẫu trong `AGENTS.md`: số đề mới từ nguồn ngoài, số trùng, số loại; số đề RMI/WS và TCP/UDP mới `published`/`draft`.
