# Hiệu của hai tập ký tự

- Trạng thái: `verified`
- Cổng: 2208

Chuẩn 10/10 (4 public, 6 hidden); 2 lời giải sai đúng verdict; 2 lượt cùng seed.

| Lời giải | Mong đợi | Thực tế | Đạt | Chẩn đoán |
|---|---|---|---|---|
| reference | AC | AC | 10/10 | OK |
| DropDuplicates | WA | WA | 0/10 | VALUE |
| Intersection | WA | WA | 0/10 | VALUE |

- GIẢ ĐỊNH: Theo bước c, giữ ký tự đặc biệt và các lần lặp nếu không có trong chuỗi thứ hai.
- Chú thích đầu bài nói bỏ ký tự đặc biệt và trùng; bước c chỉ nói hiệu hai chuỗi. GIẢ ĐỊNH: theo bước c, không lọc bổ sung nếu chưa xác nhận.

Không đối chiếu với máy chủ thi thật.
