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

Worker claim job bằng `FOR UPDATE SKIP LOCKED`, kiểm lease/token/generation trước khi ghi kết quả. Giai đoạn này không có bảng fixture hoặc test ẩn; nguồn dữ liệu chấm ở harness, seed ẩn chỉ nằm trong môi trường worker. Chế độ kiểm tra hiện dùng migration 005; audit và tách quyền SQL production không thuộc phạm vi này.

## Áp dụng migration

Compose chạy `node db/migrate.mjs`, `node scripts/load-problems.mjs` rồi `node scripts/seed-forum.mjs` trong service `migrate`. Web đợi service này hoàn tất thành công. Với Node 22, các script dùng `pg` từ `web/node_modules` và `DATABASE_URL` từ môi trường. Với DB mới, chạy lại seed sau khi tạo quản trị viên đầu tiên.

Với DB cũ đã khởi tạo qua `worker/schema.sql`: sao lưu, dừng web/worker, dùng `pg_dump --schema-only` để đối chiếu với schema tạo bởi `001_init.sql` trên DB trống, xử lý bài đang chờ/chấm trùng user nếu có, rồi ghi nhận baseline `001_init.sql` bằng tên và SHA-256 của file LF trong `schema_migrations`. Chỉ thực hiện bước ghi nhận sau khi xác nhận schema khớp; runner không tự coi bảng đã tồn tại là một migration hợp lệ. Không xóa volume cũ để xử lý xung đột.

## Quyền đọc

- Khách chỉ đọc catalog/đề đã công bố; không có lịch sử, MSV, qCode hoặc mã nguồn.
- User chỉ xem bài nộp và chi tiết của mình. Admin được xem chi tiết và mã nguồn từ URL bài nộp đã biết; lịch sử vẫn chỉ liệt kê bài của tài khoản đang đăng nhập. Không vai trò web nào thấy dữ liệu ca ẩn, seed, hash mật khẩu hay token phiên.
- Thay đổi nghĩa của đề chấm cần phát hành phiên bản mới đồng bộ với registry của harness; không sửa hợp đồng của phiên bản đã có snapshot. Loader chỉ nạp tài liệu và trạng thái phát hành, không thay đổi artifact chấm.

## Cộng đồng — migration 004

- `comments` gắn với `problems` (không theo phiên bản); `forum_posts` gắn với `forum_threads`. FK kép bảo đảm trả lời không thể trỏ sang đề/chủ đề khác. Tầng ghi làm phẳng `parent_id` về bình luận gốc. Xoá mềm đánh dấu `deleted_at` và dọn nội dung; hàng gốc chỉ hiện nếu còn trả lời chưa xoá. Index theo đối tượng cha, `parent_id`, thời gian và ID hỗ trợ phân trang.
- `forum_threads` giới hạn 4 chuyên mục. Index partial theo ghim/hoạt động và theo chuyên mục bỏ qua chủ đề đã xoá. Trả lời cập nhật `last_activity_at`; khoá và ghi trả lời dùng cùng khoá hàng để không đua nhau. `seed_key` duy nhất giúp nạp lại hướng dẫn mà không ghi đè chỉnh sửa hoặc khôi phục bài đã xoá.
- `notifications` lưu người nhận, tác giả, loại và tham chiếu `(ref_type, ref)` đa hình; API đọc chỉ nối nguồn còn công bố/hiển thị. Không tự gửi cho mình. Mỗi người nhận có tối đa một thông báo cho một nội dung, ưu tiên trả lời hơn nhắc tên. Ghi thông báo cùng giao dịch với nội dung; index theo người nhận hỗ trợ lịch sử và đếm chưa đọc.
- Dùng quota hiện có với 5 lượt ghi nội dung/phút và 100/ngày cho mỗi tài khoản (cửa sổ cố định theo đồng hồ DB). API POST dùng CSRF hiện có; giao dịch kiểm tra lại tài khoản chưa bị khoá, vai trò và quyền sở hữu.

## Kiểm tra 60 phút — migration 005

- `exams` lưu chủ, `started_at`, `ends_at` (+60 phút), `finished_at`, `status` (`active`, `submitted`, `expired`) và `score`. Khoá hàng tài khoản khi bắt đầu và chỉ mục unique có điều kiện bảo đảm mỗi tài khoản chỉ có một bài mở. Hết giờ được ghi nhận khi truy cập, dùng đúng `ends_at` làm thời điểm kết thúc; không cần cron.
- `exam_problems` lưu vị trí 1–5, phiên bản đề, `q_code` unique và `first_ac_at`. Bốc từ phiên bản `published` mới nhất mỗi đề; chọn 2 TCP khác dạng, 1 UDP, 1 RMI, 1 WS và giảm tối đa số đề trùng bài trước. Khoá advisory khi cấp mã ngăn mã mới trùng giữa kiểm tra và luyện tập; mã luyện tập đã cấp được giữ nguyên.
- API `resolve` kiểm tra MSV và hạn của mã kiểm tra, trả cùng định dạng với mã luyện tập. Khoá hàng `exams` tuần tự hoá nộp bài và ghi kết quả. Ghi theo ID lượt chạy để retry không cộng điểm lại; chỉ lưu lượt trong hạn và khi DB vẫn mở bài. Phiên giao tiếp đã mở trước khi đóng bài vẫn chịu timeout giao thức hiện có nhưng không thể ghi lượt mới sau khi bài đóng.
- `attempts.exam_problem_id` trỏ đến đúng câu, phiên bản và mã. Lượt kiểm tra không sửa `user_problem_state` và không xuất hiện trong lịch sử luyện tập. Mỗi câu có AC lưu thời điểm AC sớm nhất và đóng góp 2 điểm.
- Chỉ chủ bài hoặc admin xem chi tiết; chỉ chủ bài nộp được. Bảng xếp hạng lấy bài hoàn tất tốt nhất mỗi người, kể cả bài đã hết giờ chưa được ghi trạng thái; ưu tiên điểm giảm dần rồi thời lượng tăng dần. Tổng lượt xếp hạng chỉ tính bài hoàn tất.
