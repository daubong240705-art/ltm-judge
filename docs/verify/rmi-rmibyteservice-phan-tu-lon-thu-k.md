# Phần tử lớn thứ k

- Trạng thái: `published`
- Cổng: 1099

Chuẩn 10/10 (4 public, 6 hidden); 2 lời giải sai đúng verdict; 2 lượt cùng seed.

| Lời giải | Mong đợi | Thực tế | Đạt | Chẩn đoán |
|---|---|---|---|---|
| reference | AC | AC | 10/10 | OK |
| missing-submit | Protocol Error | Protocol Error | 0/10 | RPC_MISSING |
| wrong-value | WA | WA | 0/10 | VALUE |

- GIẢ ĐỊNH: Byte cuối chỉ chứa K, không tham gia xếp hạng. Xếp hạng byte có dấu, tính cả phần tử trùng; gửi vị trí xuất hiện đầu tiên của giá trị được chọn theo cách tìm vị trí trong lời giải tham khảo.
- “Vị trí của K” diễn giải là vị trí phần tử được chọn, không phải byte chứa tham số K.

Không đối chiếu với máy chủ thi thật.
