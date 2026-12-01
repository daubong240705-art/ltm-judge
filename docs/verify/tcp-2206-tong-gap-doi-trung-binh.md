# Tổng gấp đôi trung bình

- Trạng thái: `published`
- Cổng: 2206

Chuẩn 10/10 (4 public, 6 hidden); 2 lời giải sai đúng verdict; 2 lượt cùng seed.

| Lời giải | Mong đợi | Thực tế | Đạt | Chẩn đoán |
|---|---|---|---|---|
| reference | AC | AC | 10/10 | OK |
| RepeatFirst | WA | WA | 0/10 | VALUE |
| UseMaximum | WA | WA | 0/10 | VALUE |

- GIẢ ĐỊNH: Máy chủ mô phỏng đóng nửa ghi sau dữ liệu; client đọc đến EOF, vẫn ghi được phản hồi. Không thêm ký tự phân cách vào thông điệp.
- GIẢ ĐỊNH: Sinh cặp tối ưu duy nhất và chấp nhận cả hai thứ tự của cặp.
- Có nhiều cặp tối ưu trong ví dụ. GIẢ ĐỊNH: chỉ sinh nghiệm duy nhất đến khi xác nhận quy tắc hòa.
- Đề không xác định cách phân khung TCP thô; không coi một lần read() là một thông điệp.

Không đối chiếu với máy chủ thi thật.
