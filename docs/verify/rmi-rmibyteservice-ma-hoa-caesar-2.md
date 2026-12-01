# Mã hoá Caesar – 2

- Trạng thái: `published`
- Cổng: 1099

Chuẩn 10/10 (4 public, 6 hidden); 2 lời giải sai đúng verdict; 2 lượt cùng seed.

| Lời giải | Mong đợi | Thực tế | Đạt | Chẩn đoán |
|---|---|---|---|---|
| reference | AC | AC | 10/10 | OK |
| missing-submit | Protocol Error | Protocol Error | 0/10 | RPC_MISSING |
| wrong-value | WA | WA | 0/10 | VALUE |

- GIẢ ĐỊNH: Khi tổng vượt 127, giữ 8 bit thấp như phép cộng vào byte trong lời giải tham khảo. Ví dụ nguồn không nhất quán; kết quả được tính lại theo độ dịch 5.

Không đối chiếu với máy chủ thi thật.
