# Giai đoạn 13 — Hoàn thiện giao diện (polish) theo phản hồi của chủ dự án

Đọc `AGENTS.md`, `docs/UI_DESIGN.md`, `web/app/**`, `web/components/**`, `web/app/globals.css`, `web/app/palette.css`.
Giữ theme hiện có (token palette dark/light, font, mascot). Không thêm package (sandbox không có mạng) — tự viết component.

## Lỗi cần sửa (từ ảnh chụp production)
1. **Khoảng trống thừa sau code inline** trong nội dung đề (`InputStream`, `a`, `b`, `2|5`, `32`… bị đệm một khoảng trắng lớn phía sau):
   nút "sao chép" của code inline đang chiếm chỗ trong dòng. Code inline **không** có nút sao chép riêng (hoặc nút nổi tuyệt đối,
   không chiếm chỗ, chỉ hiện khi hover); khối code nhiều dòng giữ nút sao chép góc phải. Kiểm tra lại mọi khoảng cách/padding inline.
2. **Blockquote**: dòng `> Ghi chú: …` đang hiện nguyên dấu `>`. Renderer Markdown phải hỗ trợ blockquote (an toàn) và hiển thị
   thành khung ghi chú nhỏ, dịu mắt.
3. **Nội dung ghi chú**: rà `statementMarkdown` của mọi đề trong `problems/*/metadata.json`: **xoá** các ghi chú nói về chi tiết nội bộ
   máy chủ/bộ chấm (vd "Máy chủ mô phỏng đóng nửa ghi sau dữ liệu; client đọc đến EOF…", "không coi một lần read() là một thông điệp",
   "fixture", "GIẢ ĐỊNH" kỹ thuật). Chỉ giữ ghi chú thật sự giúp người làm bài hiểu đề (vd quy tắc khi hoà, cách đếm vị trí từ 0),
   viết lại ngắn gọn, tự nhiên. Chạy lại `python scripts/check_statements.py`.
4. **Thứ tự mặc định danh sách bài**: theo nhóm dạng bài **TCP Byte → TCP Data → TCP Char → TCP Object → UDP → RMI → WS**,
   trong nhóm theo cổng rồi theo tên. Có điều khiển sắp xếp (Mặc định / Tên / Trạng thái) bằng component select tự làm.

## Làm lại chi tiết giao diện
- **Select/Dropdown tự làm** (thay mọi `<select>` native, cả trên trang hồ sơ, bộ lọc, diễn đàn…): nút mở có mũi tên xoay,
  danh sách nổi có bóng đổ + bo góc theo token, mục đang chọn có dấu ✓, hover/focus rõ ràng; **truy cập bàn phím đầy đủ**
  (Tab, ↑/↓, Home/End, Enter/Space chọn, Esc đóng, gõ chữ để nhảy), `role="listbox"`/`aria-*` đúng, đóng khi click ra ngoài.
  Hỗ trợ chọn nhiều (bộ lọc dạng bài) dạng checkbox trong dropdown + hiển thị chip đã chọn.
- **Bộ lọc**: ô tìm kiếm có icon + nút xoá chữ; chip bộ lọc đang áp dụng (bấm × để bỏ từng cái); nút **"Xoá bộ lọc"** dạng nút phụ có icon,
  **mờ/disabled khi chưa lọc gì**; đếm kết quả "Hiển thị x / y bài".
- **Danh sách bài dễ nhận ra trạng thái**:
  - **Đã AC**: nền xanh rất nhạt theo token `--ok` (color-mix ~8–10%), vạch màu xanh 3px bên trái, nhãn **✓ Đã AC** màu xanh.
  - **Mọi bài chưa AC** (kể cả đã thử nhưng chưa đúng): trung tính, **không** có nhãn "Đã thử" — chủ dự án chỉ muốn làm nổi bài đã AC.
    Bỏ trạng thái "Đã thử" khỏi cột trạng thái và khỏi bộ lọc (bộ lọc trạng thái chỉ còn: Tất cả / Đã AC / Chưa AC).
  - Cả dòng bấm được (hover nâng nền nhẹ), tên bài nổi bật, mã đề nhỏ màu muted, nhãn dạng bài là pill màu theo nhóm (TCP/UDP/RMI/WS
    mỗi nhóm một sắc độ từ `--p-1..4`), cột cổng font mono.
  - Đầu trang: thanh **tiến độ** "Đã AC x / y bài" (progress bar animate khi tải) + số theo từng nhóm.
  - Kiểm tra đủ tương phản ở cả dark và light.
- **Hiệu ứng chuyển động** (tinh tế, 150–250ms, `ease-out`): hover/focus nút và dòng; dropdown mở fade + scale nhẹ; chuyển trang fade-in;
  lượt mới trong **Lịch sử giao tiếp** trượt vào + nháy viền theo màu verdict; nút sao chép đổi icon ✓ "Đã sao chép"; skeleton khi tải.
  **Tắt toàn bộ** khi `prefers-reduced-motion: reduce`.
- **Logo**: dùng mascot **TEST** (chim xanh cầm kính lúp, `web/public/mascot/TEST/TEST_00_Idle.svg`) làm logo cạnh chữ
  "LTM Judge" trên thanh điều hướng (thay ký hiệu ◆), kích thước ~28–32px, căn giữa theo chiều dọc; hover nhẹ đổi sang tư thế
  `TEST_04_Success` (tắt khi reduced-motion). Tạo **favicon** từ cùng mascot (`app/icon.svg` hoặc tương đương của Next.js,
  có nền trong suốt) và `apple-icon` nếu được. Giữ file LICENSE của mascot.
- **Phân trang** (đang là chữ "Trang 1/3 · 65 bài  Sau →" kiểu link mặc định): làm component phân trang hợp giao diện —
  nút ‹ Trước / Sau › dạng nút phụ, các số trang dạng ô bo góc (trang hiện tại tô màu nhấn), dấu … khi nhiều trang,
  disabled rõ ràng ở trang đầu/cuối, hiển thị "Bài 1–25 / 65"; ô chọn số bài mỗi trang (25/50/Tất cả) dùng select tự làm;
  giữ trang/bộ lọc trên URL (query string) để F5/back không mất. Áp dụng cho mọi danh sách có phân trang (bài tập, diễn đàn, lịch sử, thông báo).
- **Liên kết quay lại / breadcrumb** (đang là link gạch chân "← Danh sách bài tập"): làm thành breadcrumb gọn
  `Bài tập › <tên bài>` hoặc nút phụ có icon, không gạch chân mặc định; hover/focus theo token.
- **Footer** (mọi trang, ở cuối, gọn 1–2 dòng trên desktop):
  - Logo mascot nhỏ + "LTM Judge — luyện thi Lập trình mạng (INT1433)".
  - Liên kết **GitHub dự án**: https://github.com/daubong240705-art/ltm-judge (icon GitHub SVG tự vẽ inline, mở tab mới).
  - **Exam Server**: giá trị `EXAM_PUBLIC_HOST` + nút sao chép; liên kết nhanh: Bài tập · Diễn đàn · Hướng dẫn chuẩn bị thi (bài ghim).
  - **Phiên bản**: commit ngắn của bản build (nhận qua biến môi trường build, vd `NEXT_PUBLIC_APP_VERSION`; Dockerfile/compose truyền
    `git rev-parse --short HEAD` nếu có, mặc định "dev").
  - Dòng nhỏ: "Dự án học tập, không phải hệ thống chính thức của PTIT. Nguồn đề tham khảo: xem `sources/external` trên GitHub."
  - Dark/light đúng token, không chiếm nhiều chỗ, responsive.
- Rà toàn bộ các trang (đăng nhập/đăng ký, danh sách, đề, hồ sơ, diễn đàn, bình luận, thông báo): khoảng cách nhất quán (thang 4/8px),
  tiêu đề rõ, trạng thái rỗng/lỗi thân thiện, focus ring nhìn thấy được, không tràn ngang trên màn 1280px và 1440px.

## Kiểm thử
- Unit test: select tự làm (bàn phím, chọn nhiều, đóng khi Esc/click ngoài), sắp xếp mặc định theo nhóm, renderer blockquote an toàn,
  code inline không còn nút chiếm chỗ.
- `npm --prefix web run typecheck`, `npm --prefix web test`, `npm --prefix web run build` (người kiểm tra sẽ build lại nếu sandbox chặn),
  `python scripts/check_statements.py` — chạy thật.
- Cập nhật `docs/UI_DESIGN.md`.

Báo cáo theo mẫu trong `AGENTS.md`.
