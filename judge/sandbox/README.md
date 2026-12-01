# Sandbox chấm bài

Từ thư mục gốc, chạy `docker build -t ltm-judge-sandbox:local -f judge/sandbox/Dockerfile .` hoặc `docker compose --profile sandbox-build build sandbox`. Bước build đóng gói flow, model và adapter vào `judge.jar`; image cuối không chứa lời giải mẫu.

Chạy kiểm tra trên Docker Linux bằng `powershell -File scripts/sandbox-smoke.ps1` (Docker và Node 22; dùng `-SkipBuild` nếu đã build). Trên Linux có thể chạy `node --experimental-strip-types scripts/sandbox-smoke.mjs ltm-judge-sandbox:local`. Script kiểm sáu bài chuẩn, vòng lặp vô hạn, cạn PID bằng số thread hữu hạn, mạng ngoài, vùng ghi, địa chỉ IP thi và seed. Không chạy bài không tin cậy ngoài Docker.

- Container không có mạng ngoài (`--network none`); root gắn IP thi lên `lo`, bỏ `NET_ADMIN` trước khi khởi chạy launcher. TCP listen trên các IP cục bộ; UDP bind từng IPv4 của `lo` và phản hồi từ chính IP nhận gói.
- Launcher tin cậy giữ `SETUID`, `SETGID`, `SETPCAP` để đổi UID/xóa capability và `KILL` để dọn tiến trình bài nộp. Socket Unix chỉ nhận yêu cầu từ UID 10001 qua quyền file và `SO_PEERCRED`. Harness/javac chạy UID 10001, JVM chạy bài UID 10002, cả hai không có capability và đều dùng `no-new-privileges`. Launcher truyền đúng hai FD log và tạo môi trường client theo allowlist, không chuyển seed.
- `/work/submission` chỉ đọc; `/tmp` dùng chung dạng tmpfs hạn mức 64 MiB; `/work/out` là tmpfs 8 MiB mode `0700` của harness. File JAR chỉ root và nhóm harness được đọc. Không chia sẻ IPC host hoặc mount Docker socket vào sandbox.
- Harness ghi `/work/out/result.json` atomically. Sau khi harness thoát thành công, launcher đọc file dưới UID 10001 và chuyển riêng JSON ra stdout trước khi tmpfs biến mất; stdout/stderr bài nộp không nối trực tiếp ra Docker. Worker giới hạn số byte, kiểm trạng thái container và lọc lại envelope.
- TLE cần bằng chứng client chưa thoát khi hết hạn phiên. Nếu client chưa kết nối lúc hết hạn accept, sandbox đóng listener và chờ phần ngân sách phiên còn lại để phân biệt TLE, RE hoặc Connection Error. Watchdog ngoài container chỉ kết luận Judge Error nếu không có verdict tin cậy; OOM của cgroup chung không được tự gán MLE.
