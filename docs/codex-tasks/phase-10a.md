# Giai đoạn 10a — Chuyển sang "chế độ phòng thi": Exam Server chạy liên tục

Đọc `AGENTS.md`, `docs/PLAN.md`, `docs/ARCHITECTURE.md`, `docs/JUDGE_DESIGN.md`, `judge/README.md`,
`db/migrations/*`, `web/lib/*`, `problems/*/metadata.json|flow.json`, `judge/src/judge/*`.

## Quyết định của chủ dự án (đã chốt — không đổi)
Web phải hoạt động **giống hệ thống thi thật của PTIT**:
- Người dùng **không viết/nộp code trên web**. Họ chạy chương trình Java trên máy mình (NetBeans), kết nối tới
  **Exam Server** của dự án bằng địa chỉ + cổng trong đề, gửi `studentCode;qCode` như lúc thi.
- Exam Server nhận kết nối thật, nhận diện người dùng + đề qua `MSV;qCode`, sinh dữ liệu **ngẫu nhiên mới mỗi lần**,
  chạy đúng kịch bản của đề ở phía server, chấm kết quả client gửi về, và **ghi lịch sử giao tiếp** (thời gian, verdict,
  Input server gửi, Expected, Submitted). Web chỉ hiển thị đề + lịch sử.
- Truy cập từ Internet bằng **mở port router** trỏ thẳng vào máy chủ (không qua Cloudflare cho các cổng thi).
- Bỏ hoàn toàn chấm code trên web (worker + sandbox Docker) — không còn chạy code lạ trên máy chủ.

## Việc cần làm

### 1. Exam Server daemon (Java 21, không thư viện ngoài, tái dùng tối đa harness hiện có)
- Lệnh: `java -jar judge/build/judge.jar exam-server --config <file|env>`; bind `0.0.0.0` (cấu hình được).
- Lắng nghe **mọi cổng mà các đề `published` dùng**: TCP 1604–1606, 2206–2209 (và các cổng khác nếu metadata có),
  UDP 2207–2209, RMI registry 1099 + cổng export cố định (1100), SOAP 8080 (`/JNPWS/<Service>?wsdl`).
  Danh sách cổng tính từ metadata đề đã nạp, in ra lúc khởi động.
- **Điều phối theo định danh** (giống máy thi thật — nhiều đề dùng chung một cổng):
  đọc định danh đầu tiên theo framing của cổng; nếu một cổng có nhiều variant (vd 2206 có cả tcp-byte và tcp-data)
  thì **nhận dạng framing** (writeUTF có 2 byte độ dài; raw bytes; dòng; object) rồi tra `qCode`.
  UDP: gói đầu `;MSV;qCode`. RMI/SOAP: tham số `studentCode, qCode` của lời gọi request.
- Tra `qCode` → (user, đề) qua **API nội bộ của web** (`GET/POST` HTTP trên mạng Docker nội bộ, header bí mật
  `EXAM_SERVER_TOKEN`), dùng `java.net.http.HttpClient`. Exam Server **không** truy cập DB trực tiếp.
  `qCode` không tồn tại hoặc MSV không khớp user sở hữu qCode → đóng kết nối, ghi log hệ thống, **không** tạo lịch sử
  (giống máy thi thật: sai mã thì không có log).
- Mỗi kết nối hợp lệ = **1 lần làm bài (attempt)**: sinh dữ liệu bằng `ProblemSpec` với seed ngẫu nhiên mới, chạy flow,
  so sánh, phân loại verdict (AC, WA, Protocol Error, Format Error, TLE (quá 5s như đề), Connection Error, Judge Error).
  Gửi `POST /internal/attempts` gồm: userId/problemId (hoặc qCode), verdict, startedAt/endedAt, các dòng
  `Input`, `Expected`, `Submitted` dạng text dễ đọc (object → `toString`/JSON các trường; byte → text + hex ngắn),
  event log rút gọn. Không chặn socket chờ API: dùng hàng đợi gửi bất đồng bộ + retry.
- **AN TOÀN (bắt buộc)** — server mở ra Internet:
  - **Deserialize có allowlist** (`ObjectInputFilter`) cho TCP/UDP Object, RMI và SOAP: chỉ cho phép đúng model class của đề,
    `java.lang.String`, wrapper số, `java.util.ArrayList/List` cần thiết, mảng nguyên thuỷ; giới hạn depth/refs/bytes.
    Đặt thêm `jdk.serialFilter` mặc định chặn mọi thứ khác. RMI: `sun.rmi.registry.registryFilter` + filter cho tham số.
  - Timeout đọc/ghi theo bước (≤5s), giới hạn kích thước gói/dòng/object, giới hạn số kết nối đồng thời theo IP và tổng,
    rate limit attempt theo user. Không bao giờ in stacktrace cho client.
  - Chạy bằng user thường trong container, `read-only`, không mount docker.sock, không biến môi trường DB.
- `java.rmi.server.hostname` và địa chỉ trong WSDL lấy từ `EXAM_PUBLIC_HOST` (IP/tên miền public mà người dùng thấy).

### 2. Phía web/DB (API nội bộ + dữ liệu)
- Migration mới: bảng `attempts` (id, user_id, problem_version_id, q_code, verdict, input_text, expected_text, submitted_text,
  events jsonb rút gọn, client_ip, started_at, finished_at); cập nhật `user_problem_state` (đã AC, số lần, lần cuối).
- Route nội bộ `/api/internal/...` (chỉ chấp nhận `EXAM_SERVER_TOKEN`, không cookie/CSRF; **không** publish ra ngoài:
  chặn nếu request đi qua Cloudflare/có header proxy công khai, và ghi rõ trong README là chỉ gọi trên mạng Docker nội bộ):
  tra qCode, nhận attempt, trả danh sách đề `published` + cổng cho Exam Server khi khởi động.
- `qCode` vẫn 8 ký tự theo user + đề (hàm `questionCode` hiện có), được **lưu khi user mở đề lần đầu** để Exam Server tra được.
- MSV trở thành **bắt buộc khi đăng ký** (định danh lúc thi); user cũ thiếu MSV được nhắc cập nhật hồ sơ.

### 3. Gỡ phần chấm code trên web
- Xoá service `worker` và `sandbox` khỏi `docker-compose.yml`; xoá thư mục `worker/`, `judge/sandbox/`, các route
  submit/run/draft và bảng không còn dùng (migration drop có kiểm soát). Git history vẫn giữ lại.
- Thêm service `exam-server` vào Compose: build image Java (multi-stage, chạy `judge.jar exam-server`), map các cổng thi
  ra host (TCP + UDP), biến `EXAM_PUBLIC_HOST`, `EXAM_SERVER_TOKEN`, `WEB_INTERNAL_URL=http://web:3000`.
  JAX-WS RI tải lúc build + kiểm SHA-1 như hiện tại.

### 4. Kiểm thử (chạy thật, không cần Docker)
- `java judge/tools/ExamServerTest.java`: khởi động daemon trên `127.0.0.1` với **API nội bộ giả lập trong tiến trình test**
  (HttpServer của JDK), rồi chạy **lời giải chuẩn và lời giải sai có sẵn** của các đề (`problems/*/solutions/**`, đọc
  `SELFTEST_HOST`/`SELFTEST_ID`) như một client thật → kiểm tra attempt ghi nhận đúng verdict cho mọi đề published
  (ít nhất 1 đề mỗi variant + toàn bộ nếu đủ thời gian). Kiểm thêm: qCode sai → không có attempt; hai đề cùng cổng
  khác framing được điều phối đúng; object không thuộc allowlist bị từ chối (không deserialize).
- Web: typecheck + test + build phải pass (`npm --prefix web ...`), package đã cài sẵn, sandbox không có mạng.

Cập nhật `docs/ARCHITECTURE.md`, `docs/JUDGE_DESIGN.md`, `README.md` (danh sách cổng cần mở trên router: TCP/UDP cụ thể),
`docs/IMPLEMENTATION_CHECKLIST.md` (giai đoạn 10). Báo cáo theo mẫu trong `AGENTS.md`.
