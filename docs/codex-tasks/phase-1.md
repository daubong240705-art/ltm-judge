# Giai đoạn 1 — Phân tích TOÀN BỘ đề bài

Đọc `AGENTS.md` và `docs/PLAN.md` trước khi làm. Giai đoạn này **chỉ phân tích và viết tài liệu/dữ liệu**,
chưa viết bộ chấm hay website.

## Đầu vào
- `sources/raw/*.txt` — text trích từ 10 tài liệu (xem `sources/raw/INDEX.md`).
  `HƯỚNG DẪN SETUP WS - MỚI.txt` là hướng dẫn cài đặt, không phải đề (nhưng có 1 đề ví dụ WS — vẫn liệt kê).
- Khi text PDF bị vỡ dấu hoặc mơ hồ, đối chiếu file gốc trong
  `E:\GIT\INT1433_LAP_TRINH_MANG_HK20241\TÀI LIỆU MÔN HỌC\ĐỀ ÔN TẬP, KIỂM TRA\`.
- Lời giải tham khảo trong repo nguồn (`ThiTCP_2310/`, `UDP/`, `ThiThu/`, `ThiThuUDP/`, `TCP/`, `RMI/`, `WebService/`)
  dùng để **hiểu** cách giao tiếp/đề nào đã có lời giải — không coi là đúng tuyệt đối.
- Model gốc (package, `serialVersionUID`, thuộc tính): `TCP/*.java`, `UDP/*.java`, `RMI/*.java` trong repo nguồn và trong text đề.

## Yêu cầu quan trọng
- Đọc **từng tài liệu từ đầu đến cuối**, liệt kê **mọi** đề. Không lấy mẫu rồi suy ra.
- Một đề có thể xuất hiện ở nhiều tài liệu (trùng) → gộp thành một mục, ghi đủ các nguồn.
- Cùng tên nhưng khác yêu cầu → hai mục riêng, ghi chú khác nhau ở đâu.
- Phạm vi v1 là TCP + UDP: phân tích **chi tiết đầy đủ** cho TCP/UDP. RMI và WS vẫn phải **liệt kê đủ** (mã, tên, service, hàm request/submit, kiểu dữ liệu, yêu cầu xử lý) nhưng đánh dấu `scope: later`.

## Đầu ra

### 1. `problems/_inventory.json`
Mảng các đề, mỗi phần tử:
```json
{
  "id": "tcp-2207-dao-nguoc-doan-k",          // <proto>-<port|service>-<slug ascii>, duy nhất
  "title": "Đảo ngược đoạn dài k",
  "qcodes": ["dCNDHojG"],                      // mọi qCode thấy trong nguồn (có thể rỗng)
  "sources": [{"file": "ĐỀ THI TCP BỔ SUNG (Tính đến 24.10.2025).docx", "ref": "Acc 1 - Bài 2"}],
  "protocol": "TCP",                           // TCP | UDP | RMI | WS
  "variant": "tcp-data",                       // tcp-byte | tcp-data | tcp-char | tcp-object | udp-text | udp-object | rmi-byte | rmi-character | rmi-data | rmi-object | ws-data | ws-character | ws-object
  "port": 2207,                                // RMI: 1099, WS: 8080
  "service": null,                             // RMI binding / WS service khi có
  "model": null,                               // vd {"class":"TCP.Product","serialVersionUID":"20231107L","fields":[["id","String"],...]}
  "flow": [                                    // các bước giao tiếp theo đúng thứ tự đề
    {"dir": "C->S", "type": "utf", "value": "studentCode;qCode"},
    {"dir": "S->C", "type": "int", "name": "k"},
    {"dir": "S->C", "type": "utf", "name": "list", "format": "số nguyên cách nhau dấu phẩy"},
    {"dir": "C->S", "type": "utf", "name": "result", "format": "..."},
    {"dir": "close"}
  ],
  "task": "Mô tả ngắn yêu cầu xử lý",
  "examples": [{"input": "...", "output": "..."}],
  "knowledge": ["xử lý mảng", "đảo đoạn"],
  "difficulty": "easy|medium|hard",
  "has_reference_solution": "ThiTCP_2310/B21DCCN169_HE/DaoNguocDoanDaiK.java",   // hoặc null
  "issues": ["GIẢ ĐỊNH: ..."],                // thiếu dữ kiện / mâu thuẫn / mơ hồ
  "scope": "v1",                               // v1 (TCP/UDP) | later (RMI/WS)
  "status": "draft"
}
```

### 2. `docs/PROBLEM_INVENTORY.md`
- Bảng thống kê: số đề **theo từng tài liệu nguồn** (đếm thô trước khi gộp) và **sau khi gộp trùng**.
- Bảng số đề theo `variant`.
- Bảng toàn bộ đề: id · tên · variant · cổng · nguồn · có lời giải tham khảo? · số issue · scope · status.

### 3. `docs/PROBLEM_ANALYSIS.md`
- Đặc điểm từng nhóm variant: luồng giao tiếp chung, kiểu dữ liệu, chỗ dễ sai.
- Các khác biệt/ngoại lệ so với luồng chung (vd đề TCP Data gửi nhiều giá trị lần lượt, UDP text có nhiều trường sau requestId, đề có ví dụ mâu thuẫn như Caesar giải mã/mã hoá…).
- Danh sách **model class** xuất hiện (package, tên, serialVersionUID, thuộc tính, kiểu).
- Danh sách đề thiếu dữ kiện / mâu thuẫn / trùng, kèm giả định đề xuất.
- **Danh sách các loại adapter bộ chấm cần xây dựng** cho v1 và yêu cầu riêng của từng loại
  (vd tcp-data cần kiểu int/utf/double/long; udp-object cần 8 byte requestId; tcp-object cần các model nào).
- Đề xuất DSL mô tả `flow` đủ biểu diễn **mọi** đề v1 (nêu các trường hợp đặc biệt DSL phải hỗ trợ).

### 4. Script tái lập
`scripts/inventory_stats.py`: đọc `problems/_inventory.json`, in số đề theo nguồn/variant/scope và kiểm tra
id duy nhất, trường bắt buộc đủ. Chạy nó và dán kết quả vào báo cáo.

## Tiêu chí xong
- Mọi đề trong 10 tài liệu đều có mặt (kể cả RMI/WS với `scope: later`).
- `python scripts/inventory_stats.py` chạy được, không báo lỗi.
- Mỗi đề TCP/UDP có `flow` đầy đủ theo đúng thứ tự trong đề.

Báo cáo theo mẫu trong `AGENTS.md`, thêm: tổng số đề thô theo từng tài liệu và tổng sau gộp.
