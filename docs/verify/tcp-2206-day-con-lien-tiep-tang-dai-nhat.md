# Dãy con liên tiếp tăng dài nhất

- Trạng thái: `published`
- Cổng: 2206

Chuẩn 10/10 (4 public, 6 hidden); 2 lời giải sai đúng verdict; 2 lượt cùng seed.

| Lời giải | Mong đợi | Thực tế | Đạt | Chẩn đoán |
|---|---|---|---|---|
| reference | AC | AC | 10/10 | OK |
| CountEdges | WA | WA | 0/10 | VALUE |
| LastRun | WA | WA | 0/10 | VALUE |

- GIẢ ĐỊNH: Máy chủ mô phỏng đóng nửa ghi sau dữ liệu; client đọc đến EOF, vẫn ghi được phản hồi. Không thêm ký tự phân cách vào thông điệp.
- GIẢ ĐỊNH: Đo độ dài đoạn liên tiếp tăng nghiêm ngặt; đoạn ví dụ chứa cả 50 và dài 5.
- Ví dụ đề ghi 4, nhưng 50 nối tiếp đoạn tăng nên đúng theo yêu cầu là 5.
- Đề không xác định cách phân khung TCP thô; không coi một lần read() là một thông điệp.

Không đối chiếu với máy chủ thi thật.
