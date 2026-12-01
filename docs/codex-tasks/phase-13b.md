# Giai đoạn 13b — Sửa giao diện theo phản hồi (chia dạng bài, bình luận, ô "Mỗi trang")

Đọc `AGENTS.md`, `docs/UI_DESIGN.md`, `web/app/**`, `web/components/**`, `web/lib/**`, `web/app/globals.css`.
Giữ theme/token hiện có, không thêm package. Một agent khác đang sửa `problems/` và `judge/` ở worktree khác — **không sửa
`problems/`, `judge/`, `db/migrations` đã có** (chỉ thêm migration mới nếu thật sự cần).

## 1. Chia dạng bài đầy đủ cho mọi giao thức (hiện chỉ TCP được chia)
Dùng đúng cách gọi của hệ thống thi DB PTIT. Nhóm hiển thị (nhãn, bộ lọc, tiến độ theo nhóm, thứ tự mặc định) phải là:

| Thứ tự | Nhóm | Xác định từ |
|---|---|---|
| 1–4 | TCP Byte · TCP Data · TCP Char · TCP Object | variant `tcp-byte/data/char/object` |
| 5 | **UDP Data** | variant `udp-text` **và cổng 2207** |
| 6 | **UDP String** | variant `udp-text` **và cổng 2208** |
| 7 | **UDP Object** | variant `udp-object` |
| 8–11 | **RMI Byte · RMI Character · RMI Data · RMI Object** | variant `rmi-byte/character/data/object` |
| 12–14 | **WS Data · WS Character · WS Object** | variant `ws-data/character/object` |

- Viết một hàm duy nhất (vd `web/lib/problem-groups.ts`) trả `{ key, label, protocol, order }` từ (variant, port); mọi nơi dùng chung.
  Biến thể lạ → nhóm theo giao thức, xếp cuối, không crash.
- Pill nhãn: màu theo **giao thức** (TCP/UDP/RMI/WS — 4 sắc độ từ `--p-1..4`), chữ là tên nhóm đầy đủ ("UDP String", "RMI Data"…).
- Bộ lọc dạng bài: dropdown chọn nhiều, mục được **gom theo giao thức** (tiêu đề nhóm TCP/UDP/RMI/WS + các dạng con), có "chọn cả giao thức".
- Thanh tiến độ: theo giao thức, mở ra xem từng dạng con (x/y AC).
- Thứ tự mặc định: theo bảng trên, trong nhóm theo cổng rồi tên.
- Unit test cho hàm phân nhóm (đủ 14 nhóm + udp theo cổng + biến thể lạ).

## 2. Khu vực bình luận (dưới Lịch sử giao tiếp) — làm lại cho đẹp và đồng bộ
- Khung "Thảo luận" cùng phong cách card với "Nội dung"/"Lịch sử giao tiếp" (header có mascot BA, tiêu đề, số bình luận, sắp xếp
  Mới nhất/Cũ nhất bằng select tự làm).
- Ô viết bình luận: textarea tự giãn, viền/focus theo token, thanh công cụ nhỏ (đậm, code, khối code, link) + tab **Xem trước**
  (render bằng renderer Markdown an toàn), checkbox "Có lời giải" là toggle đẹp, đếm ký tự, nút Gửi là nút chính; khi chưa đăng nhập
  hiển thị lời mời đăng nhập gọn.
- Mỗi bình luận: avatar chữ cái đầu (màu ổn định theo username), tên, nhãn "Admin" nếu có, thời gian tương đối ("5 phút trước", tooltip
  thời gian đầy đủ), "(đã sửa)"; nội dung; hàng hành động nhỏ (Trả lời · Sửa · Xoá) chỉ hiện đậm khi hover/focus; trả lời lồng 1 cấp
  có đường kẻ dọc bên trái; bình luận "Có lời giải" là khung thu gọn có nút "Hiện lời giải".
- Sửa tại chỗ (inline), xác nhận xoá bằng hộp thoại tự làm (không dùng `confirm()`), trạng thái rỗng thân thiện.
- Áp dụng cùng component cho trả lời trong **diễn đàn** để thống nhất.

## 3. Phân trang — ô "Mỗi trang" bị thụt xuống
Nhãn "Mỗi trang" đặt **cùng hàng, bên trái** ô select, toàn bộ thanh phân trang (`Bài 51–65 / 65` · các nút trang · `Mỗi trang [25 ▾]`)
căn giữa theo chiều dọc, chiều cao các nút/ô bằng nhau; responsive: màn hẹp thì xuống 2 hàng gọn gàng.
Rà các chỗ khác có label đặt trên select gây lệch hàng (bộ lọc, diễn đàn) và sửa tương tự.

## Kiểm thử
- `npm --prefix web run typecheck`, `npm --prefix web test` (thêm test cho phân nhóm, form bình luận/preview an toàn),
  `npm --prefix web run build` (người kiểm tra build lại nếu sandbox chặn) — chạy thật.
- Cập nhật `docs/UI_DESIGN.md`. Báo cáo theo mẫu trong `AGENTS.md`.
