# Thiết kế dữ liệu PostgreSQL / Prisma

Đây là hợp đồng schema dự kiến, không phải migration. Model Prisma đặt PascalCase, `@@map` sang bảng snake_case; FK là UUID trừ khi ghi khác, ngày giờ `timestamptz` theo UTC. Các enum: `Role(admin,user)`, `ProblemStatus(draft,verified,published)`, `Mode(run,submit)`, `JobStatus(pending,running,done,failed)`, `Visibility(public,hidden)` và `Verdict` theo `JUDGE_DESIGN.md` (tên enum DB dùng snake_case). Mặc định FK lịch sử `RESTRICT`; chỉ cascade ở dữ liệu phụ thuộc không cần lưu riêng, như session/file; khóa tài khoản và gỡ đề ưu tiên thao tác mềm.

| Bảng / model | Cột chính, quan hệ và index |
|---|---|
| `users` / `User` | `id`, `username`, `username_key` chuẩn hóa unique, `password_hash`, `student_code` nullable, `role`, `locked_at`, `created_at`, `updated_at`. Đăng nhập tìm theo `username_key`; không dùng MSV làm bằng chứng quyền sở hữu. |
| `sessions` / `Session` | `id`, `token_hash` unique, `user_id → users`, `created_at`, `expires_at`, `revoked_at`; index `(user_id, revoked_at)`, `(expires_at)` để thu hồi/dọn. |
| `settings` / `Setting` | `key` PK, `value` JSON có kiểu/allowlist theo key (`registrationEnabled`, ngưỡng quota), `updated_by → users`, `updated_at`. Không lưu seed, mật khẩu hay token triển khai. |
| `problems` / `Problem` | `id`, `slug` unique (ID inventory), `published_version_id` nullable FK phiên bản cùng đề, `archived_at`, `created_at`. Lọc theo metadata của published version. |
| `problem_versions` / `ProblemVersion` | `id`, `problem_id → problems`, `version` số tăng, `status`, `title`, `statement_original`, `statement_normalized`, `hints`, `solution`, `source_refs`, `source_qcodes`, `issues`, `variant`, `port`, `difficulty`, `flow` JSON, `spec_key`, `artifact_digest`, `verification_summary`, mốc verify/publish; unique `(problem_id, version)`, index `(status, variant, difficulty)`. Flow/spec/fixture bất biến sau verify; sửa tạo bản mới. |
| `testcases` / `Testcase` | **Chỉ public**: `id`, `problem_version_id → problem_versions`, `ordinal`, `label`, `public_seed`, `fixture` JSON biểu diễn input/expected công khai, `fixture_digest`; unique `(problem_version_id, ordinal)`. Không có hàng hidden. |
| `submissions` / `Submission` | `id`, `user_id → users`, `problem_version_id → problem_versions`, `exam_attempt_id` nullable, `mode`, `main_class` nullable, `student_code_snapshot`, `q_code_snapshot`, `active_generation`, `completed_generation` nullable, `status`, `verdict` nullable, `passed`, `total`, `elapsed_ms`, `compile_summary` JSON đã lọc, `created_at`, `finished_at`; index lịch sử `(user_id, created_at, id)` và `(problem_version_id, created_at)`, index `(exam_attempt_id, created_at)`. |
| `submission_files` / `SubmissionFile` | `submission_id → submissions`, `relative_path`, `path_key` chuẩn hóa, `source` text, `byte_size`; PK `(submission_id, path_key)`. Nguồn và manifest là snapshot, không sửa khi rejudge. |
| `jobs` / `Job` | `id`, `submission_id → submissions`, `generation`, `status`, `attempt_count`, `claim_token`, `lease_until`, `available_at`, `created_at`, `started_at`, `finished_at`, `last_error_code`; unique `(submission_id, generation)`; index hàng chờ `(available_at, created_at, id)` where pending, index lease `(lease_until)` where running. |
| `submission_results` / `SubmissionResult` | `submission_id`, `generation` (FK cùng `submission_id` sang jobs), `ordinal`, `visibility`, `testcase_id` nullable (chỉ public), `verdict`, `elapsed_ms`, `diagnostic_code`, `public_debug` nullable JSON đã giới hạn; PK `(submission_id, generation, ordinal)`. Hidden không có output, event chi tiết hoặc payload; ràng buộc SQL bắt `testcase_id` và `public_debug` null với hidden. |
| `user_problem_state` / `UserProblemState` | PK `(user_id, problem_id)`, các FK tương ứng, `q_code` ổn định, `is_accepted`, `attempt_count`, `best_score` điểm chuẩn hóa, `is_favorite`, `needs_review`, `first_accepted_at`, `updated_at`. Unique `(user_id, q_code)`; index `(problem_id, is_accepted)` và `(user_id, is_favorite)`; tạo hàng khi mở đề nếu chưa có. |
| `exams` / `Exam` | `id`, `owner_id → users`, `title`, `duration_seconds`, `status`, `created_at`; index `(owner_id, created_at)`. Bộ đề/thời lượng bất biến khi đã có lượt thi. |
| `exam_problems` / `ExamProblem` | `exam_id → exams`, `problem_version_id → problem_versions`, `ordinal`, `weight`; PK `(exam_id, ordinal)`, unique `(exam_id, problem_version_id)`. |
| `exam_attempts` / `ExamAttempt` | `id`, `exam_id → exams`, `user_id → users`, `started_at`, `deadline_at`, `submitted_at`, `status`; index `(user_id, started_at)`, unique partial `(exam_id, user_id)` với trạng thái đang thi. Điểm tính theo bài hợp lệ, phiên bản ghim, lấy kết quả tốt nhất từng câu theo trọng số. |
| `rate_limits` / `RateLimit` | PK `(action, subject_hash, window_start)`, `count`, `expires_at` có index dọn. Upsert nguyên tử theo loại hành động và tài khoản/IP theo chính sách proxy tin cậy; không lưu mật khẩu/token. |
| `audit_logs` / `AuditLog` | `id`, `actor_id` nullable, `action`, `target_type`, `target_id`, `created_at`, `summary` JSON allowlist, `request_id`; index `(created_at)`, `(actor_id, created_at)`, `(target_type, target_id, created_at)`. Không ghi body nhạy cảm. |

## Giao dịch và tính đúng đắn

- Dùng migration SQL cho partial index, `CHECK`, khóa ghép cùng đề và raw claim có bind parameter. Giới hạn một bài pending/running bằng unique partial `(user_id)` trên `submissions` (cả hai mode), đồng thời cập nhật quota trong transaction enqueue. Validate phiên thi thuộc chủ, phiên bản nằm trong đề thi và thời điểm nhận theo đồng hồ DB; bài nhận trước hạn có thể chấm xong sau hạn.
- Claim theo `(available_at, created_at, id)`; chỉ giữ khóa đủ lâu để đánh dấu running và cấp token/lease. Heartbeat và finalize so token, lease và `active_generation` cùng transaction; ghi kết quả và summary một lần. Khi retry hạ tầng, giữ generation, tăng số lần claim; rejudge chủ động tạo generation mới, không ghi đè kết quả cũ.
- Rejudge giữ snapshot phiên bản đề ở v1; sửa đề tạo phiên bản mới cho nộp mới, không âm thầm đổi hợp đồng lịch sử. Khi hoàn tất generation mới, tính lại thành tích từ các submission `submit` hoàn tất hợp lệ thuộc (user, problem), không cộng thêm lần nộp khi retry/rejudge, không ghi đè favorite/needs_review. Bảng xếp hạng lấy projection chỉ có username, tổng số bài AC và điểm theo luật công bố; không tính `run` hay Judge Error.

## Quyền đọc

| Đối tượng | Thấy / không thấy |
|---|---|
| Khách | Chỉ trang công khai và thông tin đề Published được phép công bố; không có file nguồn, lịch sử, MSV, qCode hay kết quả riêng. |
| User | Hồ sơ, qCode và bài của mình, kết quả public chi tiết, hidden chỉ summary đã lọc, tiến độ và phiên thi của mình; không thấy bài của user khác. Gợi ý/lời giải chỉ trả khi tự mở và không trong phiên thi; payload public ẩn trong giao diện/API phiên thi theo luật, không hứa chống tra cứu repo công khai. |
| Admin | Quản lý đề/phiên bản, trạng thái user, thống kê/audit đã lọc, rejudge bằng ID; không có endpoint đọc nguồn/bài riêng của user khác, token, hash mật khẩu/session, seed hay dữ liệu test ẩn. |
| Worker / vận hành | Worker chỉ đọc bản chụp cần chấm và ghi kết quả/job/thành tích theo role riêng; secret ở cấu hình máy chủ ngoài DB. Quyền DBA/host và backup là đặc quyền vận hành, không phải role admin web. |
