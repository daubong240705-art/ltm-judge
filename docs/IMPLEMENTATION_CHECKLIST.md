# Danh sách kiểm tra triển khai

## Giai đoạn 3 — Bộ chấm Java

- [x] Build JDK 21 không dùng thư viện ngoài; đóng gói JAR bằng launcher.
- [x] DSL và sáu adapter trên TCP/UDP thật; kiểm định danh, định dạng, dữ liệu và vòng đời.
- [x] Compile nhiều file, phát hiện main từ bytecode, khởi chạy JVM riêng, giới hạn heap/thời gian và log.
- [x] Sáu đề mẫu từ inventory, mỗi đề có 4 ca public, 6 ca hidden, một lời giải chuẩn và ba lời giải sai.
- [x] Sinh test ẩn lúc chạy; kết quả ẩn không chứa payload, event hoặc log client.
- [x] `java judge/tools/SelfTest.java` trên Windows/JDK 21: 24/24 lời giải có verdict đúng, 60/60 ca của lời giải chuẩn mỗi lượt, hai lượt cùng seed.
- [ ] Kiểm chứng tương thích máy thi (đặc biệt biên TCP byte), chạy trên Linux và xác thực sandbox/cgroups trước khi phát hành.

## Giai đoạn 4 — Sandbox và worker (lịch sử, gỡ ở 10a)

- [x] Có image sandbox, launcher tách UID, worker PostgreSQL/Docker CLI, schema tối thiểu, Compose và script smoke; chưa xác nhận trên Docker Linux.
- [ ] Trong Docker Linux, lời giải chuẩn TCP và UDP kết nối đúng IP thi trên `lo` và nhận AC với `--network none`; container không mở cổng ra host.
- [ ] Kiểm tra giới hạn CPU/thời gian, bộ nhớ, số tiến trình và dung lượng ghi: vòng lặp vô hạn nhận TLE, không còn tiến trình client sau timeout; kết nối Internet và ghi ngoài vùng được cấp đều thất bại.
- [ ] Xác nhận UID client khác UID harness; client không đọc seed hoặc ghi kết quả của harness; thiếu cô lập thì không thực thi bài nộp.
- [ ] Hai worker cùng xử lý hàng đợi thử nghiệm: một claim hợp lệ mỗi job; khi một worker mất lease, kết quả đến muộn bị từ chối và chỉ một summary cuối được ghi.

## Giai đoạn 5 — Ngân hàng đề TCP/UDP

- [ ] Mỗi đề ứng viên có nguồn đối chiếu, metadata, DSL khớp schema, generator theo seed, lời giải chuẩn, 10–20 ca và ít nhất hai lời giải sai có verdict mong đợi.
- [ ] `scripts/verify-problems` xuất báo cáo từng đề: lời giải chuẩn AC 100% ca; tất cả lời giải sai bị bắt đúng verdict; ba lượt cùng seed cho cùng verdict và số ca qua.
- [ ] Kiểm tra chặn Published nếu verify thất bại; báo cáo liệt kê các đề Draft/Verified/Published và lý do đề chưa công bố. Không lưu fixture ẩn cụ thể vào repo.

## Giai đoạn 6 — Website làm bài

- [x] Chạy `npm --prefix web run typecheck`, `npm --prefix web test` và `node scripts/load-problems.mjs --check`.
- [ ] Chạy `npm --prefix web run build` đầy đủ. Sandbox Windows chặn spawn worker; biên dịch Next.js ở chế độ `compile` đã chạy, chưa thay thế được build đầy đủ.
- [ ] Khởi động PostgreSQL và chạy hai lượt migrate/nạp đề để kiểm tra idempotency trên DB thật; kiểm tra cổng bind loopback và web không có Docker socket.
- [ ] Trên `docker compose up`, đăng ký hai tài khoản; lưu MSV; lọc đề theo giao thức, độ khó, trạng thái; sửa và tải lại bản nháp Monaco nhiều file còn nguyên nội dung.
- [ ] Qua UI, chạy thử chỉ ca public; nộp bài cho đủ ca theo chế độ chấm và quan sát AC/WA/CE, lịch sử, timeline public và trạng thái không có test khi CE.
- [ ] Tài khoản A không đọc được nguồn, lịch sử hoặc kết quả của B qua URL/API; kiểm tra phản hồi ca ẩn không có payload, event, hex hay stdout/stderr.
- [ ] Chụp cả dark và light, đối chiếu token với `UI_DESIGN.md`; kiểm tra mascot đổi tư thế theo verdict và không chuyển động khi hệ điều hành yêu cầu giảm chuyển động.

## Giai đoạn 7 — Ôn tập, thi thử và quản trị (ĐÃ BỎ — 2026-12-01, không làm)

- [ ] Mở gợi ý/lời giải theo yêu cầu; yêu thích/cần làm lại còn sau tải lại; một bài sai xuất hiện đúng nhóm thống kê lỗi.
- [ ] Hoàn tất một kỳ thi thử từ chọn số câu tới tổng kết; API không trả gợi ý, lời giải hoặc chi tiết public trong phiên thi, từ chối bài đến muộn nhưng chấm được bài nhận trước hạn.
- [ ] Admin import lại một nhóm đề, sửa một đề thành phiên bản mới, chấm lại một bài theo snapshot cũ; lịch sử còn thế hệ trước, thành tích không đếm lặp.
- [ ] Tắt/bật đăng ký và khóa/mở một user; kiểm tra server thực thi các thay đổi. Xuất dữ liệu quản trị đã lọc, không có nguồn người khác hoặc bí mật.
- [ ] Với hai tài khoản, bảng xếp hạng chỉ trả tên đăng nhập, số bài AC và điểm; lượt chạy thử và Judge Error không làm tăng điểm.

## Giai đoạn 8 — Triển khai máy chủ nhà

- [ ] Có `docker-compose.prod.yml`, `.env.example` không chứa bí mật và `README.md` đủ bước thiết lập; `docker compose -f docker-compose.prod.yml config --quiet` trả mã 0 với cấu hình triển khai hợp lệ.
- [ ] Từ máy khác truy cập domain qua Cloudflare Tunnel, đăng nhập và nhận verdict cho một bài; Postgres, Docker socket và worker không mở ra ngoài.
- [ ] `pg_dump` chạy theo lịch hằng ngày; phục hồi một bản sao vào DB thử nghiệm và kiểm tra tài khoản, đề và lịch sử mẫu còn đủ.
- [ ] Chạy lại các kiểm tra cô lập giai đoạn 4 trên máy chủ đích trước khi cho người ngoài dùng.

## Giai đoạn 9 — RMI và Web Service (WS)

- [x] Chạy 4 đề RMI và 3 đề SOAP cục bộ qua registry/HTTP thật, với interface từ nguồn và client SOAP `vn.medianews`; không gọi máy thi thật.
- [x] 7 đề mẫu `verified`: mỗi đề 4 ca công khai + 6 ca ẩn, lời giải chuẩn AC 10/10 và hai lời giải sai bị bắt qua ba lượt cùng seed. Xem báo cáo từng đề trong `docs/verify/`.
- [ ] Chỉ publish đề đã verify; kiểm tra trên sandbox rằng giao tiếp chỉ diễn ra nội bộ và API không trả dữ liệu ca ẩn cho cả hai giao thức.
  Docker smoke chưa chạy trong môi trường thiếu quyền Docker; chưa công bố 7 đề này.

## Giai đoạn 10a — Máy chủ phòng thi chạy liên tục

- [x] Daemon nhận catalog `published`, giữ cổng/framing và ghi kết quả mạng mà không chạy mã người dùng.
- [x] API nội bộ có token và gateway chặn đường công khai; trang đề hiển thị địa chỉ thật, MSV bắt buộc khi đăng ký, lịch sử chỉ chủ tài khoản xem được.
- [x] Migration tạo `attempts`, cập nhật thống kê và loại bỏ bảng chấm mã cũ; Compose chỉ triển khai Exam Server.
- [x] `java judge/tools/ExamServerTest.java` kiểm thử client chuẩn cho 65 đề công bố và lời giải sai trên cả 13 variant.
- [x] Typecheck và test web; Compose qua `config --quiet` với token kiểm tra cục bộ.
- [ ] Build web đầy đủ, chạy migration trên PostgreSQL thật, kiểm tra gateway và truy cập từ ngoài NAT trước khi mở cổng Internet.

## Giai đoạn 11 — Bình luận, diễn đàn và thông báo

- [x] Bình luận dưới lịch sử giao tiếp, luồng hai cấp, đánh dấu lời giải, sửa/xoá mềm và phân trang.
- [x] Diễn đàn 4 chuyên mục, lọc/tìm, ghim/khoá, phân quyền và 5 hướng dẫn seed chạy lặp không ghi đè.
- [x] Chuông, đánh dấu đã đọc, thông báo trả lời/nhắc tên; dùng chung Markdown an toàn, CSRF và quota.
- [x] Unit test cho quyền, chủ đề khoá, tài khoản bị khoá, spoiler, Markdown, quota và thông báo.
- [ ] Smoke test trên PostgreSQL/Compose: áp dụng `004`, chạy seed hai lần, dùng hai tài khoản kiểm tra luồng trả lời, chuông, URL tới mục trả lời và quyền kiểm duyệt.

## Giai đoạn 14 — Kiểm tra tổng hợp

- [x] Migration `005`, bốc đủ 5 câu đúng cơ cấu, đồng hồ phía máy chủ, một bài mở mỗi tài khoản và qCode riêng có hạn.
- [x] Giao diện bài làm/kết quả, lịch sử giao tiếp riêng, bình luận sau khi kết thúc và bảng xếp hạng.
- [x] Unit test bốc đề và hiển thị thời gian; tích hợp bộ test PostgreSQL có điều kiện qua `EXAM_TEST_DATABASE_URL`.
- [ ] Chạy bộ test PostgreSQL với DB kiểm thử và smoke test các giao thức thật qua Compose trước khi triển khai.
