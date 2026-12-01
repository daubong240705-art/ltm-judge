# 03 · Tạo class model và interface RMI

**Khi luyện trên LTM Judge:** Chạy mã Java bằng JDK 21 trên máy của bạn. Lấy địa chỉ **Exam Server**, cổng và **Mã câu hỏi** trên trang đề; dùng mã sinh viên đã lưu trong Hồ sơ. Xem dữ liệu và kết quả ở mục **Lịch sử giao tiếp** trên trang đề. Các đoạn Java bên dưới là khung minh hoạ; luôn ưu tiên giao thức và mẫu lớp trên đề đang luyện.

Dùng cho: **TCP Object (2209)**, **UDP Object (2209)**, **RMI Object**. Bài WS không cần tự tạo, vì NetBeans đã sinh sẵn trong `vn.medianews`.

## 1. Bốn thứ PHẢI khớp với đề

Server gửi object dạng "đóng gói" (serialize). Máy bạn chỉ mở ra được khi class của bạn khớp hoàn toàn với class bên server:

- **Package** — Ví dụ đề ghi: `TCP.Product` → package `TCP` — Sai thì sao: `ClassNotFoundException`, không có log
- **Tên class** — Ví dụ đề ghi: `Product` — Sai thì sao: `ClassNotFoundException`
- **serialVersionUID** — Ví dụ đề ghi: `20231107L` — Sai thì sao: `InvalidClassException`
- **Tên + kiểu thuộc tính** — Ví dụ đề ghi: `private String name;` (phân biệt hoa/thường) — Sai thì sao: Thuộc tính sai tên sẽ bị bỏ qua → server chấm Sai

**Không bắt buộc:** thứ tự khai báo thuộc tính, constructor, toString. Getter/setter cũng không bắt buộc, nhưng nên có để dễ làm bài.

## 2. Mẫu class model

```java
package TCP;                       // đúng package đề cho (TCP / UDP / RMI)

import java.io.Serializable;

public class Product implements Serializable {
    private static final long serialVersionUID = 20231107L;   // chép đúng số trong đề

    private String id;
    private String name;
    private double price;
    private int discount;

    public Product() { }

    // Alt+Insert → Getter and Setter (chọn tất cả)
    // Alt+Insert → toString()
}
```

Các bước gõ nhanh:
1. Chuột phải package `TCP` → **New → Java Class** → `Product`.
2. Gõ `implements Serializable`, nhấn **Ctrl+Shift+I** để thêm import.
3. Gõ dòng `serialVersionUID` và các thuộc tính, **chép tên thuộc tính từ đề** để tránh gõ sai.
4. **Alt+Insert** → Getter and Setter → chọn tất cả. Sau đó **Alt+Insert** → toString.

Kiểu dữ liệu: đề ghi `int` thì dùng `int`, không dùng `Integer`. `double` khác `float`, `long` khác `int`.

## 3. Dùng model trong bài

```java
import TCP.Product;                                   // import đúng class

// TCP Object
Product p = (Product) in.readObject();                // ép kiểu
p.setName(p.getName().toUpperCase());                 // sửa bằng get/set
out.writeObject(p);
out.flush();

// UDP Object
Product p = (Product) ois.readObject();

// RMI Object (ObjectService trả về Serializable)
Product p = (Product) sv.requestObject(MSV, QCODE);
sv.submitObject(MSV, QCODE, p);
```

Thường là **sửa lại object vừa nhận rồi gửi lại**. Không tạo object mới, vì như vậy dễ mất thuộc tính.

## 4. Interface RMI

Tạo trong package `RMI` (chuột phải `RMI` → **New → Java Interface**). Chép **đúng tên interface, tên hàm, kiểu tham số** trong đề.

```java
package RMI;

import java.rmi.Remote;
import java.rmi.RemoteException;

public interface DataService extends Remote {
    public Object requestData(String studentCode, String qCode) throws RemoteException;
    public void submitData(String studentCode, String qCode, Object data) throws RemoteException;
}
```

Các interface thường gặp:

- `ByteService` — Tên trong registry: `RMIByteService` — Hàm nhận: `byte[] requestData(...)` — Hàm gửi: `submitData(..., byte[] data)`
- `CharacterService` — Tên trong registry: `RMICharacterService` — Hàm nhận: `String requestCharacter(...)` — Hàm gửi: `submitCharacter(..., String s)`
- `DataService` — Tên trong registry: `RMIDataService` — Hàm nhận: `Object requestData(...)` — Hàm gửi: `submitData(..., Object data)`
- `ObjectService` — Tên trong registry: `RMIObjectService` — Hàm nhận: `Serializable requestObject(...)` — Hàm gửi: `submitObject(..., Serializable o)`

Bảng chỉ để tham khảo. **Luôn chép theo đề**, vì đề có thể đổi tên.

Bài RMI Object: class model (ví dụ `RMI.Book`) cũng đặt trong package `RMI` và theo đủ quy tắc ở mục 1.

### Bẫy RMI

- **Không đặt tên class bài làm là `Object`, `Byte`, `Character`, `String`… trong package `RMI`.** Khi đó chữ `Object` trong interface sẽ bị hiểu thành `RMI.Object`, và hàm không còn khớp với server.
- **Không viết `import RMI.*;`.** Hãy import từng interface: `import RMI.DataService;`.
- `DataService.requestData` trả về `Object`, nên phải ép kiểu theo đề: `(String) data`, `(Integer) data`, `(int[]) data`, `(List<Integer>) data`… Không chắc thì in `data.getClass()` ra xem.

## 5. Class của WS (vn.medianews)

- Đã được NetBeans sinh sẵn, **không sửa**.
- Muốn biết có thuộc tính gì: **Ctrl+Click** vào tên class (ví dụ `StudentY`) để xem getter/setter.
- Danh sách nhận về là `List<StudentY>`. Muốn tạo list mới thì viết `new java.util.ArrayList<>()`, vì `vn.medianews` cũng có class tên `ArrayList` dễ bị nhầm.
