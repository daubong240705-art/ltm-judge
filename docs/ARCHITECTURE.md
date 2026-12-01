# Kiến trúc hệ thống

```text
Trình duyệt (Monaco) → Cloudflare Tunnel → Web/API (Next.js App Router + TS)
                                            │ pg / SQL
                                            ▼
                                  PostgreSQL (jobs và kết quả)
                                            ▲
                                            │ claim, lease, ghi kết quả
                                      Worker Node/TS
                                            │ Docker, một container mỗi lần chấm
                                            ▼
                       --network none: Java harness ↔ TCP/UDP qua lo ↔ Java bài nộp
                                            │ result.json → worker
```

## Vòng đời một bài

1. API xác thực session, quyền truy cập phiên bản đề, MSV, quota và ngân sách file. Từ cùng một transaction, lưu snapshot file nguồn, định danh, phiên bản đề và `mode`, rồi tạo job. Trả ID để trang kết quả poll; trình duyệt không gọi worker trực tiếp.
2. Worker claim một job trong transaction ngắn bằng `SELECT … FOR UPDATE SKIP LOCKED`, đặt lease/claim token rồi commit trước khi gọi Docker. Chốt manifest theo phiên bản, không nhận Docker args/mount từ web. Job `run` chỉ dùng public; `submit` dùng public và hidden. Seed gốc chỉ có ở worker; seed dẫn xuất qua biến môi trường của sandbox, không được chuyển vào môi trường của client.
3. Entrypoint cấu hình `EXAM_IPS` dạng địa chỉ IPv4 `/32` trên `lo`, giữ đúng cổng theo đề rồi hạ quyền trước khi compile/chạy dữ liệu người dùng. Harness listen trước khi khởi động client, chạy thử TCP/UDP thật, tổng hợp verdict và ghi kết quả riêng. IP bổ sung phải đối chiếu nguồn từng đề, không suy cổng theo adapter.
4. Worker đọc kết quả có giới hạn, xác thực hợp đồng và lọc dữ liệu ẩn. Cùng transaction có guard lease/generation, ghi kết quả, chuyển job sang hoàn tất, cập nhật thành tích nếu là `submit` hợp lệ. API chỉ trả projection theo chủ sở hữu. Worker xóa container và workspace khi xong hoặc lỗi.

## Ranh giới tin cậy

- **Web/API:** không mount Docker socket, không có seed ẩn. Cookie chứa token ngẫu nhiên, `HttpOnly`, `Secure` ở prod, `SameSite=Lax`, host-only; DB chỉ lưu digest. Băm mật khẩu Argon2id; xoay token sau đăng nhập, thu hồi khi đổi mật khẩu/khóa. Giao dịch thay đổi trạng thái kiểm Origin/CSRF; kiểm quyền phía server trên mọi resource. Đăng ký mặc định mở, admin tắt được, rate-limit đăng ký/đăng nhập/nộp bài và giới hạn một bài đang chờ/chấm mỗi tài khoản.
- **Worker/Docker:** chỉ worker giữ socket, coi quyền này tương đương quyền quản trị daemon. Worker không có ingress công khai, chạy với DB role tối thiểu; không để socket, mount host rộng, thông tin DB hoặc token tunnel vào sandbox.
- **Container:** `--network none`, không publish cổng hoặc chia sẻ namespace host; filesystem chỉ đọc, tmpfs giới hạn, giới hạn CPU/RAM/PID và watchdog ngoài container. Mặc định giai đoạn 4: 1 CPU, 512 MiB, 256 PID, `no-new-privileges`; cần xác nhận trên máy đích. Capability setup mạng chỉ ở bootstrap, cả hai JVM bỏ hết capability, không `--privileged`. Không có egress Internet/LAN; cả hai JVM chỉ trao đổi qua loopback.
- **Harness và client:** chung container **không** đồng nghĩa chung quyền. UID harness khác UID client; launcher tin cậy chỉ dùng đặc quyền tối thiểu để hạ UID/GID và dọn scope của client, không cho client lấy lại quyền. Source mount read-only; vùng biên dịch/thư mục chạy của client riêng; registry, seed, `result.json` và oracle không được client đọc/ghi. Launcher đóng FD và lọc env trước khi chạy client; kiểm soát quyền truy cập `/proc`/tín hiệu giữa UID và dọn hậu duệ trước test kế tiếp. Nếu không xác lập được sự cô lập, fail closed, không chạy bài nộp công khai. Client có thể nhìn thấy **input của chính test đang chạy**; mục tiêu che là seed, oracle và đầu ra chi tiết khỏi người xem API, không hứa giấu input khỏi client đang tính.
- **Khôi phục:** watchdog dừng cả container khi hết hạn; dùng nhãn job/claim để thu gom container bỏ sót. Lease hết hạn không ghi đè thành tích: worker mới chỉ chạy lại sau khi dọn lần cũ; token cũ không được finalize. Retry giới hạn cho lỗi hạ tầng, không retry verdict người dùng. Không phát hành nếu chưa kiểm tra các ranh giới UID, filesystem, mạng và timeout trên host thật.

## Phát triển và vận hành

| Môi trường | Cách chạy dự kiến |
|---|---|
| Windows, vòng lặp harness | JDK 21, script build/test PowerShell, `--bind 127.0.0.1`, chỉ chạy client tin cậy trỏ localhost. Không thêm IP thi lên mạng host, không chạy bài nộp công khai ngoài sandbox. |
| Windows, tích hợp | Docker Desktop với Linux containers; dùng Compose cho Postgres/web/worker, chạy sandbox Linux riêng. Kiểm IP thi loopback, khác biệt cổng, UID, timeout và quyền đọc kết quả; không coi test localhost thay cho Docker. |
| Máy chủ nhà | Linux + Compose prod, tunnel chỉ trỏ `web:3000`; không mở cổng router, không công khai Postgres/worker. Quản lý secret ngoài repo, giới hạn log/đĩa, cảnh báo lease treo, sao lưu `pg_dump` hằng ngày và diễn tập phục hồi DB. Cân nhắc gVisor nếu host hỗ trợ; kiểm thử lại khi đổi runtime. |

Chi tiết hàng đợi/quyền dữ liệu: `DATABASE_DESIGN.md`; hợp đồng DSL/CLI: `JUDGE_DESIGN.md`.
