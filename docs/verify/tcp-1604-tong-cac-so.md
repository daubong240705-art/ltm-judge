# Tổng các số

- Trạng thái: `published`
- Cổng: 1604

Chuẩn 10/10 (4 public, 6 hidden); 2 lời giải sai đúng verdict; 2 lượt cùng seed.

| Lời giải | Mong đợi | Thực tế | Đạt | Chẩn đoán |
|---|---|---|---|---|
| reference | AC | AC | 10/10 | OK |
| JustTwo | WA | WA | 0/10 | VALUE |
| SkipFirst | WA | WA | 0/10 | VALUE |

- GIẢ ĐỊNH: Máy chủ mô phỏng đóng nửa ghi sau dữ liệu; client đọc đến EOF, vẫn ghi được phản hồi. Không thêm ký tự phân cách vào thông điệp.
- GIẢ ĐỊNH: Theo ví dụ, danh sách có thể có nhiều hơn hai số.
- Mô tả nói hai số nhưng ví dụ có bốn. GIẢ ĐỊNH: nhận danh sách dài tùy ý.
- Đề không xác định cách phân khung TCP thô; không coi một lần read() là một thông điệp.

Không đối chiếu với máy chủ thi thật.
