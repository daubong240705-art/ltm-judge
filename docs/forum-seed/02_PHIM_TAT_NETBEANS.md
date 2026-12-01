# 02 · Phím tắt NetBeans (Windows)

**Khi luyện trên LTM Judge:** Chạy mã Java bằng JDK 21 trên máy của bạn. Lấy địa chỉ **Exam Server**, cổng và **Mã câu hỏi** trên trang đề; dùng mã sinh viên đã lưu trong Hồ sơ. Xem dữ liệu và kết quả ở mục **Lịch sử giao tiếp** trên trang đề. Các đoạn Java bên dưới là khung minh hoạ; luôn ưu tiên giao thức và mẫu lớp trên đề đang luyện.

## Nhóm phải thuộc

- **Shift+F6** — Tác dụng: Chạy file đang mở — Dùng khi: Chạy bài
- **Alt+Insert** — Tác dụng: Insert Code: Constructor, Getter/Setter, toString — Dùng khi: Tạo class model
- **Ctrl+Space** — Tác dụng: Gợi ý code — Dùng khi: Quên tên hàm/class
- **Ctrl+Shift+I** — Tác dụng: Tự thêm/xóa `import` — Dùng khi: Đỏ do thiếu import
- **Alt+Enter** — Tác dụng: Xem và chọn cách sửa lỗi (bóng đèn) — Dùng khi: Dòng bị gạch đỏ
- **Alt+Shift+F** — Tác dụng: Căn lề lại code — Dùng khi: Code lộn xộn
- **Ctrl+/** — Tác dụng: Comment / bỏ comment dòng đang chọn — Dùng khi: Tạm tắt một đoạn

## Sửa code nhanh

- Ctrl+Shift+↓ / ↑ — Tác dụng: Nhân đôi dòng xuống / lên
- Alt+Shift+↓ / ↑ — Tác dụng: Di chuyển dòng xuống / lên
- Ctrl+E — Tác dụng: Xóa dòng hiện tại
- Ctrl+Z / Ctrl+Y — Tác dụng: Hoàn tác / làm lại
- Ctrl+R — Tác dụng: Đổi tên biến ở mọi chỗ
- Ctrl+P — Tác dụng: Xem tham số của hàm đang gọi

## Di chuyển và tìm

- Ctrl+F / Ctrl+H — Tác dụng: Tìm / thay thế trong file
- Ctrl+G — Tác dụng: Nhảy tới dòng số… (khi lỗi báo số dòng)
- Ctrl+Click (hoặc Ctrl+B) — Tác dụng: Mở định nghĩa class/hàm (xem class `vn.medianews` có thuộc tính gì)
- Ctrl+1 / Ctrl+4 — Tác dụng: Mở cửa sổ Projects / Output
- Ctrl+Shift+F — Tác dụng: Tìm trong cả project
- Shift+F11 — Tác dụng: Clean and Build project

## Code template: gõ chữ tắt rồi nhấn **Tab**

- `psvm` — Sinh ra: `public static void main(String[] args) { }`
- `sout` — Sinh ra: `System.out.println("");`
- `soutv` — Sinh ra: `System.out.println("bien = " + bien);` (in biến gần nhất)
- `fori` — Sinh ra: `for (int i = 0; i < ...; i++) { }`
- `fore` — Sinh ra: `for (Kieu x : danhSach) { }`
- `ifelse` — Sinh ra: `if (...) { } else { }`

Xem hoặc thêm template ở: **Tools → Options → Editor → Code Templates**.

## Insert Code cho class model (Alt+Insert)

1. Gõ xong `class` cùng các thuộc tính (xem chủ đề ghim **03 · Tạo class cho bài Object**).
2. Đặt con trỏ bên trong class → **Alt+Insert**.
3. Chọn **Getter and Setter…** → tích ô trên cùng để chọn **tất cả** → Generate.
4. **Alt+Insert** → **toString()…** → chọn tất cả → Generate.
5. (Tùy chọn) **Alt+Insert** → **Constructor…**.

Nên sinh đủ getter/setter cho mọi thuộc tính, thừa còn hơn thiếu.
