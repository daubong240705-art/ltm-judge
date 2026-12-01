# Công cụ hỗ trợ

Nơi đặt các công cụ nhập đề và kiểm tra ngân hàng đề.

## Kiểm chứng ngân hàng đề

- `java judge/tools/VerifyProblems.java` build judge, kiểm tra các lời giải trên socket loopback và xuất `docs/VERIFY_REPORT.md`, `docs/verify/`, `problems/_bank.json`.
- Dùng `--only <id|variant>` để chạy một nhóm; `--repeat 2` là mặc định. Không chạy nhiều verifier cùng lúc vì các đề dùng chung cổng cố định.
- Chỉ chạy với lời giải tin cậy trong repo. Public có bản chụp ở `tests/public.json` từ seed 1433; harness tái tạo cùng dữ liệu từ seed. Hidden được tạo trong bộ nhớ và không xuất ra ngân hàng.
- `published` là đạt verify và không có issue mở trong metadata; `verified` vẫn có issue cần đối chiếu; `draft` chưa đủ điều kiện.
- Các script `create_phase5_*.py` là nguồn tái tạo bộ file; chỉ chạy khi cần tái tạo, vì chúng ghi đè file của đề. `enrich_phase5.py` bổ sung metadata và starter cho sáu đề mẫu.
- `python -B scripts/export_phase5_bank.py` tổng hợp trạng thái mới nhất từ từng báo cáo sau khi verify theo lô hoặc theo ID; script không chạy lại bộ chấm.
