# ltm-judge

**Trạng thái: đang xây dựng.**

`ltm-judge` là website luyện thi môn Lập trình mạng (INT1433) của PTIT. Người học sẽ có thể đọc đề, viết Java trên web và nộp bài để chấm. Bộ chấm sẽ dựng máy chủ giả lập TCP/UDP để chương trình kết nối và kiểm tra dữ liệu trao đổi.

Xem [kế hoạch phát triển](docs/PLAN.md) để biết phạm vi và tiêu chí kiểm tra từng giai đoạn.

| Giai đoạn | Nội dung | Trạng thái |
| --- | --- | --- |
| 0 | Khởi tạo | Đang làm |
| 1 | Phân tích đề | Chưa làm |
| 2 | Thiết kế | Chưa làm |
| 3 | Bộ chấm (Java) | Chưa làm |
| 4 | Sandbox và worker | Chưa làm |
| 5 | Ngân hàng đề TCP và UDP | Chưa làm |
| 6 | Website | Chưa làm |
| 7 | Ôn tập, thi thử và quản trị | Chưa làm |
| 8 | Triển khai máy chủ nhà | Chưa làm |
| 9 | RMI và dịch vụ web | Chưa làm |

Giai đoạn 0 chỉ có khung cấu hình. Dùng `docker compose --env-file .env.example config --quiet` để kiểm tra cấu hình mà không khởi động dịch vụ. Chưa thể dựng ảnh cho `web` và `worker` vì chưa có Dockerfile.
