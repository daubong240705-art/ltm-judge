# Giai đoạn 9 — Mở rộng RMI + Web Service (SOAP)

Đọc `AGENTS.md`, `docs/PLAN.md`, `docs/JUDGE_DESIGN.md`, `docs/PROBLEM_ANALYSIS.md`, `docs/TESTCASE_STRATEGY.md`,
`problems/_inventory.json` (69 đề `scope: later`: rmi-byte/character/data/object, ws-data/character/object),
`judge/README.md`, `judge/sandbox/README.md`. Harness TCP/UDP, sandbox, worker, ngân hàng đề v1 và web đã chạy.

## Nguồn tham khảo (chỉ đọc)
- Interface RMI gốc: `E:\GIT\INT1433_LAP_TRINH_MANG_HK20241\RMI\{ByteService,CharacterService,DataService,ObjectService}.java`
  và model `RMI/*.java` (Book, Product, Student, Employee, Order, Event, Ticket, …).
  CHÚ Ý bẫy: trong repo nguồn có `RMI/Object.java`, `RMI/Byte.java`, `RMI/Character.java`, `RMI/Data.java` là **bài giải**, KHÔNG phải model —
  chúng che `java.lang.Object` trong package `RMI`. Không chép chúng; interface phải dùng `java.lang.Object`.
- Client WS sinh từ WSDL thật của đề: `E:\GIT\INT1433_LAP_TRINH_MANG_HK20241\vn\medianews\*.java` (package `vn.medianews`,
  annotation `javax.jws`/`javax.xml.ws`, các class request/response, `ObjectFactory`, model `StudentY`, `ProductY`, …).
  Hướng dẫn setup WS của môn: `sources/raw/HƯỚNG DẪN SETUP WS - MỚI.txt` (URL dạng `http://<IP>:8080/JNPWS/<Service>?wsdl`).
- **JAX-WS RI 2.3.7 (namespace `javax.*`) đã được tải sẵn** vào `third_party/jaxws-ri/lib/*.jar` (có `wsimport`/`wsgen`
  trong `third_party/jaxws-ri/bin`). JDK 21 không có JAX-WS → dùng các jar này cho cả mock server lẫn biên dịch/chạy bài nộp.
  Thư mục này bị gitignore; thêm `scripts/fetch-jaxws.mjs` (hoặc bước trong Dockerfile) tải
  `https://repo1.maven.org/maven2/com/sun/xml/ws/jaxws-ri/2.3.7/jaxws-ri-2.3.7.zip` và kiểm SHA-1
  `6877dbe32b86c5c133884d9d323823d827ac183f` cho môi trường build Docker. Sandbox của bạn không có mạng: chỉ dùng bản đã có.

## Phần A — Phân tích (viết trước khi code)
Bổ sung vào `docs/PROBLEM_ANALYSIS.md` (mục mới "RMI & WS") và `docs/JUDGE_DESIGN.md`:
- Hợp đồng chính xác của từng service: binding name RMI (`RMIByteService`…), chữ ký hàm, kiểu dữ liệu; WS: tên service/port,
  namespace, tên operation, kiểu (`List<Integer>`, `List<String>`, `double`, object, list object), theo `vn.medianews`.
- Luồng chấm: RMI = registry 1099 + remote object trên IP thi (`java.rmi.server.hostname` = IP thi, cổng export cố định);
  WS = HTTP server `:8080/JNPWS/<Service>` phục vụ WSDL + SOAP bằng `javax.xml.ws.Endpoint` của JAX-WS RI.
  Server ghi lại lời gọi request/submit (thứ tự, tham số, studentCode;qCode) → event log + so sánh kết quả.
- Cách người dùng nộp bài: RMI = bài làm + interface/model trong package `RMI` (người dùng tự viết như lúc thi; starter code gợi ý);
  WS = bài làm dùng `vn.medianews.*` → web **cung cấp sẵn** client stub đã sinh (giống bước "Web Service Client" của NetBeans),
  người dùng không phải tự sinh.
- Verdict riêng: interface sai chữ ký / sai package / sai serialVersionUID; gọi submit thiếu/thừa/sai thứ tự; gọi sai service.

## Phần B — Cài đặt
1. Harness: thêm adapter `rmi` và `ws` (dùng chung DSL/flow theo kiểu "call" thay cho send/expect), classpath bổ sung JAX-WS cho WS.
2. Mock service generic: một server RMI và một server SOAP dùng chung cho mọi đề, dữ liệu và expected đến từ `ProblemSpec` của đề.
   WSDL/namespace/operation phải **tương thích với client `vn.medianews` trong repo nguồn** (client cũ biên dịch và gọi được không sửa).
3. Sandbox: Dockerfile thêm jar JAX-WS (tải lúc build + kiểm SHA-1), IP thi bind cổng 1099 và 8080; smoke test thêm 1 bài RMI + 1 bài WS.
4. Đề mẫu: 1 đề cho mỗi variant (rmi-byte, rmi-character, rmi-data, rmi-object, ws-data, ws-character, ws-object) — đủ metadata, flow,
   spec, lời giải chuẩn, ≥2 lời giải sai, test public/hidden; SelfTest/VerifyProblems chạy được cho chúng.
5. Nếu còn thời gian: mở rộng dần sang các đề RMI/WS còn lại theo lô, verify từng lô (như giai đoạn 5).

## Tiêu chí xong
- `java judge/tools/SelfTest.java` pass (cả TCP/UDP cũ lẫn 7 đề RMI/WS mới) — chạy thật, dán kết quả.
- Báo cáo nêu rõ bao nhiêu đề RMI/WS đã `verified`, phần nào CHƯA CHẠY (vd Docker smoke) và lý do.
- Cập nhật `docs/IMPLEMENTATION_CHECKLIST.md`, `judge/README.md`.

Báo cáo theo mẫu trong `AGENTS.md`.
