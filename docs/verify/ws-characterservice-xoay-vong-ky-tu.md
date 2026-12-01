# Xoay vòng ký tự

- Trạng thái: `published`
- Cổng: 8080

Chuẩn 10/10 (4 public, 6 hidden); 2 lời giải sai đúng verdict; 2 lượt cùng seed.

| Lời giải | Mong đợi | Thực tế | Đạt | Chẩn đoán |
|---|---|---|---|---|
| reference | AC | AC | 10/10 | OK |
| missing-submit | Protocol Error | Protocol Error | 0/10 | RPC_MISSING |
| wrong-value | WA | WA | 0/10 | VALUE |

- GIẢ ĐỊNH: Xoay đủ một vòng nên thứ tự không đổi; ví dụ trong đề gốc không khớp quy tắc này.
- Xoay đủ một vòng trả thứ tự ban đầu. Stub vn.medianews dùng List<Integer> thay List<Character>; xác minh WSDL.

Không đối chiếu với máy chủ thi thật.
