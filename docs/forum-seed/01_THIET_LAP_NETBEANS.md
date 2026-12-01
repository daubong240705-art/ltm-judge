# 01 · Thiết lập NetBeans trên máy thi

**Khi luyện trên LTM Judge:** Chạy mã Java bằng JDK 21 trên máy của bạn. Lấy địa chỉ **Exam Server**, cổng và **Mã câu hỏi** trên trang đề; dùng mã sinh viên đã lưu trong Hồ sơ. Xem dữ liệu và kết quả ở mục **Lịch sử giao tiếp** trên trang đề. Các đoạn Java bên dưới là khung minh hoạ; luôn ưu tiên giao thức và mẫu lớp trên đề đang luyện.

## 1. Tạo project

1. **File → New Project** (`Ctrl+Shift+N`).
2. Chọn **Java with Ant → Java Application** → Next.
   - **KHÔNG** chọn *Java with Maven*. Các thao tác NetBeans dưới đây được minh hoạ bằng project Ant.
3. Đặt tên project, ví dụ `ThiLTM`. Có thể bỏ chọn *Create Main Class*.
4. Finish.

Kiểm tra JDK: chuột phải project → **Properties → Libraries → Java Platform**. Phòng máy thường chỉ có **JDK đời cao** (11/17/21), không có JDK 1.8, nên ở nhà cũng nên luyện bằng JDK cao.

## 2. Tạo package đúng quy cách (quan trọng)

Bài Object chỉ chạy được khi class model nằm trong **đúng package mà đề ghi**, ví dụ `TCP.Student` thì class phải ở package `TCP`.

Cách tạo: chuột phải **Source Packages** → **New → Java Package** → gõ `TCP`. Làm tương tự với `UDP`, `RMI`.

```
ThiLTM
└── Source Packages
    ├── TCP            ✅ đúng: ngang cấp, tên đúng
    ├── UDP            ✅
    ├── RMI            ✅
    ├── vn.medianews   ✅ (WS sinh ra)
    └── thiltm
        └── TCP        ❌ SAI: đây là package thiltm.TCP, không phải TCP
```

- Tên package phân biệt **hoa/thường**: `TCP` khác `tcp`.
- Nếu NetBeans tự tạo package `thiltm` thì để đó, nhưng không đặt model vào bên trong package này.
- File bài làm (có `main`) đặt ở package nào cũng được. Chỉ **class model** và **interface RMI** là bắt buộc đúng package.

## 3. Bật gợi ý code tự động (làm ngay khi vào phòng)

Mặc định NetBeans chỉ gợi ý sau dấu `.`. Bật cho gợi ý hiện ngay khi gõ chữ:

1. **Tools → Options → Editor → Code Completion**.
2. Ô **Language** chọn **Java**.
3. Tích **Auto Popup on Typing Any Java Identifier Part** (nếu có).
   Nếu bản NetBeans không có ô này: điền vào ô **Auto Popup Triggers for Java**:
   ```
   .abcdefghijklmnopqrstuvwxyzABCDEFGHIJKLMNOPQRSTUVWXYZ
   ```
4. OK.

Từ giờ gõ `Buff` sẽ hiện ngay `BufferedReader`, nhấn **Enter** là NetBeans tự thêm `import`.

## 4. Tạo file bài làm và chạy

- Chuột phải package → **New → Java Class** → đặt tên, ví dụ `Bai1`.
- Gõ `psvm` + **Tab** để sinh hàm `main`, rồi thêm `throws Exception`.
- Chạy file đang mở: **Shift+F6** (*Run File*). Không dùng F6 vì F6 chạy main class của project.
- Kết quả hiện ở cửa sổ **Output** (`Ctrl+4`). Muốn dừng chương trình bị treo thì bấm nút ô vuông đỏ bên trái Output.

## 5. Bài RMI: tạo interface

1. Chuột phải package `RMI` → **New → Java Interface** → đặt **đúng tên đề cho**, ví dụ `DataService`.
2. Chép chữ ký hàm trong đề (xem mẫu ở chủ đề ghim **03 · Tạo class cho bài Object**).
3. Trong file bài làm: `import java.rmi.registry.*;` và `import RMI.DataService;`.

## 6. Bài WS (SOAP): tạo Web Service Client

1. Chuột phải **project** → **New → Web Service Client**.
   (Nếu menu không có thì chọn **New → Other… → Web Services → Web Service Client**.)
2. Chọn **WSDL URL**, dán link luyện thi trên trang đề, dạng:
   ```
   http://<EXAM_PUBLIC_HOST>:8080/JNPWS/CharacterService?wsdl
   ```
   Có 3 service: `DataService`, `CharacterService`, `ObjectService`. Mỗi service phải thêm một lần.
3. Ô *Package* để trống → **Finish**. NetBeans sinh code vào mục *Generated Sources (jax-ws)*, package `vn.medianews`.
4. **Kéo package `vn.medianews` thả vào *Source Packages*** (theo hướng dẫn chính thức của môn), để code bài làm import được.
5. Trong bài làm:
   ```java
   CharacterService_Service service = new CharacterService_Service(java.net.URI.create(WSDL_URL).toURL());
   CharacterService port = service.getCharacterServicePort();
   List<String> a = port.requestStringArray(msv, qCode);
   ```
6. Gõ `port.` để NetBeans liệt kê **đúng tên hàm** request/submit. Không cần đoán.

Lưu ý: kiểu mảng bên WS là **`List<...>`**, không phải `int[]` hay `String[]`. Gửi lên cũng phải là `List`.

## 7. Nếu gặp sự cố

- Không có mục mới trong Lịch sử giao tiếp — Cách xử lý: Sai IP/port, sai MSV hoặc qCode, sai package model, hoặc gửi mã sai kiểu (xem chủ đề ghim **04 · Khung kết nối 4 dạng và các lỗi hay gặp**)
- Chạy mãi không dừng — Cách xử lý: Đang chờ đọc thứ server không gửi: sai thứ tự read/write, quên `flush()`, TCP Char quên `newLine()`
- `ClassNotFoundException` / `InvalidClassException` — Cách xử lý: Model sai package, sai tên class hoặc sai `serialVersionUID`
- `reference to ... is ambiguous` — Cách xử lý: Đang dùng `import RMI.*;` hoặc `import vn.medianews.*;` cùng `java.util.*` → import từng class
- Sửa code rồi mà vẫn chạy bản cũ — Cách xử lý: **Run → Clean and Build Project** (`Shift+F11`) rồi chạy lại
