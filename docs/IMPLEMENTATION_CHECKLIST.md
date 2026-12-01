# Danh sách kiểm tra triển khai

## Giai đoạn 3 — Bộ chấm Java

- [x] Build JDK 21 không dùng thư viện ngoài; đóng gói JAR bằng launcher.
- [x] DSL và sáu adapter trên TCP/UDP thật; kiểm định danh, định dạng, dữ liệu và vòng đời.
- [x] Compile nhiều file, phát hiện main từ bytecode, khởi chạy JVM riêng, giới hạn heap/thời gian và log.
- [x] Sáu đề mẫu từ inventory, mỗi đề có 4 ca public, 6 ca hidden, một lời giải chuẩn và ba lời giải sai.
- [x] Sinh test ẩn lúc chạy; kết quả ẩn không chứa payload, event hoặc log client.
- [x] `java judge/tools/SelfTest.java` trên Windows/JDK 21: 24/24 lời giải có verdict đúng, 60/60 ca của lời giải chuẩn mỗi lượt, hai lượt cùng seed.
- [ ] Kiểm chứng tương thích máy thi (đặc biệt biên TCP byte), chạy trên Linux và xác thực sandbox/cgroups trước khi phát hành.
