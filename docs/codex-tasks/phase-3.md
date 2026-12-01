# Giai đoạn 3 — Judge harness (Java) cho 6 dạng TCP/UDP

Đọc `AGENTS.md`, `docs/PLAN.md`, `docs/JUDGE_DESIGN.md`, `docs/TESTCASE_STRATEGY.md`,
`judge/schema/flow.schema.json`, `problems/_inventory.json`. Làm **đúng theo thiết kế giai đoạn 2**;
nếu phải lệch thiết kế thì sửa luôn tài liệu thiết kế và ghi lý do trong báo cáo.

## Ràng buộc
- Java 21, **không thư viện ngoài**, không Maven/Gradle (sandbox không có mạng).
- Build/test chạy được trên Windows lẫn Linux bằng **Java single-file launcher**:
  - `java judge/tools/Build.java` → biên dịch harness vào `judge/build/` và đóng `judge/build/judge.jar`.
  - `java judge/tools/SelfTest.java` → build + chạy toàn bộ self-test, in bảng kết quả, exit code ≠ 0 nếu có test hỏng.
- Harness chạy được **ngoài Docker**: mock server bind vào địa chỉ cấu hình (mặc định `127.0.0.1`;
  trong sandbox sẽ là các IP thi đã gắn vào `lo`). Code người dùng trong self-test dùng host `127.0.0.1`
  (truyền qua biến môi trường/tham số của self-test, **không** sửa code người dùng thật khi chấm).
- Cổng: dùng đúng cổng đề (2206–2209). Self-test chạy tuần tự để không đụng cổng.

## Việc cần làm
1. Mã nguồn harness `judge/src/...`:
   - Parser JSON tối giản, đọc flow DSL theo `flow.schema.json`.
   - 6 adapter: `tcp-byte`, `tcp-data`, `tcp-char`, `tcp-object`, `udp-text`, `udp-object`
     (udp-object: 8 byte requestId + Java serialization; tcp-object/udp-object dùng model class của harness).
   - Biên dịch bài nộp (nhiều file, có package), tìm class có `main`, chạy ở **JVM riêng** với timeout,
     giới hạn heap (`-Xmx`), thu stdout/stderr (cắt ngắn).
   - Kiểm tra `studentCode;qCode`, so sánh theo quy tắc, ghi **event log** (thời điểm, chiều, kiểu, giá trị, hex).
   - Phân loại verdict đúng bảng trong `JUDGE_DESIGN.md` (CE, RE, TLE, WA, Protocol/Format/Connection Error, Judge Error, AC).
   - Xuất `result.json` đúng định dạng thiết kế; chế độ che dữ liệu test ẩn.
   - Sinh test: public seed cố định + hidden từ seed truyền vào (`HIDDEN_TEST_SEED`), tái lập được.
2. **Đề mẫu để chứng minh pipeline** — chọn 1 đề thật cho mỗi variant (6 đề) từ `_inventory.json`, tạo đầy đủ
   theo cấu trúc thư mục đề trong thiết kế: metadata, flow, lớp `ProblemSpec` (generator + lời giải chuẩn tính expected),
   model class nếu có, ≥10 test (public + hidden), **lời giải tham khảo** Java và **≥3 lời giải sai** mỗi đề
   lấy từ danh sách lỗi phổ biến (vd `write` thay `writeInt`; quên `flush`; quên `newLine`; tạo ObjectInputStream trước;
   UDP thiếu `;` đầu; quên requestId; sai thuật toán; vòng parse từ 1; vòng lặp vô hạn → TLE; lỗi biên dịch → CE).
   Có thể tham khảo `E:\GIT\INT1433_LAP_TRINH_MANG_HK20241\EXAM_CLIENT\ExamClient.java` và lời giải trong repo nguồn
   (kiểm lại, không tin tuyệt đối).
3. `SelfTest`: với mỗi đề mẫu chạy lời giải chuẩn (phải **AC toàn bộ test**) và từng lời giải sai
   (phải ra **đúng verdict mong đợi** được khai báo cạnh file lời giải sai). Chạy 2 lần với cùng seed → kết quả giống nhau.
4. Cập nhật `docs/IMPLEMENTATION_CHECKLIST.md` (tick mục giai đoạn 3 đã xong thật) và `judge/README.md`
   (cách build, chạy harness thủ công, chạy self-test).

## Tiêu chí xong
- `java judge/tools/SelfTest.java` chạy **thật** trong phiên làm việc này và pass 100%; dán bảng kết quả vào báo cáo.
- Không có dữ liệu test ẩn cụ thể nào trong repo.

Báo cáo theo mẫu trong `AGENTS.md`.
