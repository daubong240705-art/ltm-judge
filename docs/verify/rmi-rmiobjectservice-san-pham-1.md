# Sản phẩm – 1

- Trạng thái: `published`
- Cổng: 1099

Chuẩn 10/10 (4 public, 6 hidden); 2 lời giải sai đúng verdict; 2 lượt cùng seed.

| Lời giải | Mong đợi | Thực tế | Đạt | Chẩn đoán |
|---|---|---|---|---|
| reference | AC | AC | 10/10 | OK |
| missing-submit | Protocol Error | Protocol Error | 0/10 | RPC_MISSING |
| wrong-value | WA | WA | 0/10 | VALUE |

- GIẢ ĐỊNH: Dùng constructor với hai giá double theo model RMI.Product gốc.
- Constructor trong PDF khai giá String nhưng thuộc tính và model Java dùng double.

Không đối chiếu với máy chủ thi thật.
