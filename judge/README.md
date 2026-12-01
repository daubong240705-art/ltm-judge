# Bộ chấm

## Chạy máy chủ phòng thi

Build bằng `java judge/tools/Build.java`, rồi chạy `java -jar judge/build/judge.jar exam-server --config env`. `EXAM_BIND` mặc định `0.0.0.0`, `EXAM_PUBLIC_HOST` là IPv4/tên DNS hiển thị cho client, `EXAM_SERVER_TOKEN` là bí mật khớp với web và `WEB_INTERNAL_URL` mặc định `http://web:3000`. Thay `env` bằng đường dẫn JSON chứa các khóa cùng tên để cấu hình từ file; không commit file chứa token.

`java judge/tools/ExamServerTest.java` build JAR, chạy daemon loopback với API giả lập và dùng các client mẫu qua mạng thật. Cần JDK 21 và JAX-WS RI có sẵn. Cổng dựa trên catalog `published`; khởi động lại sau khi đổi catalog. API dùng mạng Docker nội bộ; chỉ publish cổng thi như hướng dẫn trong `README.md` ở gốc repo.

## Harness kiểm thử cục bộ (không triển khai lên web)

Bộ chấm dùng giao tiếp mạng thật với JDK 21. Để build cục bộ, đặt bản JAX-WS RI 2.3.7 đã giải nén vào `third_party/jaxws-ri/` (cần `lib/*.jar`); Dockerfile tải bản ZIP và kiểm SHA-1 khi build. Chạy từ thư mục gốc repo:

```sh
java judge/tools/Build.java
java judge/tools/SelfTest.java
```

Build tạo `judge/build/judge.jar` và `judge/build/ws/` (giữ cùng nhau). Self-test chạy 6 đề TCP/UDP và 7 đề RMI/SOAP trên `127.0.0.1`, hai lượt cùng seed. Không chạy đồng thời các công cụ dùng chung cổng/build.

## RMI và SOAP

- RMI: registry `1099`, export `1100`, trên IP bind. Thêm interface và model của đề vào manifest, ở đúng package `RMI`; starter trên web có interface và cho phép thêm model.
- SOAP: server `:8080/JNPWS/<Service>?wsdl`; thêm `import vn.medianews.*` và dùng lớp `*_Service`. Bộ chấm cấp sẵn stub JAX-WS gốc và dependencies, không cần khai báo chúng trong manifest. Khi bind cục bộ, truyền URL `127.0.0.1` vào constructor; constructor mặc định của stub gốc trỏ IP thi, chỉ dùng trong sandbox mô phỏng.
- Tách `studentCode` và `qCode` thành hai tham số. Flow `call` đối chiếu operation theo thứ tự; `RPC_SERVICE`, `RPC_ORDER`, `RPC_MISSING`, `RPC_EXTRA` phân biệt lỗi lời gọi, `VALUE` là sai kết quả. Chẩn đoán bổ sung `RMI_SIGNATURE`, `RMI_PACKAGE`, `RMI_UID` khi lỗi RMI tương ứng xuất hiện trong stderr. Bài SOAP mặc định có 8 giây JVM mỗi ca; dữ liệu ca ẩn không xuất hiện trong nhật ký.
- `java judge/tools/VerifyProblems.java --only rpc --repeat 3` kiểm chứng riêng nhóm đề này. Trạng thái `verified` không tự động công bố.

## Chấm thủ công

1. Chuẩn bị thư mục bài nộp với các file Java và `manifest.json`, ví dụ `{"sources":["Main.java","TCP/Product.java"],"mainClass":"practice.Main"}`. Bỏ `mainClass` nếu chỉ có một `public static void main(String[])`. Với đề object, khai báo cả file model của bài trong manifest; có thể sao chép model mẫu của đúng đề.
2. Tạo `context.json` ở thư mục tin cậy, ví dụ `{"studentCode":"B00DCCN001","qCode":"LocalTry"}`. Cấu hình tùy chọn: `compileTimeoutMs` (10000), `acceptTimeoutMs` (2500), `sessionTimeoutMs` (5000), `heapMb` (64). Code bài phải dùng đúng định danh và địa chỉ bind; harness không sửa mã bài. Các client mẫu cục bộ đọc `SELFTEST_ID` và `SELFTEST_HOST`.
3. Tạo trước thư mục kết quả, tách khỏi thư mục bài nộp. Ví dụ lệnh với đề TCP ký tự:

```sh
java -jar judge/build/judge.jar --submission-dir work/submission --problem-id tcp-2208-hieu-cua-hai-tap-ky-tu --problem-version 1 --mode run --context-file work/context.json --bind 127.0.0.1 --output work/result/result.json
```

`run` dùng 4 ca công khai. `submit` dùng 4 ca công khai và 6 ca ẩn, yêu cầu biến môi trường `HIDDEN_TEST_SEED` từ môi trường tin cậy. `--seed-file` tùy chọn, định dạng `{"publicSeed":1433,"nonce":"ma-job-tin-cay"}`; `nonce` chỉ dùng trong `submit`. Đọc verdict từ `result.json`; mã thoát khác 0 báo lỗi CLI/ghi kết quả. `passed` là số ca đã đạt trước lỗi đầu tiên; `total` là số ca dự kiến.

**Chỉ chạy bài tin cậy.** JVM riêng và `-Xmx` không cách ly hệ thống tệp, mạng hoặc tiến trình. CLI cũ giữ lại cho `SelfTest` và `VerifyProblems`; không có route web gọi CLI này. Không trỏ client mẫu vào server thi thật.
