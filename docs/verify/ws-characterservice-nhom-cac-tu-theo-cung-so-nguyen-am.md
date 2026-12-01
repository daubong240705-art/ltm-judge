# Nhóm các từ theo cùng số nguyên âm

- Trạng thái: `published`
- Cổng: 8080

Chuẩn 10/10 (4 public, 6 hidden); 2 lời giải sai đúng verdict; 2 lượt cùng seed.

| Lời giải | Mong đợi | Thực tế | Đạt | Chẩn đoán |
|---|---|---|---|---|
| reference | AC | AC | 10/10 | OK |
| missing-submit | Protocol Error | Protocol Error | 0/10 | RPC_MISSING |
| wrong-value | WA | WA | 0/10 | VALUE |

- GIẢ ĐỊNH: Đếm `a`, `e`, `i`, `o`, `u` không phân biệt hoa thường. Ví dụ trên sửa số nguyên âm bị đếm sai trong đề gốc.
- Ví dụ đếm sai nguyên âm và không khớp thứ tự nhóm; ưu tiên quy tắc chữ.

Không đối chiếu với máy chủ thi thật.
