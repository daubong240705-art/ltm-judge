# Phân tích đề INT1433

`problems/_inventory.json` giữ yêu cầu xử lý, thứ tự giao tiếp, ví dụ từ đề, vị trí nguồn và vấn đề cần kiểm tra. Ví dụ có lỗi vẫn được lưu để truy vết; không dùng làm kết quả chuẩn. Tất cả mục là `draft`; đường dẫn lời giải là chứng cứ tham khảo, không phải chứng nhận AC. Các mốc cổng lấy từ đề, kể cả khi mã Java dùng cổng khác. Không dùng các qCode xuất hiện trong chuỗi minh họa đăng nhập làm bí danh.

## Biến thể và adapter v1

| Biến thể | Giao tiếp và dữ liệu | Yêu cầu đối với adapter |
|---|---|---|
| `tcp-byte` | Client gửi `studentCode;qCode` dạng byte, server trả văn bản thô, client gửi văn bản kết quả. | Không thêm dòng mới, tiền tố UTF hay tự giả định EOF. TCP là luồng byte; phải cấu hình cách xác định biên từng chiều cho fixture đã xác minh. Không dùng `available()` hay kích thước của một lần đọc làm biên thông điệp. |
| `tcp-data` | Định danh `writeUTF`; sau đó từng giá trị theo thứ tự trong đề. | Java Data stream: `utf` là modified UTF-8 có tiền tố độ dài 2 byte; `int` và `float` là 4 byte big-endian. Ba kiểu này đủ cho các bài data đã kiểm kê; chừa `long` và `double` cho mở rộng, không tự thay kiểu trên dây. Kiểm tra giới hạn kích thước và float theo chính sách từng đề. |
| `tcp-char` | Định danh, đầu vào và đầu ra theo dòng; mỗi chiều có thể nhiều dòng. | Xử lý LF/CRLF theo chính sách adapter, flush sau khi gửi; dòng rỗng khác với EOF. `GIẢ ĐỊNH:` dùng UTF-8 cho fixture khi đề không quy định charset; không tự `trim()` nội dung. |
| `tcp-object` | Định danh là một đối tượng `String`, nhận model rồi gửi model đã sửa. | Dùng Java serialization, không dùng `writeUTF`; tạo và flush header đầu ghi trước khi chờ header đầu đọc để tránh chờ lẫn nhau. Kiểm tra đúng tên đầy đủ, UID và trường. Giai đoạn bộ chấm cần giới hạn kiểu, kích thước và tài nguyên khi đọc dữ liệu do bài nộp gửi. |
| `udp-text` | Datagrams riêng biệt: `;studentCode;qCode` → `requestId;...` → `requestId;...`. | Dùng đúng offset/số byte nhận, không đọc toàn bộ buffer. Giữ request ID y nguyên, không bắt buộc ID text dài 8 byte; cho phép nhiều trường và phân cách lồng; đừng làm mất trường rỗng hoặc dấu phẩy cuối. `GIẢ ĐỊNH:` dùng UTF-8 khi đề không quy định charset. |
| `udp-object` | Request định danh vẫn là text. Hai datagram dữ liệu là `requestId[8 byte]` ngay trước một đối tượng Java serialized. | Không có dấu `;` giữa ID và object; giữ nguyên 8 byte gốc, không cắt theo số ký tự. Một luồng serialization độc lập trên mỗi datagram; model và giới hạn giải tuần tự hóa tương tự TCP. |

## Ngoại lệ về luồng

- **TCP Data:** `dCNDHojG` nhận `int k` rồi một UTF CSV, trả một UTF; `doW5fnkq` nhận UTF rồi `int`; `oNGj55wV` nhận UTF rồi trả hai `int`. `PpWEQ6F0` nhận `int n` rồi `n` lượt `int`, trả sáu `float`. `1pKJUCce` dự thảo dùng `int n`, `n` lượt `int`, rồi kết quả `int`, `float`, `float`. `i9VhkNb`, `1T6hNnZ`, `nkBwM6AE` đều nhận hai `int`, nhưng lần lượt trả hai, ba và bốn `int` theo yêu cầu riêng.
- **TCP ký tự:** `wWTzyRuY` nhận hai dòng; `TdOpiEAP` và `uQWRjN4f` gửi hai dòng, không ghép bằng dấu chấm phẩy. `we3kcWxZ` xuất các từ cách nhau bằng dấu phẩy và khoảng trắng, giữ thứ tự ban đầu khi bằng độ dài. `CVkVQheX` cần giữ dấu phẩy cuối. `ji3fQD3Q` đảo từng từ rồi nén các đoạn lặp; không đảo thứ tự từ.
- **UDP text:** `wAKCZwjj`, `J5SE2YXc`, `JQCO3izC`, `2sIjAYaU`, `iv00Hrq6` đều có nhiều trường sau ID. `aKZwZxWk` mang danh sách `word:index` trong một trường; `CvlqJmaa` mang danh sách vị trí sau dấu hai chấm và giữ dấu phẩy cuối; `lIQVug9S` nhận hai chuỗi nhị phân trong cùng trường phân cách phẩy, trả một tổng thập phân.
- **Cổng độc lập adapter:** không suy ra codec từ số cổng. `tcp-data` xuất hiện ở 807, 1605, 2206 và 2207; `tcp-object` có 809 và 2209. WS kết hợp UDP không tính vào 59 đề v1.

## RMI và WS ngoài phạm vi v1

| Biến thể | Điểm vào | Kiểu và khác biệt |
|---|---|---|
| `rmi-byte` | `RMIByteService` · `requestData` / `submitData` | Hai đầu là `byte[]`; một số bài trả các byte ASCII của chuỗi (bát phân/hex), số khác trả byte thô (XOR, Base64 giải mã, RLE). |
| `rmi-character` | `RMICharacterService` · `requestCharacter` / `submitCharacter` | `String` hai đầu; JSON, mã hóa và dấu phân cách là nội dung chuỗi. |
| `rmi-data` | `RMIDataService` · `requestData` / `submitData` | Chữ ký `Object`; kiểu giá trị thực tùy đề, gồm `Integer`, `String`, `List<Integer>` và `List<List<Integer>>`. |
| `rmi-object` | `RMIObjectService` · `requestObject` / `submitObject` | Chữ ký `Serializable`; dùng đúng model `RMI`. |
| `ws-data` | `/JNPWS/DataService?wsdl` | `getData` hoặc `getDataDouble`; nhiều `submitData*` với kiểu khác nhau. Không nhầm `int[]` trong đề với `List<Integer>` của stub hiện có. |
| `ws-character` | `/JNPWS/CharacterService?wsdl` | `requestString`, `requestStringArray` hoặc `requestCharacter` tùy đề; kiểm tra kiểu mảng ký tự vì stub hiện có dùng danh sách số nguyên. |
| `ws-object` | `/JNPWS/ObjectService?wsdl`, riêng đề lai dùng `/ProductService/ProductS?wsdl` | Request/submit riêng theo model; list khác object đơn. Đề lai: `getProduct(studentCode)` → UDP 2208 gửi `id;code` và nhận mã giảm giá → `order(Product)`; không dùng định danh UDP kiểu đề độc lập. |

Các mục RMI dùng registry 1099 và đưa `studentCode`, `qCode` vào mỗi lời gọi. WS dùng 8080 và hai đối số này cho các dịch vụ JNPWS; đề lai chỉ nêu mã sinh viên cho thao tác lấy sản phẩm. Trong `flow` của RPC, `S->C/rpc-return` biểu diễn cả lời gọi request và giá trị trả về; `C->S/rpc-submit` biểu diễn lời gọi submit. `javaType` ghi kiểu của đề; không cam kết phản ánh mọi stub được sinh.

## Model xuất hiện trong đề

| Lớp | `serialVersionUID` | Thuộc tính |
|---|---|---|
| `TCP.Product917` | `917L` | `id:int`, `code:String`, `name:String`, `quantity:int` |
| `TCP.Customer918` | `918L` | `id:int`, `code:String`, `name:String`, `dayOfBirth:String`, `userName:String` |
| `TCP.Product` | `20231107L` | `id:int`, `name:String`, `price:double`, `discount:int` |
| `TCP.Student` | `20151107L` | `id:int`, `code:String`, `gpa:float`, `gpaLetter:String` |
| `TCP.Address` | `20180801L` | `id:int`, `code:String`, `addressLine:String`, `city:String`, `postalCode:String` |
| `UDP.Product` | `20161107L` | `id:String`, `code:String`, `name:String`, `quantity:int` |
| `UDP.Customer` | `20151107L` | `id:String`, `code:String`, `name:String`, `dayOfBirth:String`, `userName:String` |
| `UDP.Student` | `20171107L` | `id:String`, `code:String`, `name:String`, `email:String` |
| `UDP.Book` | `20251107L` | `id:String`, `title:String`, `author:String`, `isbn:String`, `publishDate:String` |
| `UDP.Employee` | `20261107L` | `id:String`, `name:String`, `salary:double`, `hireDate:String` |
| `RMI.Product` | `20151107L` | `id:String`, `code:String`, `importPrice:double`, `exportPrice:double` |
| `RMI.ProductX` | `20171107L` | `id:String`, `code:String`, `discountCode:String`, `discount:int` |
| `RMI.Book` | `20241123L` | `id:String`, `title:String`, `author:String`, `yearPublished:int`, `pageCount:int`, `code:String` |
| `RMI.BookX` | `20241124L` | `id:String`, `title:String`, `author:String`, `yearPublished:int`, `genre:String`, `code:String` |
| `RMI.Order` | `20241132L` | `id:String`, `customerCode:String`, `orderDate:String`, `shippingType:String`, `orderCode:String` |
| `RMI.Student` | `20241130L` | `id:String`, `name:String`, `enrollmentYear:int`, `code:String` |
| `RMI.Event` | `20241131L` | `id:String`, `eventName:String`, `eventDate:String`, `expectedAttendance:int`, `eventCode:String` |
| `RMI.Employee` | `20241119L` | `id:String`, `name:String`, `baseSalary:double`, `experienceYears:int`, `finalSalary:double` |
| `RMI.Ticket` | `20241133L` | `id:String`, `eventName:String`, `saleDate:String`, `ticketCode:String` |

Model SOAP bên dưới ghi theo mô tả đề, dùng package Java `vn.medianews` của stub JNPWS. Không áp dụng `serialVersionUID` làm hợp đồng trên dây; các trường ngày ghi `Date` trong đề có thể hiện thành `XMLGregorianCalendar` trong stub.

| Lớp | Thuộc tính |
|---|---|
| `vn.medianews.StudentY` | `studentId:String`, `name:String`, `subject:String`, `score:float` |
| `vn.medianews.Student` | `name:String`, `score:float` |
| `vn.medianews.ProductY` | `price:float`, `taxRate:float`, `discount:float`, `finalPrice:float` |
| `vn.medianews.EmployeeY` | `name:String`, `startDate:Date` |
| `vn.medianews.Employee` | `startDate:Date`, `endDate:Date`, `workingDays:int` |
| `vn.medianews.CustomerY` | `customerId:String`, `lastTransactionDate:Date` |
| `vn.medianews.Customer` | `customerId:String`, `location:String`, `purchaseCount:int`, `totalSpent:float` |
| `vn.medianews.OrderY` | `orderId:String`, `orderDate:Date`, `status:String`, `customerId:String` |
| `vn.medianews.Order` | `customerId:String`, `amount:float`, `status:String` |
| `vn.medianews.Project` | `projectId:String`, `projectName:String`, `completionPercentage:float`, `dueDate:Date` |
| `Product` của WS lai | Đề chỉ nêu `id`, `code` và thông tin cần để đặt hàng; chưa có kiểu/package/tên trường cho giá trị giảm giá. |

Không dùng `TCP.Laptop` hoặc `TCP.Customer` của repo tham khảo thay cho `Product917`/`Customer918`: dù trường tương tự, tên và UID khác.

## Trùng, gần trùng và dữ kiện cần xác nhận

**Gộp hai nhóm**, giữ tất cả nguồn và mã trong danh mục:

- `tmczgSLy` (KT 2 UDP, bài 3) và `NRVwBVvx` (UDP cuối kỳ bổ sung, bài 8): cùng UDP 2208, cùng chuẩn hóa chữ hoa đầu mỗi từ và cùng flow.
- `mDN1MFUJ` (WS cuối kỳ, đề 1 bài 2) và `x5TIDg1S` (ví dụ setup WS): cùng service, cùng operation và cùng sắp xếp ổn định theo số nguyên âm. Hướng dẫn ghi `String[]` trong mô tả nhưng ví dụ Java dùng `List<String>`.

**Giữ riêng** khi khác hợp đồng giao tiếp hoặc yêu cầu: lọc ký tự TCP/UDP bỏ số và trùng không giống bài TCP tách hai dòng, cũng không giống WS xóa rồi đảo; hiệu hai xâu TCP/UDP khác cách truyền; TCP sắp chẵn/lẻ sắp tăng từng nhóm, RMI Byte phân hoạch ổn định, WS xếp xen kẽ. Hai bài WS từ dài/ngắn nhất khác kiểu request (chuỗi hay danh sách). Các bài sản phẩm/khách hàng TCP, UDP, RMI và WS có ý nghĩa hoặc model khác nhau; hai bài WS khách hàng cũng dùng hai model/hai điều kiện lọc khác nhau. TCP UCLN/BCNN, tổng-hiệu-tích và phép toán cơ bản khác số lượng, thứ tự kết quả.

| Đề | Mâu thuẫn hoặc dữ kiện thiếu; quyết định dự thảo |
|---|---|
| `oNGj55wV`, `XtWjagNp`, `1pKJUCce` | Giữ cổng đề lần lượt 807, 809, 2206. Mã dùng 2207, 2209, 2207. Phương sai: `GIẢ ĐỊNH:` nhận số lượng trước, các số `int` và chia phương sai cho `n`, theo mã. |
| TCP 1606 Đảo ngược chuỗi | Không có qCode chính thức. `BdxyEqh` chỉ thấy trong client 1605 dùng UTF; chưa đủ chứng cứ coi là cùng đề. |
| `doW5fnkq`, `J5SE2YXc` | A → D là ví dụ mã hóa. TCP có đính chính dịch lùi; UDP gọi giải mã nhưng mã ở repo mang mã đề khác và dịch tiến. `GIẢ ĐỊNH:` dùng dịch lùi ASCII cho UDP. |
| `PUh9Ki1`, `RnPqP3f7`, `HyHAk4P5`, `PpWEQ6F0` | Mô tả hai số nhưng ví dụ bốn; dãy tăng ví dụ phải dài 5 thay vì 4; ví dụ xâu không lặp ngắn hơn ràng buộc; xác suất mặt 5 phải là 5/21. Giữ bản gốc trong ví dụ; không coi ví dụ mâu thuẫn là oracle. |
| `0LTGyX4p` | “Lần lượt” nhưng ví dụ và mã làm một chuỗi. `GIẢ ĐỊNH:` một UTF `octal;HEX`. |
| `2sIjAYaU` | Mô tả và ví dụ không nhất quán giữa `;` và `,`; ví dụ cũng ngắn hơn 100 chữ số. `GIẢ ĐỊNH:` nhận `requestId;a;b`, gửi `requestId;sum,difference` theo mã, cần xác nhận trước khi chấm. |
| `78CCQ6xD`, `9UfU4Vky` | Nguyên tố in `requestId;n, n`; mã đọc `requestId;n`. Từ điển ngược: ghi chú yêu cầu so không phân biệt hoa thường nhưng ví dụ xếp `The` cuối. `GIẢ ĐỊNH:` dùng một `n` khi có fixture xác nhận, ưu tiên ghi chú so không phân biệt hoa thường. |
| `ySsumsIE`, `QABGDFxd`, `JQCO3izC` | Employee không có năm sinh: `GIẢ ĐỊNH:` lấy năm hireDate theo mã. Sinh viên UDP gửi `Student`, không phải `Customer`; dự thảo viết hoa đầu từng từ. Hiệu hai xâu UDP: `GIẢ ĐỊNH:` theo bước c, không lọc bổ sung chỉ vì chú thích đầu bài. |
| Quy tắc biên và hòa | Các mục `4XNRzWzl`, `TdOpiEAP`, `TL9Pol9D`, `zmNHK0Y7`, `oQifsr90`, `CvlqJmaa`, `j5ELZdmS` chưa nhất quán hoặc chưa quy định hòa/chỉ số/điểm sát ngưỡng. `issues` nêu lựa chọn tạm; khi chưa xác nhận, tránh sinh ca hòa, không lặng lẽ áp quy tắc chung. |
| RMI để sau | `NMATI6Zw` ví dụ bỏ bộ Pytago không nguyên thủy; `Xidb0Thk` ví dụ không khớp XOR ASCII; `nCOdwcKJ` mơ hồ về độ dài title/số trang; `FKrGvwLM` ví dụ mã và kiểu id ở constructor mâu thuẫn; `juC3u7C6` có đính chính gửi `List<List<Integer>>`, không phải `String`. |
| WS để sau | `WpaUTFMu` loại phần tử K trước khi tính; `32He7sZg` ví dụ nhóm đếm sai; `YDcPHFgN` xoay đúng kích thước nên quay về ban đầu. Các bài lọc theo ngày cần chốt mốc, múi giờ và biên; bộ stub/WSDL cần được đối chiếu trước khi dựng adapter, nhất là đề lai. |

## DSL dự kiến

Dùng `flow` trong JSON như bản mô tả tuần tự, không phải mã thực thi. Gắn cấu hình transport ở cấp đề/test (`protocol`, `port`, `variant`, timeout, charset/framing khi cần), rồi giải thích từng bước theo `dir` và `type`. Giữ các trường `name`, `value`, `format`; `format` hiện là mô tả cho người đọc, không phải biểu thức thực thi.

| Nhu cầu | Biểu diễn đề xuất |
|---|---|
| Giá trị cố định/tham chiếu | Lấy `value` từ template hoặc `fixtureRef`; chỉ cho tham chiếu dữ liệu đã có, không đánh giá mã tùy ý. `identity` dùng `studentCode`, `qCode`; đề chưa có mã phải dùng mã nội bộ được đánh dấu rõ nếu cần chạy thử. |
| Nhiều giá trị có thứ tự | Mỗi primitive hoặc dòng là một bước riêng; `repeat` với `itemType` và `count` là số cố định hoặc tham chiếu (`{"ref":"n"}`). Áp giới hạn số lượt và deadline. |
| Biên bản tin | `line` dùng policy xuống dòng; `raw-text` cần framing khai báo riêng từng chiều (`fixedBytes`, delimiter xác nhận, hoặc half-close nếu hợp đồng cho phép). Không mặc định biên từ thời điểm hay kích thước lần đọc. |
| Payload văn bản | Lược đồ trường có delimiter ngoài (`;`) và delimiter bên trong (`,`, `:`, dấu cách), số trường, có/không có dấu phẩy cuối, kiểu số và miền giá trị; hỗ trợ dấu `;` mở đầu của UDP, trường rỗng, mảng dài tùy dữ liệu và DD/MM/YYYY dưới dạng văn bản. |
| ID tương quan | `requestId: capture/echo` liên kết hai datagram; văn bản tách theo delimiter, object tách đúng `requestIdBytes: 8`. Không biến đổi byte ID khi phản hồi. |
| Đối tượng | `object-string`, `object` và `datagram-object` là ba codec riêng. Ràng buộc `class` và model (`serialVersionUID`, tên/kiểu từng trường); oracle kiểm tra trường phải đổi và trường phải giữ nguyên. |
| So khớp và chẩn đoán | Kết quả kỳ vọng lấy từ fixture/generator; chọn so khớp exact text, số hoặc trường model theo đề, không tự bỏ khoảng trắng. `close` kết thúc phiên; log theo tên bước/chiều/kiểu và che dữ liệu test ẩn. |

Không có quy tắc tạo test ẩn, codec chạy thật hay bộ chấm trong giai đoạn này. Việc cần làm tiếp là xác minh các framing thô, cổng mâu thuẫn và fixture cho các issue trên; sau đó mới biến `flow` dự thảo thành hợp đồng có thể kiểm thử.
## RMI & WS

Registry RMI dùng cổng 1099. Mọi phương thức nhận hai `String` (mã sinh viên, mã đề), khai báo `RemoteException`; hàm nộp trả `void`.

| Binding | Interface (package `RMI`) | Nhận | Nộp |
| --- | --- | --- | --- |
| `RMIByteService` | `ByteService` | `requestData`: `byte[]` | `submitData(byte[])` |
| `RMICharacterService` | `CharacterService` | `requestCharacter`: `String` | `submitCharacter(String)` |
| `RMIDataService` | `DataService` | `requestData`: `java.lang.Object` | `submitData(java.lang.Object)` |
| `RMIObjectService` | `ObjectService` | `requestObject`: `Serializable` | `submitObject(Serializable)` |

Người học tự khai báo interface/model đúng package và `serialVersionUID` như lúc thi. Không chép các lớp bài giải `Object`, `Byte`, `Character` và `Data` làm model.

SOAP document/literal wrapped: namespace `http://medianews.vn/`, URL `http://<IP>:8080/JNPWS/<Service>?wsdl`. Tên port là tên service cộng hậu tố `Port`. Hai tham số đầu là `studentCode`, `qCode`; tham số nộp là `data` (Data/Character) hoặc `object` (Object). Client sinh sẵn trong package `vn.medianews` thay cho bước Web Service Client của NetBeans.

- `DataService`: `getData → List<Integer>`, `getDataDouble → double`; `submitDataInt(int)`, `submitDataString(String)`, `submitDataIntArray(List<Integer>)`, `submitDataStringArray(List<String>)`.
- `CharacterService`: `requestCharacter → List<Integer>`, `requestString → String`, `requestStringArray → List<String>`; `submitCharacterString(String)`, `submitCharacterCharArray(List<Integer>)`, `submitCharacterStringArray(List<String>)`.
- `ObjectService`: cặp `requestX`/`submitX` có kiểu `Employee` hoặc `ProductY` cho `X` tương ứng; `List<T>` cho `X=ListT` với `T` là `Order`, `OrderY`, `Customer`, `CustomerY`, `Student`, `StudentY`, `Project`, `EmployeeY`. Các chữ ký lấy từ SEI `vn.medianews`, không suy từ tên wrapper rời.
