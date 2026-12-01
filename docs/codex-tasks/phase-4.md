# Giai đoạn 4 — Sandbox Docker + Worker

Đọc `AGENTS.md`, `docs/PLAN.md`, `docs/ARCHITECTURE.md`, `docs/JUDGE_DESIGN.md`, `docs/DATABASE_DESIGN.md`,
`judge/README.md`. Harness Java (giai đoạn 3) đã chạy được ngoài Docker; giai đoạn này đóng gói nó vào container chấm
và viết worker.

## Việc cần làm

### A. Image sandbox (`judge/sandbox/`)
- `Dockerfile` dựa trên `eclipse-temurin:21-jdk` (Ubuntu), cài `iproute2` (lệnh `ip`) và `util-linux` (`setpriv`);
  copy `judge.jar` + thư mục đề đã build; tạo user không đặc quyền `judge` (uid 10001).
- `entrypoint.sh` (LF, `set -eu`): chạy bằng root **chỉ để** `ip link set lo up` và gắn từng IP trong `EXAM_IPS`
  vào `lo` (`ip addr add <ip>/32 dev lo`), sau đó `exec setpriv --reuid=10001 --regid=10001 --init-groups
  --inh-caps=-all --bounding-set=-all --no-new-privs java -jar /opt/judge/judge.jar ...`.
- Bài nộp mount vào `/work/submission` (read-only), kết quả ghi `/work/out/result.json` (thư mục ghi được duy nhất cùng `/tmp`).
- Mock server bind các IP thi (và 127.0.0.1) để code người dùng dùng **đúng IP như đề** (`203.162.10.109`, …).

### B. Lệnh chạy container (trong worker, cấu hình được)
`docker run --rm --network none --cap-drop ALL --cap-add NET_ADMIN --security-opt no-new-privileges
 --memory 512m --memory-swap 512m --cpus 1 --pids-limit 256 --read-only --tmpfs /tmp:rw,size=64m
 --tmpfs /work/out:rw,size=8m -v <submission>:/work/submission:ro -e EXAM_IPS=... -e HIDDEN_TEST_SEED=...`
(NET_ADMIN chỉ dùng trong entrypoint rồi bị `setpriv` bỏ trước khi chạy Java — giải thích trong tài liệu.)
Giới hạn thời gian tổng cho container; quá giờ → `docker kill`, verdict TLE/Judge Error đúng thiết kế.

### C. Worker (`worker/`, Node 22 + TypeScript)
- `package.json` + `tsconfig.json` + mã nguồn. Phụ thuộc tối thiểu (`pg` hoặc Prisma client tuỳ thiết kế, không dùng dockerode nếu
  Docker CLI đủ). **Nếu sandbox Codex không cài được package do không có mạng:** vẫn viết code + `package.json`
  đầy đủ, ghi "CHƯA CHẠY npm install" — người kiểm tra sẽ cài.
- Vòng lặp: lấy job `SELECT … FOR UPDATE SKIP LOCKED`, ghi bài nộp ra thư mục tạm, chạy container, đọc `result.json`,
  ghi kết quả vào DB, dọn thư mục tạm. Giới hạn số container song song (`WORKER_CONCURRENCY`, mặc định 2).
  Mọi lỗi hạ tầng → Judge Error, không làm worker chết.
- Schema DB tối thiểu cho jobs/submissions theo `DATABASE_DESIGN.md` (nếu Prisma schema đặt ở `web/prisma/`,
  tạo luôn file đó ở đây và dùng chung).
- `worker/Dockerfile` cho Compose; cập nhật `docker-compose.yml` (worker mount docker.sock; build image sandbox).

### D. Script kiểm thử bảo mật `scripts/sandbox-smoke.(sh|ps1)` hoặc `java judge/tools/SandboxSmoke.java`
Chạy image sandbox với các bài nộp đặc biệt và in bảng kết quả:
1. Lời giải chuẩn của 6 đề mẫu → AC.
2. `while(true){}` → TLE.
3. Fork bomb / tạo 10k thread → bị chặn, không treo máy, verdict RE/TLE.
4. Kết nối `1.1.1.1:80` → thất bại (không có mạng).
5. Ghi file vào `/opt` hoặc `/` → thất bại.
6. `new Socket("203.162.10.109", 2206)` → kết nối được mock server.
7. Đọc `/proc/1/environ` hoặc biến môi trường → **không** thấy `HIDDEN_TEST_SEED` (harness phải xoá biến này
   khỏi môi trường của process người dùng).

## Tiêu chí xong
- Nếu trong phiên của bạn **có** Docker: chạy smoke test thật, dán kết quả.
- Nếu **không** truy cập được Docker (sandbox chặn): ghi rõ "CHƯA CHẠY", đảm bảo `docker build` và script smoke
  sẵn sàng để người kiểm tra chạy.
- Cập nhật `docs/IMPLEMENTATION_CHECKLIST.md`, `judge/sandbox/README.md`, `worker/README.md`.

Báo cáo theo mẫu trong `AGENTS.md`.
