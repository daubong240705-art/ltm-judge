# Kế hoạch: Web luyện thi Lập trình mạng (Online Judge TCP/UDP) — giao Codex thực hiện

## Context

Bạn muốn một website kiểu Code PTIT cho môn Lập trình mạng để bạn và bạn bè luyện đề:
- có **tài khoản**, đăng ký tự do;
- đọc đề, viết Java ngay trên web, **chạy thử / nộp bài**;
- bộ chấm dựng **server giả lập thật** (TCP/UDP), không chấm kiểu stdin/stdout;
- có log giao tiếp mạng để biết code sai ở bước nào.

Đề lấy từ `TÀI LIỆU MÔN HỌC/ĐỀ ÔN TẬP, KIỂM TRA/` (4 docx + 5 pdf, ước tính hơn 100 đề). Repo hiện có ~160 file lời giải (`TCP/`, `UDP/`, `ThiTCP_2310/`, `ThiThu/`, `ThiThuUDP/`, `RMI/`, `WebService/`) để tham khảo.

**Phân vai:**
- **Codex** (`codex-cli 0.167.2`, có sẵn trên máy) viết code.
- **Claude** lên kế hoạch, viết prompt cho từng giai đoạn, chạy Codex, kiểm tra kết quả (chạy test, chạy Docker, đọc diff) rồi mới giao giai đoạn tiếp theo.

**Các quyết định đã chốt:**
- Host trên **máy chủ ở nhà chạy 24/7 + Cloudflare Tunnel**.
- **Đăng ký tự do.**
- v1 làm **TCP + UDP**. RMI và WS để giai đoạn sau.
- Giao Codex **từng giai đoạn, có kiểm tra**.

**Giả định cần xác nhận khi triển khai:** máy chủ ở nhà chạy Linux có Docker. Nếu là Windows thì vẫn chạy được bằng Docker Desktop, nhưng không dùng được gVisor.

## Thư mục, repo và cách push

- **Thư mục riêng:** `E:\GIT\ltm-judge`, git riêng, tách hẳn khỏi repo đề. Repo đề `INT1433_LAP_TRINH_MANG_HK20241` (remote của người khác) và repo `AI-SOFTWARE-FACTORY-6-AI-AGENT` **chỉ dùng để đọc**, không ghi và không commit vào.
- **Remote:** repo **public** `https://github.com/daubong240705-art/ltm-judge`, nhánh `main`. Tên repo có thể đổi.
  - Cách tạo: cài GitHub CLI (`winget install GitHub.cli`), bạn tự chạy `gh auth login` một lần, rồi Claude chạy `gh repo create daubong240705-art/ltm-judge --public --source . --push`.
  - Nếu không muốn cài `gh`: bạn tạo repo rỗng trên github.com, Claude dùng `git remote add origin …` rồi push bằng Git Credential Manager có sẵn.
- **Push đều đặn:** mỗi giai đoạn của Codex là một hoặc vài commit, **push ngay khi Claude kiểm tra đạt**. Mỗi giai đoạn có tag `phase-N`, để bạn xem tiến độ trên GitHub và quay lại được. Giai đoạn chưa đạt thì làm trên nhánh `phase-N-wip` và vẫn push để không mất code.
- **Lưu ý vì repo public:**
  - `.gitignore` chặn `.env`, token Cloudflare Tunnel, dump DB, `.codex-out/`. Chỉ commit `.env.example`.
  - **Test ẩn không được lộ trên GitHub:** test ẩn sinh lúc chạy từ generator kèm `HIDDEN_TEST_SEED` bí mật trong `.env` của máy chủ. Trong repo chỉ có test public và code generator.
  - Lời giải chuẩn nằm trong repo public. Với dự án học tập thì chấp nhận được, nhưng web vẫn chỉ hiện lời giải khi người dùng tự mở.
  - Mascot (MIT, của bạn) và font (OFL) được chép kèm file license.

## Kiến trúc đề xuất

Dự án nằm ở `E:\GIT\ltm-judge` (xem mục trên).

```
Cloudflare Tunnel ──> web (Next.js + TS, cổng 3000)  ── PostgreSQL
                                   │ (bảng jobs làm hàng đợi)
                              worker (Node/TS) ──docker run──> sandbox container (mỗi lần chấm 1 container)
                                                                ├─ judge harness (Java): mock server TCP/UDP
                                                                └─ code người dùng (javac + java)
```

| Thành phần | Công nghệ | Lý do |
|---|---|---|
| Web + API | Next.js (App Router) + TypeScript, Monaco Editor | Một stack duy nhất, Codex làm tốt |
| Đăng nhập | Tự làm: username + mật khẩu (argon2), session cookie lưu trong DB | Đơn giản, không phụ thuộc dịch vụ ngoài |
| DB | PostgreSQL + Prisma | Nhiều người dùng cùng lúc; chạy trong Compose |
| Hàng đợi | Bảng `jobs` + `SELECT … FOR UPDATE SKIP LOCKED` | Không cần Redis |
| Worker | Node/TS, gọi Docker CLI hoặc dockerode | **Chỉ worker** được cầm docker socket, web thì không |
| Sandbox | Image `eclipse-temurin:21-jdk` + judge harness | Phòng thi dùng JDK đời cao |
| Judge harness | Java, chạy theo cấu hình (DSL các bước gửi/nhận) | Một bộ chấm dùng chung cho mọi đề cùng dạng |

### Ý tưởng cốt lõi của bộ chấm

- **Mock server và code người dùng chạy chung một container `--network none`**: chỉ có loopback, không có Internet, không thấy máy chủ.
- **Giữ nguyên IP thi trong code:** entrypoint (chạy root) gắn sẵn các IP thi vào `lo` (`ip addr add 203.162.10.109/32 dev lo`, thêm `36.50.135.242`…), rồi **hạ quyền** (`setpriv`, user không phải root, bỏ hết capability) trước khi chạy harness và code người dùng. Người dùng viết `new Socket("203.162.10.109", 2206)` đúng như lúc thi, không cần sửa code. Trang làm bài ghi rõ điều này.
- **Đề mô tả bằng JSON (DSL các bước)**, ví dụ:
  `expect code(utf) → send int → send utf → expect int(cmp=exact) → expect close`.
  Có 6 adapter: `tcp-byte`, `tcp-data`, `tcp-char`, `tcp-object`, `udp-text`, `udp-object`. Riêng `udp-object` xử lý 8 byte requestId và serialize model.
- **Mã gửi lên phải khớp `MSV;qCode`:** MSV lấy từ hồ sơ người dùng, qCode sinh cho từng (người dùng, đề). Sai mã thì báo **Protocol Error**, giống thi thật không có log.
- **Bài Object:** người dùng nộp **nhiều file** (bài làm + class model trong package `TCP`/`UDP`). Harness có model riêng của nó và chạy ở JVM khác. Sai package/UID/tên thuộc tính thì báo lỗi rõ ràng.
- **Event log** của mỗi test gồm: thời điểm, chiều gửi/nhận, kiểu (`utf/int/bytes/object`), giá trị và hex. Đây chính là Network Debugger. Test ẩn bị **che giá trị** khi trả về.
- **Verdict:** AC, WA, CE, RE, TLE, MLE, Connection Error, Protocol Error, Format Error, Judge Error, Pending/Running.

### Tài khoản và an toàn (vì đăng ký tự do)

- **Tài khoản:** đăng ký (username, mật khẩu, MSV tùy chọn), đăng nhập, đăng xuất, đổi mật khẩu. Có role `admin`/`user`. Admin có thể reset mật khẩu, khóa tài khoản, **tắt đăng ký**.
- **Chống lạm dụng:** giới hạn tốc độ đăng ký và nộp bài; mỗi người chỉ có 1 bài đang chấm, tối đa N lần nộp mỗi phút. Bật Cloudflare Turnstile ở trang đăng ký bằng biến môi trường (tùy chọn).
- **Sandbox:** `--network none`, `--memory 256m`, `--cpus 1`, `--pids-limit 128`, `--read-only` + tmpfs `/tmp`, `--security-opt no-new-privileges`, chạy bằng user thường, kill khi quá thời gian, xóa container sau khi chấm. Khi chạy trên Linux thì cân nhắc thêm runtime **gVisor (`runsc`)**.
- **Cloudflare Tunnel** chỉ trỏ vào `web:3000`, **không mở port router**. Postgres và worker không lộ ra ngoài.

### Giao diện: dùng lại theme và linh thú của `E:\GIT\AI-SOFTWARE-FACTORY-6-AI-AGENT`

Toàn bộ là tranh và token của chính bạn (repo MIT). Codex **chép sang**, không vẽ lại và không tự chế màu mới.

| Nguồn (trong `AI-SOFTWARE-FACTORY-6-AI-AGENT`) | Dùng trong `ltm-judge/web` |
|---|---|
| `apps/factory-ui/src/styles/palette.css` | Token màu y nguyên. **Dark** (mặc định): nền `#1e1e20`, surface `#262629`, chữ `#ededef`. **Light** kem: nền `#FFF8E7`, surface `#FFFEF8`, chữ `#3B2E24`, nút `#E0A458`. Màu trạng thái `--ok` `--need` `--run` `--info` và các màu phụ `--p-1..4`. Bật tắt bằng `[data-theme]` |
| `palette.css` (fonts) + `apps/factory-ui/public/fonts` (OFL) | Font Inter Variable cho chữ, Cascadia Mono / JetBrains Mono cho code, tự host |
| `apps/factory-ui/src/assets/mascot/original/<CODE>/<CODE>_0X_<Pose>.svg` (9 nhân vật × 7 tư thế, ~920 KB) | Chép vào `web/public/mascot/` |
| `apps/factory-ui/src/components/mascot/OriginalMascot.tsx`, `state.ts`, `mascot.css` | Viết lại thành component `<Mascot code state />` cho Next.js: bảng ánh xạ tư thế, hiệu ứng thở/lắc/nhún, tắt khi `prefers-reduced-motion` |

**Mỗi linh thú phụ trách một khu vực của web:**

| Linh thú | Khu vực |
|---|---|
| TEST, chim xanh cầm kính lúp | Bộ chấm, trang kết quả, **Network Debugger** |
| BE, gấu nâu cầm laptop | Trang làm bài, khung code |
| BA, mèo tím đeo kính | Đề bài, gợi ý, kiến thức liên quan |
| PM, cáo cam đeo headset | Trang chủ, hướng dẫn, thông báo |
| LEAD, gà vàng đội vương miện | Bảng xếp hạng, thi thử |
| DEVOPS, gấu mèo xám cầm bánh răng | Trang admin, bảo trì |
| FE, thỏ hồng cầm cọ | Hồ sơ, cài đặt giao diện |

**Tư thế theo trạng thái chấm:**

| Trạng thái | Tư thế |
|---|---|
| Pending | Thinking |
| Running | Working |
| AC | Success |
| WA / RE / CE / Format | Error |
| TLE / Protocol / Connection Error | Attention |
| Chưa nộp, trang trống | Idle |
| Judge Error, bảo trì | Resting |

**Bố cục** theo kiểu factory-ui: topbar 56px, sidebar tối hơn nền, bo góc panel 10px, chữ 15/23px. Mascot đặt nhỏ ở trạng thái rỗng, kết quả chấm và lời chào; không đặt chen trong vùng code.

## Giai đoạn và cách giao cho Codex

Mỗi giai đoạn, Claude viết file `docs/codex-tasks/phase-N.md` trong `ltm-judge`, rồi chạy:
```
codex exec -C e:/GIT/ltm-judge -s workspace-write -o .codex-out/phase-N.md - < docs/codex-tasks/phase-N.md
```
File `AGENTS.md` ở gốc repo ghi các quy tắc chung cho Codex: UI tiếng Việt; không dùng dữ liệu giả cho chức năng lõi; không được tuyên bố "đã test" nếu chưa chạy; mỗi giai đoạn phải có test chạy được bằng một lệnh.

Phần cần Docker (sandbox, compose) có thể bị sandbox của Codex chặn. Khi đó Codex viết code và test không cần Docker, còn **Claude tự chạy kiểm tra Docker** sau. Hết mỗi giai đoạn, Claude commit, gắn tag `phase-N` và **push lên `origin/main`**. Codex không tự commit hay push.

| # | Giai đoạn | Codex làm | Claude kiểm tra (tiêu chí qua) |
|---|---|---|---|
| 0 | Khởi tạo | Repo, `AGENTS.md`, khung thư mục (`web/`, `worker/`, `judge/`, `problems/`, `scripts/`, `docs/`), `docker-compose.yml` khung | Cấu trúc đúng, compose hợp lệ |
| 1 | Phân tích đề | Trích text toàn bộ docx/pdf (cài `pypdf`), lập `PROBLEM_INVENTORY.md` + `PROBLEM_ANALYSIS.md`: **mọi** đề gồm mã, dạng, cổng, luồng giao tiếp, dữ liệu, đề trùng/thiếu, giả định. RMI/WS chỉ liệt kê, đánh dấu "giai đoạn sau" | Claude tự đếm lại số đề trong từng tài liệu để so; đối chiếu ngẫu nhiên 10 đề |
| 2 | Thiết kế | `ARCHITECTURE.md`, `DATABASE_DESIGN.md` (users, sessions, problems, testcases, submissions, jobs, results, user_problem_state, exams…), `JUDGE_DESIGN.md` (DSL JSON schema), `TESTCASE_STRATEGY.md`, `UI_DESIGN.md`, `IMPLEMENTATION_CHECKLIST.md` | Đọc duyệt thiết kế. Đây là điểm dừng để bạn xem lại |
| 3 | Judge harness (Java) | 6 adapter + DSL + checker (exact/trim/số/tập không thứ tự) + event log + phân loại verdict. Không dùng JUnit, Maven hoặc Gradle; lời giải chuẩn và lời giải sai được chạy trên socket thật. | Claude chạy `java judge/tools/SelfTest.java`, tự viết thêm 1–2 lời giải sai để thử |
| 4 | Sandbox + worker | Dockerfile sandbox (alias IP trên `lo`, hạ quyền, giới hạn tài nguyên), worker lấy job trong DB → chạy container → ghi kết quả | Claude bật Docker Desktop, chạy thử: lời giải đúng AC; `while(true)` → TLE; fork bomb bị chặn; kết nối Internet thất bại; ghi file ngoài `/tmp` thất bại; IP thi `203.162.10.109` kết nối được |
| 5 | Ngân hàng đề TCP+UDP | Với mỗi đề: `problem.json` (đề gốc + đề chuẩn hóa, cổng, DSL), generator có seed, lời giải chuẩn, 10–20 test (public/hidden), ≥2 lời giải sai; lệnh `scripts/verify-problems` xuất báo cáo cho từng đề; trạng thái Draft → Verified → Published | Claude chạy verify toàn bộ; chỉ đề có lời giải chuẩn 100% AC và lời giải sai bị bắt mới được Published |
| 6 | Website | Đăng ký, đăng nhập, hồ sơ (MSV); danh sách bài (lọc theo giao thức/độ khó/trạng thái); trang làm bài (đề bên trái, Monaco nhiều file bên phải, tự lưu); chạy thử (test public), nộp bài (toàn bộ test); lịch sử nộp; trang kết quả + Network Debugger; light/dark **theo palette + mascot ở mục Giao diện** | Claude chụp màn hình cả dark và light, so màu với `palette.css`, kiểm tra mascot đổi tư thế theo verdict; chạy `docker compose up`, tạo 2 tài khoản, nộp bài AC/WA/CE, kiểm tra người A không xem được bài của người B, test ẩn không lộ dữ liệu |
| 7 | ~~Ôn tập + thi thử + admin~~ | **ĐÃ BỎ** theo quyết định của chủ dự án (2026-12-01). Không làm. | — |
| 8 | Triển khai máy chủ nhà | `docker-compose.prod.yml`, `.env.example`, hướng dẫn `cloudflared`, backup `pg_dump` hằng ngày, `README.md` cài đặt + sử dụng | Bạn chạy trên máy chủ, truy cập được qua domain tunnel; Claude soát lại cấu hình bảo mật |
| 9 | (Sau) RMI + WS | Mock RMI registry + interface; mock SOAP service + WSDL tương thích `vn.medianews` | Như giai đoạn 5 |

## File và tài nguyên dùng lại

- **Theme + linh thú:** `E:\GIT\AI-SOFTWARE-FACTORY-6-AI-AGENT\apps\factory-ui\src\styles\palette.css`, `...\src\assets\mascot\original\`, `...\src\components\mascot\` (`OriginalMascot.tsx`, `state.ts`, `mascot.css`), `...\public\fonts\`. Sandbox `workspace-write` của Codex vẫn đọc được thư mục ngoài workspace, nên **không** thêm `--add-dir`, vì `--add-dir` sẽ cấp luôn quyền ghi vào repo kia.

- **Mẫu kết nối chuẩn cả 6 dạng**, đã test với mock server: `EXAM_CLIENT/ExamClient.java`. Dùng làm lời giải mẫu và starter code.
- **Danh sách lỗi hay gặp** (nguồn cho các lời giải sai cố ý): `HUONG_DAN_THI/04_MAU_KET_NOI_VA_LOI_SAI.md`.
- **Model gốc** (package, serialVersionUID): `TCP/*.java`, `UDP/*.java`.
- **Lời giải tham khảo** để đối chiếu (phải được kiểm lại, không tin tuyệt đối): `ThiTCP_2310/`, `UDP/`, `ThiThu/`, `ThiThuUDP/`.
- **Đề:** `TÀI LIỆU MÔN HỌC/ĐỀ ÔN TẬP, KIỂM TRA/*.docx|*.pdf`.

## Verification tổng (khi xong v1)

1. `scripts/verify-problems` cho kết quả: mọi đề Published đều có lời giải chuẩn AC 100%, các lời giải sai bị bắt, chạy lại 3 lần cho kết quả giống nhau (cùng seed).
2. Test end-to-end trên `docker compose up`: đăng ký → làm 1 đề mỗi dạng (6 dạng) → AC; nộp lời giải sai → đúng verdict và Network Debugger chỉ ra bước sai.
3. Test bảo mật sandbox (giai đoạn 4) chạy lại trên máy chủ nhà.
4. Truy cập qua Cloudflare Tunnel từ máy khác: tài khoản bạn bè dùng được, admin tắt được đăng ký.

## Việc đầu tiên sau khi duyệt

1. Tạo `E:\GIT\ltm-judge`, chạy `git init -b main`, tạo `.gitignore`, `AGENTS.md`, `docs/codex-tasks/phase-0.md`, `phase-1.md`.
2. Tạo repo public `daubong240705-art/ltm-judge`: cài `gh` rồi bạn chạy `gh auth login`, hoặc bạn tạo repo rỗng trên web. Sau đó push commit đầu tiên.
3. Chạy Codex cho giai đoạn 0–1 (chạy nền). Claude kiểm tra bảng thống kê đề, rồi commit, tag `phase-1` và push. Báo bạn trước khi sang giai đoạn thiết kế.

## Thay đổi hướng (2026-12-01): chế độ phòng thi

Chủ dự án chốt: web hoạt động **giống hệ thống thi thật** — người dùng chạy code Java trên máy mình, kết nối tới
**Exam Server** (mở port router về máy chủ), web chỉ hiện đề (dễ đọc, có nút sao chép Mã câu hỏi / Exam Server) và
**lịch sử giao tiếp** đầy đủ (Input / Expected / Submitted). Bỏ chấm code trên web (worker + sandbox), bỏ landing
(vào thẳng danh sách bài), bỏ giai đoạn 7. Thực hiện ở giai đoạn 10a (Exam Server + API nội bộ) và 10b (giao diện + đề đọc được).
