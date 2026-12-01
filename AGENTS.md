# AGENTS.md — Quy tắc cho agent viết code (Codex)

## Dự án

`ltm-judge`: website luyện thi môn **Lập trình mạng** (PTIT, mã INT1433), kiểu Online Judge.
Người dùng đọc đề, viết Java trên web, nộp bài; bộ chấm dựng **server giả lập thật** (TCP/UDP)
để chương trình của người dùng kết nối tới, rồi chấm theo dữ liệu nhận được.
Nhiều người dùng (bạn bè), đăng ký tự do, chạy trên máy chủ nhà qua Cloudflare Tunnel.

Kế hoạch tổng thể: `docs/PLAN.md`. Nhiệm vụ của từng giai đoạn: `docs/codex-tasks/phase-N.md`.
Chỉ làm đúng phạm vi giai đoạn được giao; ghi việc phát sinh vào mục "Việc để giai đoạn sau" trong báo cáo.

## Nguồn dữ liệu (chỉ đọc)

- Text đề đã trích: `sources/raw/*.txt` (PDF trích bằng pypdf có thể bị tách dấu tiếng Việt, ví dụ "giao th ức" → đọc là "giao thức").
- Tài liệu gốc + lời giải tham khảo: `E:\GIT\INT1433_LAP_TRINH_MANG_HK20241\` (thư mục `TÀI LIỆU MÔN HỌC/ĐỀ ÔN TẬP, KIỂM TRA/`, `TCP/`, `UDP/`, `ThiTCP_2310/`, `ThiThu/`, `ThiThuUDP/`, `RMI/`, `WebService/`, `EXAM_CLIENT/ExamClient.java`, `HUONG_DAN_THI/`).
- Theme + linh thú (mascot): `E:\GIT\AI-SOFTWARE-FACTORY-6-AI-AGENT\apps\factory-ui\` (`src/styles/palette.css`, `src/assets/mascot/original/`, `src/components/mascot/`, `public/fonts/`).
- **KHÔNG ghi, KHÔNG sửa, KHÔNG commit** vào hai repo nguồn trên. Chỉ ghi trong `E:\GIT\ltm-judge`.

## Quy tắc bắt buộc

1. **Trung thực:** không được viết "đã test/đã chạy/đã xác minh" nếu chưa thực sự chạy lệnh và thấy kết quả. Lệnh nào không chạy được (thiếu mạng, sandbox chặn, thiếu Docker) thì ghi rõ "CHƯA CHẠY" kèm lý do.
2. **Không dữ liệu giả cho chức năng lõi:** không hard-code kết quả chấm, không mock thay cho giao tiếp mạng thật trong bộ chấm.
3. **Không bịa đề:** mọi đề, số liệu, cổng, định dạng phải lấy từ nguồn; chỗ nào phải giả định thì ghi rõ `GIẢ ĐỊNH:` và lý do.
4. **Không đổi bản chất đề:** giữ nguyên giao thức, cổng, thứ tự gửi/nhận, định dạng.
5. **Repo public:** không commit bí mật (`.env`, token, mật khẩu). Test ẩn KHÔNG được nằm trong repo dưới dạng dữ liệu cụ thể — chỉ có generator; dữ liệu test ẩn sinh lúc chạy từ `HIDDEN_TEST_SEED` (biến môi trường).
6. **Không commit, không push, không tạo tag** — người kiểm tra (Claude) sẽ làm sau khi duyệt.
7. **Không cài phụ thuộc toàn cục** và không sửa cấu hình hệ thống. Nếu cần mạng để cài package mà sandbox chặn, dừng phần đó và ghi vào báo cáo.
8. Mỗi giai đoạn có code phải có **ít nhất một lệnh kiểm thử chạy được** và ghi lệnh đó trong báo cáo.
9. **Không dừng lại để hỏi.** Bạn chạy ở chế độ không tương tác, không ai trả lời câu hỏi. Gặp điểm chưa rõ thì chọn
   phương án hợp lý nhất, ghi `GIẢ ĐỊNH:` và làm tiếp đến hết phạm vi giai đoạn.
10. Người kiểm tra có thể thêm/sửa file trong lúc bạn chạy (đặc biệt `docs/codex-tasks/*`, `AGENTS.md`, `.gitattributes`).
    Đó là thay đổi dự kiến: **bỏ qua**, không sửa/xoá chúng, không dừng vì chúng.

## Ngôn ngữ & phong cách

- Giao diện, tài liệu (`docs/*.md`), thông báo lỗi cho người dùng: **tiếng Việt có dấu**.
- Tên biến, hàm, file code, commit message: tiếng Anh.
- Code Java chạy trên JDK 21 (phòng thi dùng JDK đời cao). Code người dùng có thể ở default package hoặc package bất kỳ; class model của đề nằm trong package đúng tên đề (`TCP`, `UDP`, `RMI`).

## Báo cáo cuối mỗi giai đoạn

Tin nhắn cuối cùng của bạn (được lưu vào `.codex-out/phase-N.md`) phải gồm:
1. Danh sách file đã tạo/sửa.
2. Lệnh kiểm thử đã chạy + kết quả thật (copy output rút gọn).
3. Những gì CHƯA làm được / CHƯA CHẠY và lý do.
4. Các giả định đã đưa ra.
5. Việc để giai đoạn sau.
