# Bài toán quản lý thư viện – 1

- Trạng thái: `published`
- Cổng: 1099

Chuẩn 10/10 (4 public, 6 hidden); 2 lời giải sai đúng verdict; 2 lượt cùng seed.

| Lời giải | Mong đợi | Thực tế | Đạt | Chẩn đoán |
|---|---|---|---|---|
| reference | AC | AC | 10/10 | OK |
| missing-submit | Protocol Error | Protocol Error | 0/10 | RPC_MISSING |
| unchanged-object | WA | WA | 0/10 | VALUE |

- GIẢ ĐỊNH: Dùng độ dài title.trim() và giá trị pageCount đệm tối thiểu ba chữ số theo lời giải Java nguồn. Ví dụ in 18 ký tự nhưng tiêu đề thực tế dài 19 ký tự.
- Đề viết “số chữ số của pageCount” nhưng ví dụ dùng giá trị 345; quy tắc đếm chữ của tiêu đề cần đối chiếu log.

Không đối chiếu với máy chủ thi thật.
