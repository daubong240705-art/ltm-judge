# Cơ sở dữ liệu PostgreSQL

Web và worker dùng `pg` với truy vấn tham số hóa. `db/migrations/001_init.sql` giữ nguyên schema worker; `002_web.sql` thêm schema website. Kiểu định danh là UUID, thời gian là `timestamptz`.

| Bảng | Vai trò |
|---|---|
| `schema_migrations` | Tên migration, SHA-256 của SQL (chuẩn hóa xuống dòng LF), thời điểm áp dụng. Runner dùng advisory lock và một transaction cho mỗi file. |
| `users` | `username_key` chuẩn hóa và duy nhất, mật khẩu Argon2id, MSV không bắt buộc, vai trò và thời điểm khóa. Các hàng cũ của worker có thể chưa có thông tin đăng nhập. |
| `sessions`, `settings`, `rate_limits` | Chỉ lưu digest token phiên; phiên hết hạn hoặc bị thu hồi không xác thực được. Setting `registrationEnabled` là boolean. Quota là số lượt theo `(scope, subject, window_start)` với upsert nguyên tử và khóa nhóm HMAC. |
| `problems`, `problem_versions` | Slug duy nhất, version tăng theo đề. Dữ liệu catalog gồm trạng thái, tên, cổng/dạng, độ khó và JSON nội dung hiển thị. User thường chỉ thấy bản công bố mới nhất; admin thấy bản mới nhất kể cả nháp/đã kiểm chứng. |
| `drafts` | Khóa `(user_id, problem_version_id)`; danh sách file Java, lớp `main` và thời điểm lưu. Không dùng bản nháp làm snapshot của worker. |
| `submissions`, `submission_files`, `jobs` | Snapshot bất biến của phiên bản, MSV, qCode, chế độ và file nguồn. Tạo job cùng giao dịch. Unique partial index chỉ cho một bài `pending` hoặc `running` mỗi user. Quota có hiệu lực cả khi đã có bài trong hàng chờ. |
| `submission_results` | Khóa `(submission_id, generation, ordinal)`; FK `(submission_id, generation)` sang job. Ca công khai có timeline giới hạn dung lượng. SQL bắt `public_debug` là null cho ca ẩn; API chỉ trả verdict, số thứ tự, thời gian làm tròn và mã chẩn đoán chung. |
| `user_problem_state` | Tiến độ theo `(user_id, problem_id)`, qCode ổn định sau khi lưu, số lần nộp đã chấm hợp lệ, điểm cao nhất là tỷ lệ ca đạt. Không tính `run` hay Judge Error. |

Worker claim job bằng `FOR UPDATE SKIP LOCKED`, kiểm lease/token/generation trước khi ghi kết quả. Giai đoạn này không có bảng fixture hoặc test ẩn; nguồn dữ liệu chấm ở harness, seed ẩn chỉ nằm trong môi trường worker. Các bảng thi thử, audit và tách quyền SQL production thuộc giai đoạn sau.

## Áp dụng migration

Compose chạy `node db/migrate.mjs` rồi `node scripts/load-problems.mjs` trong service `migrate`. Web và worker đợi service này hoàn tất thành công. Với Node 22, các script dùng `pg` từ `web/node_modules` và `DATABASE_URL` từ môi trường.

Với DB cũ đã khởi tạo qua `worker/schema.sql`: sao lưu, dừng web/worker, dùng `pg_dump --schema-only` để đối chiếu với schema tạo bởi `001_init.sql` trên DB trống, xử lý bài đang chờ/chấm trùng user nếu có, rồi ghi nhận baseline `001_init.sql` bằng tên và SHA-256 của file LF trong `schema_migrations`. Chỉ thực hiện bước ghi nhận sau khi xác nhận schema khớp; runner không tự coi bảng đã tồn tại là một migration hợp lệ. Không xóa volume cũ để xử lý xung đột.

## Quyền đọc

- Khách chỉ đọc catalog/đề đã công bố; không có lịch sử, MSV, qCode hoặc mã nguồn.
- User chỉ xem bài nộp và chi tiết của mình. Admin được xem chi tiết và mã nguồn từ URL bài nộp đã biết; lịch sử vẫn chỉ liệt kê bài của tài khoản đang đăng nhập. Không vai trò web nào thấy dữ liệu ca ẩn, seed, hash mật khẩu hay token phiên.
- Thay đổi nghĩa của đề chấm cần phát hành phiên bản mới đồng bộ với registry của harness; không sửa hợp đồng của phiên bản đã có snapshot. Loader chỉ nạp tài liệu và trạng thái phát hành, không thay đổi artifact chấm.
