# Giai đoạn 10c — Viết lại đề cho dễ đọc (`statementMarkdown`) — chạy song song

Bạn chạy trong git worktree riêng `E:\GIT\ltm-judge-p10c` (nhánh `phase-10c-wip`), song song với agent khác đang sửa
`judge/`, `web/`, `db/`, `docker-compose.yml`. **Chỉ được sửa** `problems/*/metadata.json` (thêm 1 trường) và tạo
`scripts/check_statements.py`. Không sửa gì khác. Đọc `AGENTS.md` (chú ý quy tắc 1, 3, 4, 9, 10).

## Mục tiêu
Mỗi đề `status: published` trong `problems/*/metadata.json` có thêm trường **`statementMarkdown`**: bản đề **dễ đọc, đủ chi tiết**
giống trang đề của hệ thống thi thật, viết lại từ đề gốc (`originalStatement` trong metadata và `sources/raw/*.txt` theo `sources`).

Mẫu trình bày (theo ảnh hệ thống thi thật):
```markdown
Một chương trình server cho phép kết nối qua giao thức TCP tại cổng 2208 (hỗ trợ thời gian giao tiếp tối đa cho mỗi yêu cầu là 5s).
Yêu cầu là xây dựng một chương trình client tương tác với server sử dụng các luồng ký tự (BufferedWriter/BufferedReader) theo kịch bản sau:

a. Gửi một chuỗi gồm mã sinh viên và mã câu hỏi với định dạng `studentCode;qCode`.

**Ví dụ:** `B15DCCN999;EC4F899B`

b. Nhận một chuỗi ngẫu nhiên là danh sách các tên miền từ server.

**Ví dụ:** `giHgWHwkLf0Rd0.io, I7jpjuRw13D.io, MdpIzhxDVtTFTF.edu, 4hXfJe9giAA.edu`

c. Tìm kiếm các tên miền `.edu` và gửi lên server.

**Ví dụ:** `MdpIzhxDVtTFTF.edu, 4hXfJe9giAA.edu`

d. Đóng kết nối và kết thúc chương trình.
```

## Quy tắc
- **Trung thành tuyệt đối với đề gốc**: giữ nguyên giao thức, cổng, loại luồng, thứ tự bước, định dạng dữ liệu, ví dụ, tên class/package,
  `serialVersionUID`, tên + kiểu thuộc tính, tên service/hàm RMI/WS. Chỉ sửa lỗi trích PDF (dấu bị tách: "giao th ức" → "giao thức",
  "đư ợc" → "được"), lỗi xuống dòng, ký tự rác, và trình bày lại cho rõ.
- **Không** đưa IP/địa chỉ server cụ thể (203.162.10.109, 172.188.19.218, …) vào nội dung: viết "server" / "Exam Server"
  (IP hiển thị ở chip riêng trên web). Giữ cổng.
- Không đưa mã câu hỏi gốc (qCode của tài liệu) vào nội dung — mỗi người dùng có qCode riêng. Ví dụ định dạng thì dùng như mẫu trên.
- Đề object/RMI/WS: liệt kê model class trong khối code Java (package, tên class, `implements Serializable`,
  `serialVersionUID`, các thuộc tính, constructor/getter/setter nếu đề yêu cầu). Đề RMI: liệt kê interface + binding name.
  Đề WS: tên service, URL WSDL dạng `http://<Exam Server>:8080/JNPWS/<Service>?wsdl`, tên hàm request/submit và kiểu dữ liệu.
- Nếu metadata có `assumptions` mà đề gốc mơ hồ: thêm **một dòng cuối** dạng `> Ghi chú: …` ngắn gọn, dễ hiểu (không dùng chữ "GIẢ ĐỊNH" viết hoa).
- Markdown đơn giản: đoạn văn, `**đậm**`, `` `code` ``, khối ```` ``` ````, danh sách. Không HTML, không bảng phức tạp.

## Kiểm tra
Viết và chạy `python scripts/check_statements.py`: với mọi đề published kiểm tra có `statementMarkdown`, có chứa đúng cổng của đề,
không chứa IP dạng `\d+\.\d+\.\d+\.\d+`, không chứa qCode gốc trong `qcodes`, không có HTML thô, không còn mẫu tách dấu phổ biến
(vd regex chữ cái + khoảng trắng + dấu thanh tiếng Việt đứng đầu từ như " ức", " ợc", " ể ", " ử ", " ỏi").
In bảng tổng kết. Đối chiếu tay ngẫu nhiên ≥5 đề với đề gốc và ghi kết quả trong báo cáo.

Báo cáo theo mẫu trong `AGENTS.md` (danh sách đề đã viết, kết quả script, các đề nghi ngờ cần người xem lại).
