# 04 · Khung kết nối 4 dạng và các lỗi hay gặp

**Khi luyện trên LTM Judge:** Chạy mã Java bằng JDK 21 trên máy của bạn. Lấy địa chỉ **Exam Server**, cổng và **Mã câu hỏi** trên trang đề; dùng mã sinh viên đã lưu trong Hồ sơ. Xem dữ liệu và kết quả ở mục **Lịch sử giao tiếp** trên trang đề. Các đoạn Java bên dưới là khung minh hoạ; luôn ưu tiên giao thức và mẫu lớp trên đề đang luyện.

Dưới đây là các khung kết nối tham khảo. `IP` là giá trị **Exam Server** trên trang đề, không phải địa chỉ máy chủ của trường.

## Nhận dạng bài theo cổng

- 2206 — TCP: Byte: `InputStream / OutputStream`
- 2207 — TCP: Data: `DataInputStream / DataOutputStream` — UDP: Text: `requestId;dữ liệu`
- 2208 — TCP: Char: `BufferedReader / BufferedWriter` — UDP: Text: `requestId;dữ liệu`
- 2209 — TCP: Object: `ObjectOutputStream / ObjectInputStream` — UDP: Object: 8 byte requestId + object
- 1099 — TCP: RMI: `LocateRegistry.getRegistry(IP, 1099).lookup(...)`
- 8080 — TCP: WS: `new XxxService_Service().getXxxServicePort()`

## Bảng gửi mã: chỗ hay sai nhất

- TCP Byte — Gửi `MSV;qCode` bằng: `out.write("MSV;QCODE".getBytes()); out.flush();`
- TCP Data — Gửi `MSV;qCode` bằng: `out.writeUTF("MSV;QCODE"); out.flush();`
- TCP Char — Gửi `MSV;qCode` bằng: `out.write("MSV;QCODE"); out.newLine(); out.flush();` — Ghi chú: phải có `newLine()`
- TCP Object — Gửi `MSV;qCode` bằng: `out.writeObject("MSV;QCODE"); out.flush();` — Ghi chú: **writeObject**, không dùng writeUTF
- UDP — Gửi `MSV;qCode` bằng: gửi chuỗi `";MSV;QCODE"` — Ghi chú: **có `;` ở đầu**
- RMI / WS — Gửi `MSV;qCode` bằng: truyền `MSV, QCODE` vào tham số hàm

## Khung từng dạng

```java
// ===== TCP BYTE 2206 =====
Socket socket = new Socket(IP, 2206);
InputStream in = socket.getInputStream();
OutputStream out = socket.getOutputStream();
out.write("MSV;QCODE".getBytes()); out.flush();
byte[] buf = new byte[4096];
int n = in.read(buf);
String data = new String(buf, 0, n).trim();         // nhớ (buf, 0, n)
// ... xử lý ...
out.write(kq.getBytes()); out.flush();
socket.close();

// ===== TCP DATA 2207 =====
Socket socket = new Socket(IP, 2207);
DataInputStream in = new DataInputStream(socket.getInputStream());
DataOutputStream out = new DataOutputStream(socket.getOutputStream());
out.writeUTF("MSV;QCODE"); out.flush();
int a = in.readInt();  String s = in.readUTF();     // đúng thứ tự, đúng kiểu
out.writeInt(kq); out.flush();                      // writeUTF / writeDouble ...
socket.close();

// ===== TCP CHAR 2208 =====
Socket socket = new Socket(IP, 2208);
BufferedReader in = new BufferedReader(new InputStreamReader(socket.getInputStream()));
BufferedWriter out = new BufferedWriter(new OutputStreamWriter(socket.getOutputStream()));
out.write("MSV;QCODE"); out.newLine(); out.flush();
String s = in.readLine();
out.write(kq); out.newLine(); out.flush();
socket.close();

// ===== TCP OBJECT 2209 =====  (OUT trước, IN sau)
Socket socket = new Socket(IP, 2209);
ObjectOutputStream out = new ObjectOutputStream(socket.getOutputStream());
ObjectInputStream in = new ObjectInputStream(socket.getInputStream());
out.writeObject("MSV;QCODE"); out.flush();
Product p = (Product) in.readObject();
// ... sửa p ...
out.writeObject(p); out.flush();
socket.close();

// ===== UDP TEXT 2207/2208 =====
DatagramSocket ds = new DatagramSocket();
InetAddress ip = InetAddress.getByName(IP);
int port = 2207;
byte[] c = ";MSV;QCODE".getBytes();
ds.send(new DatagramPacket(c, c.length, ip, port));
DatagramPacket p = new DatagramPacket(new byte[65507], 65507);
ds.receive(p);
String[] a = new String(p.getData(), 0, p.getLength()).trim().split(";", 2);
String requestId = a[0], data = a[1];
byte[] kq = (requestId + ";" + ketQua).getBytes();
ds.send(new DatagramPacket(kq, kq.length, ip, port));
ds.close();

// ===== UDP OBJECT 2209 =====
// nhận:  8 byte đầu = requestId, phần sau = object
byte[] requestId = Arrays.copyOf(p.getData(), 8);
ObjectInputStream ois = new ObjectInputStream(
        new ByteArrayInputStream(p.getData(), 8, p.getLength() - 8));
Student st = (Student) ois.readObject();
// gửi:   requestId + object
ByteArrayOutputStream baos = new ByteArrayOutputStream();
baos.write(requestId);
ObjectOutputStream oos = new ObjectOutputStream(baos);
oos.writeObject(st); oos.flush();
byte[] send = baos.toByteArray();
ds.send(new DatagramPacket(send, send.length, ip, port));

// ===== RMI =====
Registry rg = LocateRegistry.getRegistry(IP, 1099);
DataService sv = (DataService) rg.lookup("RMIDataService");
Object data = sv.requestData(MSV, QCODE);
sv.submitData(MSV, QCODE, kq);

// ===== WS =====
// WSDL_URL lấy từ mục WSDL luyện thi trên trang đề.
DataService_Service service = new DataService_Service(java.net.URI.create(WSDL_URL).toURL());
DataService port = service.getDataServicePort();
List<Integer> a = port.getData(MSV, QCODE);
port.submitDataIntArray(MSV, QCODE, kq);
```

## Các lỗi hay gặp

### Lỗi làm **không có log** (server không nhận ra bài)

- Sai MSV (ví dụ thiếu chữ `N`: `B23DCC175`) hoặc dùng qCode của câu trước — Sửa: Lấy mã sinh viên từ Hồ sơ và mã câu hỏi từ trang đề
- Sai IP hoặc cổng — Sửa: Kiểm tra địa chỉ Exam Server và cổng trên trang đề
- TCP Object gửi mã bằng `writeUTF` — Sửa: Dùng `writeObject`
- UDP quên dấu `;` ở đầu mã — Sửa: Gửi `";MSV;QCODE"`
- TCP Char quên `newLine()` — Sửa: Server chờ hết dòng nên bị treo
- Model sai package, ví dụ `thiltm.TCP` — Sửa: Package phải ngang cấp, đúng tên
- Project tạo bằng Maven — Sửa: Nếu làm theo thao tác NetBeans trong hướng dẫn này, dùng **Java with Ant**

### Lỗi làm **log báo Sai**

- Vòng lặp parse bắt đầu từ 1 — Ví dụ: `for (i = 1; ...) a[i] = parseInt(s[i])` → mất số đầu, `a[0] = 0` — Sửa: Bắt đầu từ `i = 0`
- Khởi tạo max/min ngược — Ví dụ: `max = Integer.MAX_VALUE` → không bao giờ cập nhật — Sửa: Tìm max dùng `MIN_VALUE`, tìm min dùng `MAX_VALUE`
- Dùng `write` thay `writeInt` — Ví dụ: `out.write(a*b)` chỉ gửi 1 byte — Sửa: Nhận `readInt` thì gửi `writeInt`
- Quên `trim()` — Ví dụ: `" 12"` / `"12\n"` → `NumberFormatException` — Sửa: `s.trim()` trước khi `parseInt`
- `new String(buf)` không có độ dài — Ví dụ: Chuỗi dính hàng nghìn ký tự rỗng ở cuối — Sửa: `new String(buf, 0, n)`
- UDP quên requestId khi gửi lại — Ví dụ: Gửi mỗi `"15"` — Sửa: `requestId + ";" + kq`; với Object thì ghép 8 byte id lên đầu
- Sai định dạng kết quả — Ví dụ: Thừa dấu cách, sai dấu phân cách, `5.0` thay vì `5` — Sửa: So kỹ với ví dụ trong đề
- Vị trí đếm từ 0 hay từ 1 — Sửa: Thử với ví dụ của đề để biết

### Lỗi làm **treo / lỗi khi chạy**

- Tạo `ObjectInputStream` trước `ObjectOutputStream` — Sửa: OUT trước, IN sau
- Quên `flush()` — Sửa: Gửi gì cũng phải `flush()`
- Đọc sai thứ tự (đề gửi `int` rồi `String`, mình đọc `String` trước) — Sửa: Đọc đúng thứ tự trong đề
- Quên `close()` — Sửa: Đóng socket ở cuối bài (có bài phải đóng mới AC)
- `reference to Object/ArrayList is ambiguous` — Sửa: Không `import RMI.*;` / `vn.medianews.*;` cùng `java.util.*`
