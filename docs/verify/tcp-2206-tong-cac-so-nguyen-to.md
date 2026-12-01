# Tổng các số nguyên tố

- Trạng thái: `published`
- Cổng: 2206

Chuẩn 10/10 (4 public, 6 hidden); 3 lời giải sai đúng verdict; 2 lượt cùng seed.

| Lời giải | Mong đợi | Thực tế | Đạt | Chẩn đoán |
|---|---|---|---|---|
| reference | AC | AC | 10/10 | OK |
| CompileError | CE | CE | 0/10 | COMPILE |
| NonDecimal | Format Error | Format Error | 0/10 | LAYOUT |
| SkipFirst | WA | WA | 0/10 | VALUE |

- GIẢ ĐỊNH: Dữ liệu server luôn dài đúng 23 byte với mẫu hiện tại; phản hồi kết thúc tại EOF.
- Đề không xác định cách phân khung TCP thô; không coi một lần read() là một thông điệp.

Không đối chiếu với máy chủ thi thật.
