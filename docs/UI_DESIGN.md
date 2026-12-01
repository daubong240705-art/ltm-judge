# Thiết kế giao diện ltm-judge

## Phòng thi

- `/` chuyển đến `/problems` nếu có phiên đăng nhập, nếu không chuyển đến `/login`.
- `/login`, `/register`: giữ form tài khoản và Turnstile theo cấu hình. Khi đăng ký phải nhập mã sinh viên (MSV).
- `/problems`: tìm theo mã đề hoặc tên (không phân biệt dấu), lọc theo dạng bài và trạng thái. Bảng hiển thị tên/mã đề, dạng bài (TCP Byte/Data/Char/Object, UDP, RMI, WS), cổng, trạng thái của tôi (Đã AC / Đã thử / Chưa làm) và số lần làm.
- `/profile`: sửa MSV (bắt buộc), đổi mật khẩu. Tài khoản cũ chưa có MSV được nhắc cập nhật trước khi kết nối. Quản trị viên có thể bật/tắt đăng ký tại đây.

## Trang đề

`/problems/[slug]` dùng một cột rộng: liên kết về danh sách, tên đề, khung **Nội dung**, **Lịch sử giao tiếp** rồi **Bình luận** với đề công bố. Không có editor, chạy thử hay nộp mã nguồn.

- **Nội dung:** linh thú BA nhỏ cạnh tiêu đề; chip Mã câu hỏi (8 ký tự), Exam Server (`EXAM_PUBLIC_HOST`) và Cổng nếu có. Có nút sao chép và phản hồi “Đã sao chép”. Người học chạy Java trên máy mình và dùng MSV trong Hồ sơ.
- **Văn bản đề:** ưu tiên `statementMarkdown`; hỗ trợ đoạn văn, tiêu đề, in đậm/nghiêng, danh sách và mã có nút sao chép. Dùng chung renderer với diễn đàn: không HTML thô hoặc ảnh, chỉ liên kết Markdown `http`/`https`, mở tab mới với `nofollow noopener noreferrer`. Nếu chưa có Markdown, hiển thị văn bản cũ; IP máy thi được thay bằng ký hiệu `EXAM_PUBLIC_HOST`.
- **Lịch sử giao tiếp:** lượt mới nhất trước; huy hiệu verdict và thời điểm bắt đầu đến mili-giây (giờ Việt Nam). Ba vùng Input / Expected / Submitted dùng font mono, giữ xuống dòng, xếp dọc trên màn hình hẹp. Linh thú TEST đổi tư thế theo verdict mới nhất.
- **Cập nhật:** nút làm mới và tự tải mỗi 5 giây khi tab hiển thị; mỗi trang 20 lượt, có nút xem lượt cũ hơn. Nếu lỗi tải, giữ dữ liệu hiện có và báo thử lại; nếu rỗng, nhắc chạy chương trình với mã câu hỏi ở trên.
- **Quyền xem:** trang đề hiển thị lịch sử riêng của người đang đăng nhập. API không lưu cache, luôn giới hạn truy vấn theo chủ tài khoản và đề; chỉ admin có thể yêu cầu lịch sử của tài khoản khác. Không còn `/submissions`.

## Bình luận, diễn đàn và thông báo

- **Bình luận (BA):** dưới Lịch sử giao tiếp. Sắp xếp mới nhất/cũ nhất, 10 luồng/trang; mỗi luồng xem trước tối đa 5 trả lời và có thể mở trang riêng. Trả lời một trả lời vẫn cùng cấp và tự thêm `@tên`. Bình luận “Có lời giải” luôn thu gọn khi mở trang. Bình luận gốc bị xoá chỉ còn dòng giữ chỗ khi có trả lời.
- **Diễn đàn (PM):** `/forum` có 4 chuyên mục cố định, lọc và tìm tiêu đề không phân biệt hoa thường, 20 chủ đề/trang. Hiển thị ghim, khoá, tác giả, số trả lời và thời điểm hoạt động. Khách đọc được, đăng nhập mới đăng; chỉ admin mở chủ đề Thông báo. Chủ đề khoá ẩn form trả lời; chủ bài sửa/xoá, admin có thể ghim, khoá và xoá. Các hướng dẫn ghim nằm ở Chuẩn bị thi.
- **Thông báo (PM):** chuông cạnh tài khoản hiển thị số chưa đọc khi tải/làm mới trang. `/notifications` liệt kê lượt trả lời và nhắc tên, có liên kết đến đúng nội dung, đánh dấu đã đọc từng mục hoặc tất cả; không gửi email.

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
