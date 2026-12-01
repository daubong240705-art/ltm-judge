# Mã hoá Base64

- Trạng thái: `published`
- Cổng: 1099

Chuẩn 10/10 (4 public, 6 hidden); 2 lời giải sai đúng verdict; 2 lượt cùng seed.

| Lời giải | Mong đợi | Thực tế | Đạt | Chẩn đoán |
|---|---|---|---|---|
| reference | AC | AC | 10/10 | OK |
| missing-submit | Protocol Error | Protocol Error | 0/10 | RPC_MISSING |
| wrong-value | WA | WA | 0/10 | VALUE |

- GIẢ ĐỊNH: Chuyển chuỗi đầu vào thành byte bằng UTF-8 trước khi mã hóa.

Không đối chiếu với máy chủ thi thật.
