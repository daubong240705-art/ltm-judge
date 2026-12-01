# Sắp xếp chuỗi theo số nguyên âm

- Trạng thái: `published`
- Cổng: 8080

Chuẩn 10/10 (4 public, 6 hidden); 2 lời giải sai đúng verdict; 2 lượt cùng seed.

| Lời giải | Mong đợi | Thực tế | Đạt | Chẩn đoán |
|---|---|---|---|---|
| reference | AC | AC | 10/10 | OK |
| missing-submit | Protocol Error | Protocol Error | 0/10 | RPC_MISSING |
| wrong-value | WA | WA | 0/10 | VALUE |

- GIẢ ĐỊNH: Khi bằng số nguyên âm, giữ thứ tự ban đầu; dùng nguyên âm a, e, i, o, u, không phân biệt hoa thường.
- Hướng dẫn setup dùng String[] trong mô tả, List<String> trong Java. Tên phương thức rút gọn ở phần ví dụ không thay cho chữ ký chính.

Không đối chiếu với máy chủ thi thật.
