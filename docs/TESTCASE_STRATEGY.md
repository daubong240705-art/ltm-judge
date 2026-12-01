# Chiến lược ca kiểm thử giai đoạn 3

Mỗi đề phiên bản `1` có 4 ca công khai và 6 ca ẩn. Cùng `ProblemSpec` sinh cả hai nhóm; oracle tính từ đầu vào, độc lập với client tham khảo. Thứ tự ổn định: public trước, hidden sau. Mã nguồn không chứa payload test ẩn đã sinh.

- Public: `Random(1433)` cho mỗi đề. Dữ liệu sinh lại mỗi job thay vì lưu file payload.
- Hidden: dẫn xuất từ SHA-256 trên `HIDDEN_TEST_SEED`, ID đề, version và nonce tùy chọn; mỗi thành phần được đặt tiền tố độ dài. 8 byte đầu cấp seed cho `Random`. Đây là cơ chế tái lập fixture, không phải bộ sinh mật mã hay biện pháp cách ly.
- Generator chạy trong JVM tin cậy. Không xuất giá trị sinh, stdout/stderr hoặc event của ca ẩn; chỉ xuất ordinal, visibility, verdict, thời gian làm tròn và mã lỗi tổng quát. Public chỉ hiển thị tối đa 128 event và 4 KiB mỗi luồng đầu ra; không hiển thị định danh trong event.
- Fixture ưu tiên phát hiện lỗi theo nguồn: phần tử nguyên tố đầu tiên, phép toán thứ tự cố định, chữ hoa/thường và ký tự lặp, phần thập phân của giá, số dài vượt phạm vi `int`, và request ID nhị phân đúng 8 byte. Giới hạn số lượng/miền khi nguồn chưa xác định là quy ước tạo dữ liệu, không phải ràng buộc mới của đề.
- Self-test chạy sáu lời giải chuẩn và 18 lời giải sai theo cổng gốc, lần lượt hai lần với seed tự kiểm thử. So sánh verdict/mã lỗi và kết quả public của lời giải chuẩn sau khi bỏ timing; kiểm tra 6 bản ghi ẩn mỗi lời giải chuẩn không có trường chi tiết. Seed tự kiểm thử không phải seed vận hành.
