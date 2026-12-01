# Tổng kiểm các byte không dấu theo modulo 256

- Trạng thái: `published`
- Cổng: 2206

Chuẩn 10/10 (4 public, 6 hidden); 2 lời giải sai đúng verdict; 2 lượt cùng seed.

| Lời giải | Mong đợi | Thực tế | Đạt | Chẩn đoán |
|---|---|---|---|---|
| reference | AC | AC | 10/10 | OK |
| modulo-255 | WA | WA | 0/10 | VALUE |
| signed-byte | WA | WA | 0/10 | VALUE |

- GIẢ ĐỊNH: Dùng userAlias trong bản ghi nguồn làm mã tham chiếu của đề, không dùng qCode minh họa.
- GIẢ ĐỊNH: Nội dung văn bản dùng UTF-8; luồng gửi dữ liệu kết thúc bằng EOF theo quy ước của bộ chấm TCP Byte, không thêm dấu phân cách.

Không đối chiếu với máy chủ thi thật.
