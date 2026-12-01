# Bộ chấm

Bộ chấm chạy sáu đề mẫu trên socket thật, dùng JDK 21, không cần Docker hoặc tải phụ thuộc. Chạy các lệnh từ thư mục gốc repo:

```sh
java judge/tools/Build.java
java judge/tools/SelfTest.java
```

Build tạo `judge/build/judge.jar`. Self-test build lại, dùng cổng 2206–2209 lần lượt trên `127.0.0.1`, chạy hai lượt cùng seed và trả mã thoát khác 0 nếu có lỗi. Không chạy nhiều lượt self-test đồng thời.

## Chấm thủ công

1. Chuẩn bị thư mục bài nộp với các file Java và `manifest.json`, ví dụ `{"sources":["Main.java","TCP/Product.java"],"mainClass":"practice.Main"}`. Bỏ `mainClass` nếu chỉ có một `public static void main(String[])`. Với đề object, khai báo cả file model của bài trong manifest; có thể sao chép model mẫu của đúng đề.
2. Tạo `context.json` ở thư mục tin cậy, ví dụ `{"studentCode":"B00DCCN001","qCode":"LocalTry"}`. Cấu hình tùy chọn: `compileTimeoutMs` (10000), `acceptTimeoutMs` (2500), `sessionTimeoutMs` (5000), `heapMb` (64). Code bài phải dùng đúng định danh và địa chỉ bind; harness không sửa mã bài. Các client mẫu cục bộ đọc `SELFTEST_ID` và `SELFTEST_HOST`.
3. Tạo trước thư mục kết quả, tách khỏi thư mục bài nộp. Ví dụ lệnh với đề TCP ký tự:

```sh
java -jar judge/build/judge.jar --submission-dir work/submission --problem-id tcp-2208-hieu-cua-hai-tap-ky-tu --problem-version 1 --mode run --context-file work/context.json --bind 127.0.0.1 --output work/result/result.json
```

`run` dùng 4 ca công khai. `submit` dùng 4 ca công khai và 6 ca ẩn, yêu cầu biến môi trường `HIDDEN_TEST_SEED` từ môi trường tin cậy. `--seed-file` tùy chọn, định dạng `{"publicSeed":1433,"nonce":"ma-job-tin-cay"}`; `nonce` chỉ dùng trong `submit`. Đọc verdict từ `result.json`; mã thoát khác 0 báo lỗi CLI/ghi kết quả. `passed` là số ca đã đạt trước lỗi đầu tiên; `total` là số ca dự kiến.

**Chỉ chạy bài tin cậy ngoài sandbox.** JVM riêng và `-Xmx` không cách ly hệ thống tệp, mạng hoặc tiến trình. Cách ly, vùng kết quả riêng và giám sát OOM quy được theo tiến trình thuộc giai đoạn sandbox. Không trỏ client mẫu vào server thi thật.
