# Thiết kế giao diện ltm-judge

Đặc tả cho web luyện Lập trình mạng INT1433. Giai đoạn 6 triển khai luồng làm bài;
giai đoạn 7 bổ sung ôn tập, thi thử, bảng xếp hạng và admin. Không đổi giao thức,
cổng hay định dạng dữ liệu của đề. Xem [kiến trúc](ARCHITECTURE.md),
[quyền dữ liệu](DATABASE_DESIGN.md#quyền-đọc) và [hợp đồng bộ chấm](JUDGE_DESIGN.md).

## Khung chung và danh sách trang

Topbar 56 px: tên web, đổi sáng/tối, tài khoản hoặc nút đăng nhập. Sidebar tối hơn
nền: Trang chủ, Bài tập, Lịch sử, Thi thử, Xếp hạng; thêm Quản trị cho admin.
Panel bo 10 px, chữ 15/23 px. Trên màn hình hẹp, sidebar thu thành menu, hai cột
làm bài thành tab Đề bài / Mã nguồn, giữ thanh Chạy thử / Nộp bài dễ tiếp cận.
Điều hướng bằng bàn phím, focus rõ, badge có chữ chứ không chỉ có màu.

**GIẢ ĐỊNH:** URL bên dưới là đề xuất triển khai, chưa phải hợp đồng API. Danh
sách bài và nội dung đề Published được phép công bố; bảng xếp hạng chỉ dành cho
người đăng nhập vì đây là bảng nội bộ nhóm bạn.

| Trang | Đường dẫn | Quyền / giai đoạn |
|---|---|---|
| Trang chủ, hướng dẫn | `/` | Khách / 6 |
| Đăng ký, đăng nhập | `/register`, `/login` | Khách / 6 |
| Danh sách bài | `/problems` | Khách: Published; bộ lọc cá nhân cần đăng nhập / 6 |
| Làm bài | `/problems/[slug]` | Khách: chỉ đề công khai; workspace của người đăng nhập / 6, ôn tập ở 7 |
| Kết quả + Network Debugger | `/submissions/[id]` | Chủ bài nộp / 6 |
| Lịch sử | `/submissions` | Chủ lịch sử / 6 |
| Hồ sơ | `/profile` | Chủ hồ sơ / 6 |
| Bảng xếp hạng | `/leaderboard` | Đã đăng nhập / 7 |
| Thi thử, lượt thi, tổng kết | `/exams`, `/exams/attempts/[id]` | Chủ bộ đề/lượt thi / 7 |
| Quản trị | `/admin` | Admin / 7 |

## Bố cục và trạng thái

Các sơ đồ bỏ qua khung điều hướng chung. Khi đang tải, hiển thị trạng thái có
nhãn; khi tải lỗi, có nút Thử lại và giữ dữ liệu nhập. Không nhầm lỗi tải với
trạng thái rỗng. Hết phiên thì mời đăng nhập lại, không tự gửi lại bài. Với
tài nguyên riêng không được phép đọc, trả trạng thái không tìm thấy, không
tiết lộ tài nguyên có tồn tại hay không.

### Trang chủ

```text
+ [PM] Luyện thi Lập trình mạng +
| [Vào danh sách bài] [Đăng nhập] |
| Hướng dẫn / Thông báo           |
+--------------------------------+
```

Không có thông báo thì bỏ thẻ thông báo, vẫn giữ hướng dẫn. Khi bảo trì, nêu
phần nào tạm ngưng và không đưa thông tin nội bộ vào thông báo.

### Đăng ký và đăng nhập

```text
+ Đăng ký ---------------+   + Đăng nhập -------------+
| Tên đăng nhập          |   | Tên đăng nhập          |
| Mật khẩu / Xác nhận    |   | Mật khẩu               |
| [Tạo tài khoản]        |   | [Đăng nhập]            |
| Đã có tài khoản?       |   | Chưa có tài khoản?     |
+------------------------+   +------------------------+
```

Ban đầu form trống. Báo lỗi cạnh trường chưa hợp lệ; lỗi sai thông tin đăng
nhập dùng một thông báo chung. Khi đăng ký bị tắt, thay form bằng thông báo
và liên kết đăng nhập. Khi bị giới hạn tần suất, nhắc thử lại sau.

### Danh sách bài

```text
+ Bài tập ------------------------------------------------+
| [Tìm] [Giao thức] [Độ khó] [Tiến độ] [Xóa bộ lọc]          |
| Tên đề                 | Dạng       | Độ khó | Tiến độ  |
| [Trước] [Trang] [Sau]                                     |
+---------------------------------------------------------+
```

Phân biệt chưa có đề Published và không có kết quả theo bộ lọc; trường hợp
sau có nút Xóa bộ lọc. Giai đoạn 7 thêm lọc Yêu thích / Cần làm lại.

### Làm bài

```text
+ Tên đề / Giao thức / Cổng --------------------------------+
| [BA] Đề bài / Test công khai | [BE] Danh sách file / Tab  |
| Giao thức, thứ tự trao đổi   | Monaco Java / Main class  |
| MSV / qCode (riêng tư)       | Trạng thái lưu bản nháp    |
| [Mở gợi ý] [Mở lời giải]     | [Chạy thử] [Nộp bài]       |
+----------------------------------------------------------+
```

Dùng nhiều file `.java` và đường dẫn tương ứng với package; hiển thị model
đúng tên package của đề. Giai đoạn 7 mới có nút tự mở gợi ý/lời giải và đánh
dấu; không tải trước nội dung. Nếu chưa có nháp thì dùng starter code có sẵn;
nếu chưa có starter thì mở file trống. Báo tên file trùng/không hợp lệ hoặc
lỗi lưu, giữ mã đang soạn. Nếu thiếu MSV, đưa tới Hồ sơ và quay lại đề mà
không mất nháp. Khách không thấy MSV, qCode hay workspace cá nhân.

### Kết quả và Network Debugger

```text
+ [TEST] Verdict / Chế độ / Số ca qua / Thời gian --------+
| Danh sách ca        | Network Debugger: mốc và bước    |
| Công khai / Ẩn      | Sự kiện chọn: Text / Hex         |
| Biên dịch           | Kỳ vọng / Thực nhận / Chẩn đoán |
| [Quay lại làm bài]  | stdout / stderr nếu được phép   |
+---------------------------------------------------------+
```

Đang chờ / Đang chấm: chưa có verdict, tải trạng thái theo ID qua API web.
Mất kết nối khi tải kết quả: báo tạm ngưng cập nhật, cho thử lại cùng ID, không
tạo job mới. CE: hiện log biên dịch đã lọc, ghi “Chưa chạy ca kiểm thử”. Judge
Error: báo lỗi hệ thống và mã tương quan nếu có; không đổ lỗi cho bài nộp.

### Lịch sử

```text
+ Lịch sử của bạn ----------------------------------------+
| [Đề] [Chạy thử / Nộp bài] [Verdict]                      |
| Thời điểm | Tên đề | Chế độ | Trạng thái | [Xem kết quả] |
+---------------------------------------------------------+
```

Chưa có lượt nào: mời vào danh sách bài. Có lượt nhưng không khớp: cho xóa
bộ lọc. Phân biệt rõ Chạy thử không tính thành tích. Khi chấm lại, đánh dấu
thế hệ đang chấm; không trộn kết quả từ các thế hệ.

### Hồ sơ

```text
+ [FE] Hồ sơ ---------------------------------------------+
| Tên đăng nhập | [Mã sinh viên] [Lưu]                     |
| [Đổi mật khẩu] | [Giao diện: Tối / Sáng]                 |
| Tiến độ / Yêu thích / Cần làm lại / Thống kê lỗi         |
+---------------------------------------------------------+
```

MSV chưa có: giải thích cần bổ sung trước khi chạy/nộp. Báo lỗi định dạng hoặc
lưu thất bại ngay tại trường; không hiện MSV trên bảng xếp hạng. Chưa có kết
quả thì hiện lời mời làm bài thay cho biểu đồ trống. Tiện ích ôn tập ở giai đoạn 7.

### Bảng xếp hạng

```text
+ [LEAD] Bảng xếp hạng bạn bè ----------------------------+
| Quy tắc tính điểm                                       |
| Hạng | Tên đăng nhập | Số bài AC | Điểm                 |
+---------------------------------------------------------+
```

Chưa có thành tích hợp lệ: không tạo hạng giả, mời làm bài. Chỉ dùng kết quả
`submit` hợp lệ; không tính `run` hoặc Judge Error. Không liên kết tới bài nộp
riêng của người khác.

### Thi thử

```text
+ [LEAD] Thi thử ----------------------------------------+
| Thiết lập: [Số câu] [Thời lượng] [Bắt đầu]                |
| Đang thi: [Đếm ngược] [Câu 1...] [Đề | Code] [Nộp bài]   |
| Tổng kết: Thời điểm kết thúc / Điểm / Kết quả từng câu  |
+---------------------------------------------------------+
```

Thiếu đề đủ điều kiện: báo số câu khả dụng. Đang thi không trả gợi ý, lời giải,
payload public hay debugger chi tiết từ API phiên thi. Hết giờ: khóa gửi mới;
hiện kết quả đang chờ nếu còn bài đã nhận trước hạn. Khôi phục từ lượt thi của
chính user sau tải lại, đồng hồ lấy mốc deadline từ server.

### Quản trị

```text
+ [DEVOPS] Quản trị -------------------------------------+
| [Đề / Phiên bản] [Import] [Chấm lại]                     |
| [Tài khoản] [Cấu hình] [Xuất / Sao lưu] [Nhật ký]         |
| Bộ lọc / Bảng dữ liệu / Thao tác / Kết quả               |
+---------------------------------------------------------+
```

Không có mục khớp thì cho xóa bộ lọc; import không hợp lệ thì báo lỗi theo
đề. Xác nhận trước khi khóa tài khoản, tắt đăng ký, publish hoặc chấm lại.
Chỉ hiện tác vụ xuất/sao lưu được cấp quyền; không cấp bản sao DB hay quyền
host qua role admin web. Lỗi thao tác chỉ hiện chẩn đoán đã lọc.

## Luồng người dùng

1. Khách xem đề Published → đăng ký/đăng nhập → bổ sung MSV trong hồ sơ →
   quay lại đề. API cấp qCode ổn định theo user và đề; không lấy qCode minh họa.
2. Sửa Java nhiều file → tự lưu bản nháp theo tài khoản và phiên bản đề
   (**GIẢ ĐỊNH:** lưu cục bộ trên trình duyệt, không hứa đồng bộ giữa thiết bị)
   → Chạy thử chỉ với public → đọc kết quả, sửa mã → Nộp bài để chấm toàn bộ.
3. API kiểm phiên, MSV, phiên bản đề và quota trước khi xếp hàng. Khi có bài
   đang chờ/chấm, chỉ đường tới kết quả hiện tại; khi bị từ chối, giữ nguyên mã.
   Khi API trả ID, chuyển tới kết quả, cập nhật trạng thái tới khi hoàn tất;
   từ lịch sử có thể mở lại đúng snapshot và chế độ đã nộp.
4. Ôn tập: tự mở gợi ý/lời giải, đánh dấu yêu thích hoặc cần làm lại. Thi thử:
   chọn số câu và thời lượng → xác nhận bắt đầu → làm theo từng câu → nộp hoặc
   hết giờ → xem tổng kết; server quyết định bài đến hạn, không dựa vào đồng hồ máy.
5. Admin: import/sửa thành phiên bản mới → kiểm chứng → công bố; chấm lại bằng
   ID giữ snapshot cũ và tạo thế hệ mới. Quản lý user và đăng ký không thay đổi
   quyền đọc bài riêng.

## Network Debugger và quyền xem

- Chỉ dựng timeline cho ca công khai đã được API trả về, theo `seq`, với thời
  gian tương đối `elapsedMs`, tên bước `step`, lượt lặp `iteration` nếu có,
  chiều `C->S` (client → server), `S->C` (server → client) hoặc `system`, kiểu,
  trạng thái và `diagnosticCode`. Đánh dấu sự kiện lỗi đầu tiên nếu có.
- Chi tiết dùng `valuePreview`, `expectedPreview` khi có, `hexPreview`,
  `byteLength`, `truncated`, stdout/stderr và cờ cắt theo hợp đồng. Hiện “Đã
  rút gọn” khi có cờ. Hiện “Không có sự kiện” khi ca public không có event.
  Đây là nhật ký do bộ chấm ghi, không phải bản thu gói tin đầy đủ.
- Render preview/log dưới dạng text đã escape, không nội suy HTML. Che định
  danh ở cả text và hex, giữ che nhất quán giữa các datagram và không dựng
  lại dữ liệu đã che. Client chỉ nhận projection đã lọc, không tải `result.json`
  thô vào trình duyệt.
- Ca ẩn chỉ có ordinal, verdict, timing đã làm tròn và mã chẩn đoán tổng quát;
  không có panel sự kiện, preview, expected, độ dài, hex, stdout/stderr hay
  seed. Trong phiên thi không trả chi tiết ca public theo luật thi. Không có
  nút hay endpoint admin để bỏ các giới hạn này.
- Khách chỉ xem nội dung công khai; user chỉ xem hồ sơ, MSV/qCode, nguồn,
  kết quả, lịch sử và lượt thi của mình. Admin xem metadata quản trị và
  thống kê/nhật ký đã lọc, không xem nguồn hoặc bài riêng của người khác.
  API kiểm quyền mỗi yêu cầu (kể cả tải trực tiếp qua ID); ẩn nút chỉ là UX.

## Theme nguồn

Gốc chỉ đọc: `E:\GIT\AI-SOFTWARE-FACTORY-6-AI-AGENT\apps\factory-ui`.
Chép nguyên `src/styles/palette.css` khi triển khai; không tạo màu mới cho
verdict. Dark mặc định (`:root`, `[data-theme="dark"]`), light ghi đè bằng
`[data-theme="light"]`. Lưu tùy chọn cục bộ và áp dụng trước khi vẽ trang để
không nháy màu. Dùng `--action` / `--on-action` cho nút chính; `--ok` cho AC,
`--run` cho Đang chấm, `--info` cho Đang chờ, `--need` cho cảnh báo và
`--error` / `--error-surface` cho thông báo lỗi.

| Token | Dark | Light |
|---|---|---|
| `--bg` | `#1e1e20` | `#FFF8E7` |
| `--surface` | `#262629` | `#FFFEF8` |
| `--raised` | `#2e2e32` | `#F6EBD3` |
| `--line` | `#3a3a40` | `#DCC9A6` |
| `--text` | `#ededef` | `#3B2E24` |
| `--muted` | `#a0a0a8` | `#6E5A47` |
| `--need` | `#ff6b5e` | `#B23A2B` |
| `--run` | `#f0a53a` | `#8A5200` |
| `--ok` | `#4cc38a` | `#2F6B45` |
| `--info` | `#6ea8fe` | `#2D5E9E` |
| `--p-1` | `#56c7c2` | `#18716d` |
| `--p-2` | `#9d8cff` | `#6950be` |
| `--p-3` | `#d58ac9` | `#995487` |
| `--p-4` | `#82b6db` | `#376f94` |
| `--sidebar-bg` | `#19191b` | `#F1DFBC` |
| `--on-primary` | `#151517` | `#FFFBEA` |
| `--on-need` | `#1b0b09` | `#ffffff` |
| `--control-line` | `#777780` | `#9C8466` |
| `--error` | `#c2b6e8` | `#64468a` |
| `--error-surface` | `#332d40` | `#f1eaf8` |
| `--shadow` | `#00000040` | `#4A3B2F2E` |
| `--topbar` | `var(--bg)` | `#FFFEF8` |
| `--nav-active` | `var(--raised)` | `#FFFEF8` |
| `--nav-mark` | `var(--text)` | `#E0A458` |
| `--action` | `var(--text)` | `#E0A458` |
| `--action-hover` | `color-mix(in srgb, var(--text) 88%, var(--bg))` | `#D4924A` |
| `--on-action` | `var(--on-primary)` | `#2A211A` |

Token chung: `--size-topbar: 56px`, `--radius-panel: 10px`,
`--type-body-size: 15px`, `--type-body-line-height: 23px`. Các alias bên dưới
dùng cùng khai báo ở cả hai theme, nên giá trị theo token của theme tương ứng:

| Alias | Giá trị |
|---|---|
| `--color-canvas`, `--color-surface`, `--color-raised`, `--color-border` | Lần lượt `var(--bg)`, `var(--surface)`, `var(--raised)`, `var(--line)` |
| `--color-control-border`, `--color-text` | `var(--control-line)`, `var(--text)` |
| `--color-muted`, `--color-subtle` | `var(--muted)` |
| `--color-accent`, `--color-on-accent`, `--color-status-accent` | `var(--raised)`, `var(--text)`, `var(--info)` |
| `--color-working`, `--color-warning-surface` | `var(--run)`, `color-mix(in srgb, var(--run) 12%, var(--surface))` |
| `--color-primary-fill`, `--color-on-primary`, `--color-focus` | `var(--text)`, `var(--on-primary)`, `var(--info)` |
| `--color-success`, `--color-success-surface` | `var(--ok)`, `color-mix(in srgb, var(--ok) 10%, var(--surface))` |
| `--color-danger`, `--color-danger-surface`, `--color-shadow` | `var(--error)`, `var(--error-surface)`, `var(--shadow)` |

Font trong cả hai theme:

- `--ui: 'Inter Variable', 'Segoe UI', system-ui, sans-serif`;
  `--display` và `--font-body` dùng `var(--ui)`.
- `--mono: ui-monospace, 'Cascadia Mono', 'JetBrains Mono', Consolas, monospace`;
  `--font-mono` dùng `var(--mono)` cho Monaco và dữ liệu dạng mã.
- Tự host từ `public/fonts`: `InterVariable.woff2` và các subset
  `JetBrainsMono-{latin,latin-ext,vietnamese}.woff2`, kèm `Inter-LICENSE.txt`
  và `OFL-JetBrainsMono.txt`. Cascadia Mono là lựa chọn cục bộ trong stack;
  không thấy file Cascadia Mono ở nguồn. Khai báo `unicode-range` cho subset.

## Linh thú

Giữ nguyên SVG từ `src/assets/mascot/original/<CODE>/<CODE>_0X_<Pose>.svg`,
chép sang `web/public/mascot/<CODE>/` ở giai đoạn 6. Tham chiếu
`src/components/mascot/{OriginalMascot.tsx,state.ts,mascot.css}` để triển khai
`<Mascot code state />`. Đặt nhỏ ở lời chào, trạng thái rỗng hoặc kết quả; không
chen vào editor. Hiệu ứng thở/lắc/nhún nhẹ, tắt khi `prefers-reduced-motion`.
Linh thú trang trí không thay nhãn trạng thái cho người dùng trình đọc màn hình.

| Mã | Linh thú và khu vực | File Idle mẫu tại gốc nguồn |
|---|---|---|
| TEST | Chim xanh cầm kính lúp — bộ chấm, kết quả, Network Debugger | `src/assets/mascot/original/TEST/TEST_00_Idle.svg` |
| BE | Gấu nâu cầm laptop — làm bài, khung code | `src/assets/mascot/original/BE/BE_00_Idle.svg` |
| BA | Mèo tím đeo kính — đề bài, gợi ý, kiến thức liên quan | `src/assets/mascot/original/BA/BA_00_Idle.svg` |
| PM | Cáo cam đeo headset — trang chủ, hướng dẫn, thông báo | `src/assets/mascot/original/PM/PM_00_Idle.svg` |
| LEAD | Gà vàng đội vương miện — bảng xếp hạng, thi thử | `src/assets/mascot/original/LEAD/LEAD_00_Idle.svg` |
| DEVOPS | Gấu mèo xám cầm bánh răng — admin, bảo trì | `src/assets/mascot/original/DEVOPS/DEVOPS_00_Idle.svg` |
| FE | Thỏ hồng cầm cọ — hồ sơ, cài đặt giao diện | `src/assets/mascot/original/FE/FE_00_Idle.svg` |

Nguồn còn có `src/assets/mascot/original/MINT/` và
`src/assets/mascot/original/PLUM/`; không gán thêm khu vực vì `PLAN.md` không
chỉ định hai mã này.

| Trạng thái | Tư thế | Hậu tố file sau `<CODE>_` |
|---|---|---|
| Pending — Đang chờ | Thinking | `01_Thinking.svg` |
| Running — Đang chấm | Working | `02_Working.svg` |
| AC | Success | `04_Success.svg` |
| WA / RE / CE / Format Error | Error | `05_Error.svg` |
| TLE / Protocol Error / Connection Error | Attention | `03_Attention.svg` |
| Chưa nộp / trang trống | Idle | `00_Idle.svg` |
| Judge Error / bảo trì | Resting | `06_Resting.svg` |
| MLE (**GIẢ ĐỊNH:** `PLAN.md` chưa gán; xếp cùng nhóm vượt giới hạn với TLE) | Attention | `03_Attention.svg` |
