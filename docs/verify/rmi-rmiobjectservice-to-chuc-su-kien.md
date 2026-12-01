# Tổ chức sự kiện

- Trạng thái: `published`
- Cổng: 1099

Chuẩn 10/10 (4 public, 6 hidden); 2 lời giải sai đúng verdict; 2 lượt cùng seed.

| Lời giải | Mong đợi | Thực tế | Đạt | Chẩn đoán |
|---|---|---|---|---|
| reference | AC | AC | 10/10 | OK |
| missing-submit | Protocol Error | Protocol Error | 0/10 | RPC_MISSING |
| unchanged-object | WA | WA | 0/10 | VALUE |

- GIẢ ĐỊNH: Dùng ký tự cuối của tên theo quy tắc và Java nguồn (sửa LCR1205 thành LCN1205); constructor dùng id kiểu String theo model Java.
- Constructor đề ghi id int, nhưng danh sách thuộc tính và Java ghi String; ví dụ LCR1205 cũng không khớp quy tắc đầu/cuối của Charity Run.

Không đối chiếu với máy chủ thi thật.
