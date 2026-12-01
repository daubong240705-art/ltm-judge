# Giai đoạn 2 — Thiết kế hệ thống

Đọc `AGENTS.md`, `docs/PLAN.md`, và kết quả giai đoạn 1 (`problems/_inventory.json`,
`docs/PROBLEM_INVENTORY.md`, `docs/PROBLEM_ANALYSIS.md`). Giai đoạn này chỉ viết tài liệu thiết kế
(và JSON Schema), **chưa** viết code ứng dụng.

## Ràng buộc kỹ thuật đã chốt (không đổi)

- Web + API: Next.js (App Router) + TypeScript; Prisma + PostgreSQL; Monaco Editor.
- Auth tự làm: username + mật khẩu (argon2id), session cookie httpOnly lưu bảng `sessions`; role `admin|user`;
  đăng ký tự do (tắt được bằng cấu hình admin), giới hạn tốc độ đăng ký/đăng nhập/nộp bài.
- Hàng đợi: bảng `jobs`, worker lấy job bằng `SELECT … FOR UPDATE SKIP LOCKED`. Không Redis.
- Worker Node/TS gọi Docker để chạy **mỗi lần chấm 1 container** `--network none`; harness (mock server)
  và code người dùng chạy CHUNG container; IP thi (`EXAM_IPS`) được gắn vào `lo` trong entrypoint rồi hạ quyền.
- **Judge harness viết bằng Java 21, KHÔNG dùng thư viện ngoài** (sandbox build không có mạng):
  build bằng `javac`/`jar` qua script; JSON đọc bằng parser nhỏ tự viết; test bằng runner tự viết
  (không JUnit). Harness chạy được cả **ngoài Docker** (bind 127.0.0.1) để test nhanh trên Windows.
- Mỗi đề = metadata JSON + **lớp Java riêng cho đề** (generator theo seed + lời giải chuẩn tính expected)
  + flow template (DSL) dùng các adapter chung. Test public lưu sẵn (sinh từ seed công khai);
  test ẩn sinh lúc chấm từ `HIDDEN_TEST_SEED` → không có dữ liệu test ẩn trong repo.

## Tài liệu cần viết (trong `docs/`)

1. `ARCHITECTURE.md` — sơ đồ thành phần, luồng nộp bài end-to-end (web → jobs → worker → container → harness → kết quả),
   ranh giới tin cậy (web không có docker socket), cấu hình mạng sandbox, cách chạy dev trên Windows vs prod trên máy chủ nhà.
2. `DATABASE_DESIGN.md` — schema Prisma dự kiến (bảng, cột, index, quan hệ): users, sessions, settings,
   problems, problem_versions?, testcases (chỉ public), submissions (nhiều file nguồn), jobs, submission_results
   (theo test), user_problem_state (đã AC, số lần nộp, điểm cao nhất, yêu thích, cần làm lại), exams, exam_problems,
   exam_attempts, rate_limits/audit. Chỉ rõ dữ liệu nào bị ẩn với ai.
3. `JUDGE_DESIGN.md` — **quan trọng nhất**:
   - Giao diện dòng lệnh của harness (input: thư mục bài nộp, id đề, chế độ run/submit, seed; output: `result.json`).
   - Định dạng `result.json` (verdict tổng, từng test: verdict, thời gian, stdout/stderr rút gọn, event log).
   - **DSL flow** (JSON Schema đầy đủ, lưu ở `judge/schema/flow.schema.json`) phủ MỌI đề v1 theo
     `PROBLEM_ANALYSIS.md`: các bước `expectCode`, `send`, `expect`, `expectClose`, kiểu
     `bytes|utf|int|long|double|line|object|udpText|udpObject`, biến binding từ generator, quy tắc so sánh
     (`exact|trim|int|double(eps)|setUnordered|custom`), timeout từng bước.
   - Interface Java cho lớp đề (`ProblemSpec`: `generate(Random) → TestData`, `expected(TestData)`), cách
     đăng ký lớp đề, cách model class (`TCP.Product`…) được harness dùng ở JVM riêng.
   - Bảng phân loại verdict: điều kiện nào → AC/WA/CE/RE/TLE/MLE/Connection Error/Protocol Error/Format Error/Judge Error,
     và cách phân biệt lỗi người dùng với lỗi hệ thống.
   - Event log (Network Debugger): trường dữ liệu, cách che dữ liệu test ẩn.
   - Cách biên dịch nhiều file nguồn có package (`TCP/Product.java` + `Main.java`), tìm class có `main`.
   - Kiểm tra mã `studentCode;qCode` (MSV từ hồ sơ, qCode theo người dùng + đề).
4. `TESTCASE_STRATEGY.md` — số test mỗi đề, nhóm test (cơ bản/biên/trùng/âm/khoảng trắng/ngẫu nhiên seed cố định),
   public vs hidden, lời giải sai cố ý (danh sách mẫu theo variant, lấy từ
   `E:\GIT\INT1433_LAP_TRINH_MANG_HK20241\HUONG_DAN_THI\04_MAU_KET_NOI_VA_LOI_SAI.md`), quy trình Draft → Verified → Published,
   định dạng báo cáo verify từng đề.
5. `UI_DESIGN.md` — các trang (đăng ký/đăng nhập, danh sách bài, làm bài, kết quả + Network Debugger, lịch sử,
   hồ sơ, bảng xếp hạng, thi thử, admin), bố cục, và **theme**: chép token từ
   `E:\GIT\AI-SOFTWARE-FACTORY-6-AI-AGENT\apps\factory-ui\src\styles\palette.css` (liệt kê giá trị dark/light),
   mascot từ `...\src\assets\mascot\original\` với bảng gán linh thú ↔ khu vực và tư thế ↔ verdict như trong `docs/PLAN.md`.
6. `IMPLEMENTATION_CHECKLIST.md` — checklist theo giai đoạn 3→8 (checkbox), mỗi mục có tiêu chí xong đo được.

## Tiêu chí xong
- Đủ 6 tài liệu + `judge/schema/flow.schema.json` hợp lệ (kiểm bằng `python -c "import json;json.load(open(...))"`).
- Trong `JUDGE_DESIGN.md` có **ví dụ flow cụ thể** cho ít nhất 1 đề thật của mỗi variant v1
  (tcp-byte, tcp-data, tcp-char, tcp-object, udp-text, udp-object), lấy id từ `_inventory.json`.
- Các đề có cấu trúc đặc biệt trong `PROBLEM_ANALYSIS.md` đều được DSL biểu diễn được (ghi rõ đề nào dùng tính năng nào).

Báo cáo theo mẫu trong `AGENTS.md`.
