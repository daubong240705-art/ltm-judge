# Worker

Tiến trình Node 22/TypeScript dùng `pg` và Docker CLI. Dùng Docker Linux có hỗ trợ `volume-subpath` (mục tiêu Docker Engine 28) và một volume chung giữa worker và daemon. Không mount socket vào web hoặc sandbox. Docker socket cấp quyền điều khiển daemon; không triển khai cho người dùng công khai trước khi kiểm chứng toàn bộ smoke test trên host đích.

Từ thư mục gốc, cấu hình `.env` theo `.env.example` với giá trị bí mật riêng, rồi chạy:

```sh
docker compose --profile sandbox-build build sandbox
docker compose up --build db worker
```

`worker/schema.sql` tự chạy khi PostgreSQL khởi tạo volume mới. Với DB đã có dữ liệu, đối chiếu schema rồi áp dụng migration riêng; không xóa volume. Đây là schema tối thiểu (chưa có auth, nội dung đề hoặc quyền DB sản xuất). Tạo snapshot `submissions`, `submission_files` và job `pending` cùng transaction; `problems.slug` khớp ID trong JAR, `problem_versions.version = 1`. Đường dẫn file Java tương đối phân cách bằng `/`, tối đa 128 file và 1 MiB tổng cộng. Không nhận cổng, image, mount hoặc tham số Docker từ bài nộp.

- `WORKER_CONCURRENCY` mặc định 2; `SANDBOX_TIMEOUT_MS` 90000, `SANDBOX_MEMORY_MB` 512, `SANDBOX_CPUS` 1, `SANDBOX_PIDS` 256. Tăng `WORKER_STOP_GRACE_PERIOD` nếu tăng timeout. Worker chỉ mount subpath của job dưới `/work/submission` ở chế độ chỉ đọc.
- Claim bằng `FOR UPDATE SKIP LOCKED`, lease hữu hạn dài hơn ngân sách thực thi và không cần heartbeat theo nhịp test. Khi reclaim, dọn container cũ trước. Chỉ token và generation đang hoạt động được ghi kết quả. Lỗi hạ tầng thử tối đa ba lượt chạy, sau đó Judge Error; verdict bài nộp không retry. Khi DB gián đoạn, vòng lặp thử lại và job chưa finalize sẽ được reclaim khi hết lease.
- Seed gốc chỉ ở worker. Worker dẫn xuất seed theo job ID qua HMAC, gửi qua tên biến môi trường của Docker (không đưa giá trị trong argv); client không nhận seed. Docker daemon/operator vẫn có thể thấy seed dẫn xuất qua metadata container. Không ghi log thô từ Docker, DB, client hoặc ca ẩn.
- Worker nhận `result.json` qua stdout có giới hạn, kiểm mã thoát/OOM và lọc theo danh sách trường. Kết quả, summary và thành tích được ghi cùng giao dịch; `run` không tính thành tích. Hard watchdog gọi `docker kill`, rồi xóa container; deadline không quy được cho riêng client là Judge Error.

Kiểm tra logic không cần Docker: `npm --prefix worker test`. Build TS sau khi có phụ thuộc: `npm --prefix worker install` rồi `npm --prefix worker run build`. Để xử lý sự cố daemon kéo dài, chỉ kiểm tra container có nhãn `ltm-judge.sandbox=true` và workspace tương ứng; không xóa container hoặc volume của job đang hoạt động.
