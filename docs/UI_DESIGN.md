# Thiết kế giao diện ltm-judge

## Phòng thi

- `/` chuyển đến `/problems` nếu có phiên đăng nhập, nếu không chuyển đến `/login`.
- `/login`, `/register`: giữ form tài khoản và Turnstile theo cấu hình. Khi đăng ký phải nhập mã sinh viên (MSV).
- `/problems`: tìm theo mã hoặc tên (không phân biệt dấu), chọn nhiều dạng bài và lọc Tất cả / Đã AC / Chưa AC. Dropdown chia mục theo giao thức và cho phép chọn hoặc bỏ chọn cả giao thức. Có chip cho bộ lọc đang áp dụng, nút xoá từng mục hoặc xoá tất cả, và số kết quả trên tổng số bài.
- Thứ tự mặc định: **TCP Byte → TCP Data → TCP Char → TCP Object → UDP Data → UDP String → UDP Object → RMI Byte → RMI Character → RMI Data → RMI Object → WS Data → WS Character → WS Object**. Variant `udp-text` dùng cổng 2207 cho UDP Data, 2208 cho UDP String. Biến thể lạ nằm trong mục “(khác)” của giao thức và xếp sau 14 dạng chuẩn. Trong cùng dạng, sắp theo cổng rồi tên. Có thể đổi sang sắp theo tên hoặc đưa bài Đã AC lên trước.
- Danh sách hiển thị tiến độ tổng và theo giao thức; mở mỗi mục để xem số `x/y AC` của từng dạng. Cả dòng mở được trang đề; chỉ bài Đã AC có nhãn ✓, nền pha 9% `--ok` và vạch trái 3px. Pill ghi tên đầy đủ của dạng, màu `--p-1` đến `--p-4` lần lượt cho TCP, UDP, RMI, WS; cổng dùng font mono.
- `/profile`: sửa MSV (bắt buộc), đổi mật khẩu. Tài khoản cũ chưa có MSV được nhắc cập nhật trước khi kết nối. Quản trị viên có thể bật/tắt đăng ký tại đây.

## Trang đề

`/problems/[slug]` dùng một cột rộng: breadcrumb **Bài tập › Tên bài**, khung **Nội dung**, **Lịch sử giao tiếp** rồi **Thảo luận** với đề công bố. Không có trình soạn Java, chạy thử hay nộp mã nguồn.

- **Nội dung:** linh thú BA nhỏ cạnh tiêu đề; chip Mã câu hỏi (8 ký tự), Exam Server (`EXAM_PUBLIC_HOST`) và Cổng nếu có. Có nút sao chép và phản hồi “Đã sao chép”. Người học chạy Java trên máy mình và dùng MSV trong Hồ sơ.
- **Văn bản đề:** ưu tiên `statementMarkdown`; hỗ trợ đoạn văn, tiêu đề, in đậm/nghiêng, danh sách và blockquote cho ghi chú. Mã inline không có nút sao chép; khối mã có nút ở góc phải. Dùng chung renderer với diễn đàn: không HTML thô hoặc ảnh, chỉ liên kết Markdown `http`/`https`, mở tab mới với `nofollow noopener noreferrer`. Nếu chưa có Markdown, hiển thị văn bản cũ; IP máy thi được thay bằng ký hiệu `EXAM_PUBLIC_HOST`.
- **Lịch sử giao tiếp:** lượt mới nhất trước; huy hiệu verdict và thời điểm bắt đầu đến mili-giây (giờ Việt Nam). Ba vùng Input / Expected / Submitted dùng font mono, giữ xuống dòng, xếp dọc trên màn hình hẹp. Linh thú TEST đổi tư thế theo verdict mới nhất.
- **Cập nhật:** nút làm mới và tự tải mỗi 5 giây khi tab hiển thị; lượt mới trên trang đầu trượt nhẹ vào và nhấn viền theo verdict. Nếu lỗi tải, giữ dữ liệu hiện có và báo thử lại; nếu rỗng, nhắc chạy chương trình với mã câu hỏi ở trên.
- **Quyền xem:** trang đề hiển thị lịch sử riêng của người đang đăng nhập. API không lưu cache, luôn giới hạn truy vấn theo chủ tài khoản và đề; chỉ admin có thể yêu cầu lịch sử của tài khoản khác. Không còn `/submissions`.

## Bình luận, diễn đàn và thông báo

- **Thảo luận (BA):** dùng cùng kiểu khung với Lịch sử giao tiếp, có số bình luận chưa bị xoá và dropdown Mới nhất/Cũ nhất. Mỗi luồng xem trước tối đa 5 trả lời và có thể mở riêng. Trả lời chỉ lồng một cấp, có đường kẻ dọc; trả lời một trả lời vẫn cùng cấp và tự thêm `@tên`. Bình luận “Có lời giải” mặc định thu gọn, mở bằng “Hiện lời giải”. Bình luận gốc bị xoá chỉ còn dòng giữ chỗ khi có trả lời.
- **Soạn và đọc:** bình luận và trả lời diễn đàn dùng chung ô nhập tự giãn, thanh định dạng Markdown, chế độ Xem trước dùng renderer an toàn, và bộ đếm ký tự. Bình luận có công tắc “Có lời giải”. Mỗi mục có avatar chữ cái đầu với màu ổn định theo tên, nhãn Admin nếu có, thời gian tương đối (rê chuột để xem giờ đầy đủ) và dấu “(đã sửa)”. Sửa tại chỗ, xoá qua hộp thoại xác nhận; khách ở diễn đàn thấy lời mời đăng nhập.
- **Diễn đàn (PM):** `/forum` có 4 chuyên mục cố định, lọc và tìm tiêu đề không phân biệt hoa thường. Hiển thị ghim, khoá, tác giả, số trả lời và thời điểm hoạt động. Khách đọc được, đăng nhập mới đăng; chỉ admin mở chủ đề Thông báo. Chủ đề khoá ẩn form trả lời; chủ bài sửa/xoá, admin có thể ghim, khoá và xoá. Các hướng dẫn ghim nằm ở Chuẩn bị thi.
- **Thông báo (PM):** chuông cạnh tài khoản hiển thị số chưa đọc khi tải/làm mới trang. `/notifications` liệt kê lượt trả lời và nhắc tên, có liên kết đến đúng nội dung, đánh dấu đã đọc từng mục hoặc tất cả; không gửi email.

## Điều hướng, Phân trang

- Dropdown dùng chung có `listbox`, hỗ trợ Tab, phím mũi tên, Home/End, Enter/Space, Esc và tìm theo chữ gõ. Nhãn của bộ lọc, sắp xếp thảo luận và cỡ trang đặt bên trái ô chọn. Thanh phân trang căn giữa theo chiều dọc, mọi nút cùng chiều cao; ở màn hẹp, khoảng mục và cỡ trang ở hàng trên, các nút điều hướng ở hàng dưới.
- Bài tập, diễn đàn, thảo luận, thông báo và lịch sử dùng nút Trước/Sau, số trang, dấu lược và khoảng mục hiện tại; chọn 25/50/Tất cả. Bộ lọc, thứ tự, trang và cỡ trang nằm trong URL. Lịch sử dùng `attemptPage`/`attemptSize` độc lập với phần bình luận.
- Mascot TEST là logo, favicon và apple-touch icon. Footer có Exam Server để sao chép, GitHub, liên kết nhanh và bài hướng dẫn ghim đầu tiên (trở về chuyên mục Chuẩn bị thi nếu chưa có bài ghim). `node scripts/compose-up.mjs` truyền Git hash ngắn qua `NEXT_PUBLIC_APP_VERSION`, mặc định `dev`.
- Trang mới fade-in, dùng skeleton khi tải; chuyển động và đổi tư thế logo tắt với `prefers-reduced-motion: reduce`.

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
  `--font-mono` dùng `var(--mono)` cho mã và dữ liệu giao tiếp.
- Tự host từ `public/fonts`: `InterVariable.woff2` và các subset
  `JetBrainsMono-{latin,latin-ext,vietnamese}.woff2`, kèm `Inter-LICENSE.txt`
  và `OFL-JetBrainsMono.txt`. Cascadia Mono là lựa chọn cục bộ trong stack;
  không thấy file Cascadia Mono ở nguồn. Khai báo `unicode-range` cho subset.

## Linh thú

Giữ nguyên SVG từ `src/assets/mascot/original/<CODE>/<CODE>_0X_<Pose>.svg`,
chép sang `web/public/mascot/<CODE>/` ở giai đoạn 6. Tham chiếu
`src/components/mascot/{OriginalMascot.tsx,state.ts,mascot.css}` để triển khai
`<Mascot code state />`. Dùng BA ở đề và TEST ở lịch sử, kích thước nhỏ.
Hiệu ứng thở/lắc/nhún nhẹ, tắt khi `prefers-reduced-motion`.
Linh thú trang trí không thay nhãn trạng thái cho người dùng trình đọc màn hình.

### Chế độ Kiểm tra 60 phút

- **Kiểm tra** trên thanh điều hướng dẫn đến `/exam`: luật, xác nhận tự làm, tiếp tục bài dở, lịch sử cá nhân và bảng xếp hạng có mascot LEAD. Chỉ bài đã kết thúc được xếp hạng; hiển thị tên tài khoản, không hiển thị MSV.
- `/exam/[id]` dùng thanh dính gồm đồng hồ `mm:ss`, điểm hiện tại, xác nhận nộp và 5 liên kết câu. Còn tối đa 10 phút chuyển màu cảnh báo; còn tối đa 1 phút chuyển màu khẩn. Trình duyệt đếm bằng thời gian đơn điệu và đồng bộ lại với máy chủ mỗi 5 giây khi trang hiển thị.
- Câu đang chọn dùng chung khung đề phòng thi, nút sao chép và lịch sử giao tiếp tự làm mới mỗi 5 giây. Không hiển thị bình luận trên trang kiểm tra khi còn giờ; các trang luyện tập giữ hành vi hiện có.
- Khi nộp hoặc hết giờ, bỏ mã riêng và hiển thị điểm, thời lượng, AC đầu tiên tính từ lúc bắt đầu, số lượt chạy, đường dẫn luyện tập và bình luận của câu đang chọn.

| Mã | Linh thú và khu vực | File Idle mẫu tại gốc nguồn |
|---|---|---|
| TEST | Chim xanh cầm kính lúp — lịch sử giao tiếp | `src/assets/mascot/original/TEST/TEST_00_Idle.svg` |
| BA | Mèo tím đeo kính — nội dung đề, danh sách rỗng | `src/assets/mascot/original/BA/BA_00_Idle.svg` |

| Trạng thái | Tư thế | Hậu tố file sau `<CODE>_` |
|---|---|---|
| AC | Success | `04_Success.svg` |
| WA / Format Error | Error | `05_Error.svg` |
| TLE / Protocol Error / Connection Error | Attention | `03_Attention.svg` |
| Chưa có lần kết nối | Idle | `00_Idle.svg` |
| Judge Error / bảo trì | Resting | `06_Resting.svg` |
