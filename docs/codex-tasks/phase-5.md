# Giai đoạn 5 — Ngân hàng đề TCP + UDP (59 đề `scope: v1`)

Đọc `AGENTS.md`, `docs/JUDGE_DESIGN.md`, `docs/TESTCASE_STRATEGY.md`, `docs/PROBLEM_ANALYSIS.md`,
`problems/_inventory.json`, `judge/README.md` và 6 đề mẫu đã làm ở giai đoạn 3 (dùng làm khuôn).

## Mục tiêu
Mỗi đề `scope: v1` trong `_inventory.json` thành một đề chấm được, **cùng cấu trúc** với 6 đề mẫu:
metadata (đề gốc + đề chuẩn hoá tiếng Việt, cổng, variant, độ khó, kiến thức, gợi ý từng bước),
flow DSL, lớp `ProblemSpec` (generator có seed + lời giải chuẩn tính expected), model class nếu có,
**10–20 test** (public lưu sẵn; hidden sinh từ seed — không lưu dữ liệu), **lời giải tham khảo** Java,
**≥2 lời giải sai** có khai báo verdict mong đợi, và starter code.

## Cách làm
- Làm theo lô theo variant (tcp-byte → tcp-data → tcp-char → tcp-object → udp-text → udp-object).
  Sau **mỗi lô** chạy verify cho lô đó, sửa đến khi pass rồi mới sang lô sau.
- Dữ liệu sinh phải nằm **trong phạm vi đề** (vd đề nói 50 số nguyên thì sinh đúng 50; không đưa dữ liệu ngoài đề
  để đánh trượt lời giải hợp lệ). Có test biên/trùng/âm/khoảng trắng khi đề cho phép.
- Đề có `issues`/GIẢ ĐỊNH: chọn cách hiểu hợp lý nhất, ghi rõ trong metadata (`assumptions`) và hiển thị được trên web.
  Nếu có 2 cách hiểu đều hợp lý và không phân định được → checker chấp nhận cả hai (ghi rõ) hoặc để `draft` kèm lý do.
- Đề trùng nhau (cùng yêu cầu) dùng chung một đề, ghi đủ nguồn.

## Công cụ
- `java judge/tools/VerifyProblems.java [--only <id|variant>] [--repeat 2]`:
  với mỗi đề: build, chạy lời giải chuẩn (phải AC 100%), chạy từng lời giải sai (phải ra đúng verdict),
  chạy lặp với cùng seed (kết quả giống nhau). Xuất `docs/verify/<id>.md` (số test, kết quả lời giải chuẩn,
  lỗi bắt được, giả định, điểm chưa kiểm chứng) và tổng hợp `docs/VERIFY_REPORT.md`.
- Cập nhật `status` trong metadata: `verified` chỉ khi verify pass; `published` = verified + đề không còn issue mở.
  Đề không làm được để `draft` + lý do.
- `scripts/import` (hoặc tương đương theo thiết kế) để nạp thư mục `problems/` vào DB ở giai đoạn 6 — nếu DB chưa có thì
  chỉ cần xuất `problems/_bank.json` (danh sách đề + metadata, KHÔNG có test ẩn) cho web dùng.

## Tiêu chí xong
- `java judge/tools/VerifyProblems.java` chạy thật, `docs/VERIFY_REPORT.md` liệt kê đủ 59 đề v1 với trạng thái.
- Báo cáo nêu rõ: bao nhiêu `published`, `verified`, `draft` và lý do từng đề draft.
- Cập nhật `docs/IMPLEMENTATION_CHECKLIST.md`.

Báo cáo theo mẫu trong `AGENTS.md`.

## Lưu ý chạy song song
Bạn đang chạy trong git worktree riêng E:\GIT\ltm-judge-p5 (nhánh phase-5-wip) song song với agent khác làm giai đoạn 4 ở E:\GIT\ltm-judge. KHÔNG sửa judge/sandbox/, worker/, web/, docker-compose.yml, docs/IMPLEMENTATION_CHECKLIST.md. Chỉ sửa problems/, judge/src (nếu phải sửa lỗi harness thì ghi rõ trong báo cáo), judge/tools/, docs/verify/, docs/VERIFY_REPORT.md, scripts/. Cổng 2206–2209 trên 127.0.0.1 chỉ mình bạn dùng.
