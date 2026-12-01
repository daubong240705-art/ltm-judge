# Thiết kế bộ chấm Java 21

## Daemon phòng thi (giai đoạn 10a)

`java -jar judge/build/judge.jar exam-server --config <file|env>` đọc cấu hình, gọi `GET /api/internal/problems`, rồi đối chiếu cổng/variant với `Registry` và flow đóng gói. Không chạy client hoặc compiler. `EXAM_BIND` mặc định `0.0.0.0`; `EXAM_PUBLIC_HOST` dùng cho RMI stub và địa chỉ WSDL. Java 21 dùng thư viện chuẩn cho TCP/UDP/RMI/HTTP; SOAP dùng JAX-WS RI 2.3.7 giữ contract gốc.

- TCP nhận raw `MSV;qCode`, `writeUTF`, dòng hoặc String tuần tự hóa tùy cổng. `Wire` dùng lại framing và kiểm tra model gốc sau định danh. Cổng TCP 2206 tách raw với `writeUTF` theo byte đầu (độ dài định danh tối đa 73 byte). UDP nhận `;MSV;qCode`, dùng cùng cổng nguồn trả lời và đối chiếu request ID gốc.
- RMI lắng nghe registry 1099 và export cố định 1100; SOAP 8080 phục vụ `/JNPWS/<Service>?wsdl`. Luồng RPC ghép lời gọi theo service, MSV, qCode và IP do server quan sát, phân biệt bước request và submit theo DSL. Một lời gọi submit đến sau khi phiên hết hạn không khởi tạo phiên mới.
- Mỗi lượt hợp lệ sinh dữ liệu riêng bằng `ProblemSpec`. Kết quả có AC, WA, Protocol Error, Format Error, TLE, Connection Error, Judge Error. Phiên tối đa 5 giây, bước có thể ngắn hơn theo flow; lịch sử ghi dữ liệu gửi, mong đợi và nhận được với phần xem trước hữu hạn. Dữ liệu ngẫu nhiên này là dữ liệu luyện thi trực tiếp của lượt, không phải bộ test ẩn của CLI cũ.
- TCP/UDP Object từ chối proxy, descriptor sai và class không khớp model của đề. RMI lọc tham số theo service, chặn tải class từ xa, giới hạn byte và kết nối; registry từ chối object ngoài giao thức nội bộ của JDK. SOAP không dùng Java Serialization: chỉ nhận SOAP XML cho operation công bố, giới hạn byte, số element và chiều sâu, không cho DTD/entity ngoài hay `xsi:type`. Có giới hạn phiên đang mở theo IP/tổng và tối đa 30 lượt mỗi user/phút.
- Hàng đợi nền gửi lịch sử với UUID chống ghi trùng; ghi DB không nằm trong luồng socket. Tra định danh phải đồng bộ nhưng có giới hạn thời gian. Không ghi MSV, qCode hoặc stacktrace client vào log chẩn đoán máy chủ.

## Hợp đồng chạy CLI cục bộ (chỉ kiểm thử tin cậy)

CLI dự kiến: `java -jar judge.jar --submission-dir <dir> --problem-id <id> --problem-version <version> --mode <run|submit> --seed-file <file> --context-file <file> --bind <ip> --output <dir>/result.json`. Thư mục bài có manifest và danh sách file nguồn; context tin cậy chứa MSV, qCode chụp lúc nộp và cấu hình giới hạn. Đường dẫn seed thuộc vùng riêng của harness: `run` dùng fixture đã lưu từ seed công khai, `submit` chạy cả public và hidden với seed riêng được dẫn xuất từ `HIDDEN_TEST_SEED`. Không đưa seed ẩn vào tham số dòng lệnh, biến môi trường của tiến trình bài nộp, hay kết quả. `--bind 127.0.0.1` dành cho kiểm thử Windows với bài tin cậy; prod bind IP loopback đã cấu hình cho đề. CLI kiểm tra cấu hình trước khi khởi chạy bài.

Script build chỉ dùng `javac --release 21` và `jar`; parser JSON nhỏ dùng JDK, từ chối khóa trùng, dữ liệu dư, UTF-8 lỗi và tài liệu vượt giới hạn độ sâu/kích thước. Runner tự viết khởi động client Java bằng `ProcessBuilder`, kiểm tra verdict và event trên socket thật; không JUnit, Maven hay Gradle. Kiểm thử JSON Schema trong CI là độc lập với build/runtime của harness.

### Nguồn Java và cách khởi chạy

Kiểm tra manifest, tổng kích thước, phần mở rộng `.java`, đường dẫn tương đối chuẩn hóa, trùng tên (kể cả khác hoa thường), không symlink hay đường dẫn thoát workspace. Biên dịch cùng một lệnh `javac --release 21 -encoding UTF-8 -proc:none -d <classes> <sources...>` với classpath riêng, không đưa JAR harness vào classpath người dùng. Ví dụ `TCP/Product.java` chứa `package TCP;` và `Main.java` có thể ở default package hoặc `package practice;`; tên chạy tương ứng `Main` hoặc `practice.Main`. Không ghi đè model do người dùng nộp, không biên dịch nhầm model từ đề khác.

Manifest cho phép chọn `mainClass` đầy đủ. Nếu thiếu, quét metadata `.class` đã biên dịch (không load class người dùng trong JVM tin cậy), chọn duy nhất lớp khai báo `public static void main(String[])` với chữ ký chuẩn; không có, có nhiều hoặc chọn sai thì CE kèm hướng dẫn chọn entrypoint. Mỗi test dùng một JVM mới, sau khi socket server sẵn sàng; compile một lần, kết thúc cả cây tiến trình trước test kế. Không dùng shell ghép chuỗi, đọc stdout/stderr song song, giới hạn lưu và tiếp tục drain sau ngưỡng. Stdout không phải kênh chấm.

### Mỗi đề một lớp

```java
interface ProblemSpec {
    TestData generate(java.util.Random random);
    ExpectedData expected(TestData input);
}
```

Registry Java tĩnh ánh xạ `(problemId, version)` sang factory `ProblemSpec`, flow, model và bảng checker/layout theo tên. `TestData` và `ExpectedData` là record chứa các binding có kiểu, bất biến (sao chép mảng), không có thao tác mạng. `generate` tạo input, `expected` tính oracle độc lập từ input; tránh clock, locale mặc định, random ngoài seed và thứ tự map không ổn định. Layout văn bản kiểm cấu trúc; checker tùy chỉnh từ registry chỉ so dữ liệu đã phân tích bằng kiểu tin cậy, không chạy biểu thức/script trong JSON.

JVM harness biên dịch model riêng theo tên đầy đủ, `serialVersionUID`, tên/kiểu trường trong `PROBLEM_ANALYSIS.md`; JVM client dùng model của chính bài nộp. Chỉ resolve lớp tin cậy đúng contract và lọc đầu vào theo allowlist, giới hạn frame, số đối tượng, độ sâu, tham chiếu, mảng; kiểm tra kiểu root và descriptor/trường, không nạp bytecode hoặc hook model của người nộp. Trường bắt buộc giữ nguyên cũng nằm trong expected. Chạy giải tuần tự với giới hạn và cách ly như mô tả ở `ARCHITECTURE.md`.

## DSL flow v1

`judge/schema/flow.schema.json` là JSON Schema Draft 2020-12. Mỗi flow có version, ID đề, variant, cổng gốc, timeout toàn phiên và danh sách bước đặt tên. `expectCode` luôn đầu tiên; `send` và `expect` quy chiếu theo phía server; `expectClose` chỉ ở cuối TCP, khi nguồn yêu cầu đóng. UDP không có đóng kết nối trên dây; kết thúc sau datagram đúng và kiểm tra tiến trình theo hợp đồng đề. Timeout mỗi bước bắt buộc; lấy deadline nhỏ nhất của bước, khối `repeat`, phiên và watchdog job (đồng hồ đơn điệu). Tính cả accept/handshake và ghi bị chặn; nếu socket không hỗ trợ timeout ghi, watchdog đóng socket để thoát. Không reset deadline khi nhận thêm byte.

| Variant | `expectCode` | Payload và framing |
|---|---|---|
| `tcp-byte` | `bytes` | `bytes` là `byte[]` hoặc văn bản UTF-8. `fixedBytes` đọc đúng số byte (literal hoặc ref); `delimiter` tiêu thụ dấu phân khung đã xác nhận; `eof` kết thúc chiều gửi, không chèn byte. `send` với `eof` gọi đóng nửa ghi, chỉ khi đề cho phép; `expect` với `eof` đọc đến FIN. Không dùng `available()` hoặc một lần `read()` làm biên. |
| `tcp-data` | `utf` | `utf` là Java modified UTF-8 với tiền tố 2 byte; `int`, `long`, `float`, `double` dùng Java Data stream big-endian (4, 8, 4, 8 byte). Không đổi `float` thành `double` trên dây. |
| `tcp-char` | `line` | `line` phát LF; nhận theo `lineEndings`, bỏ đúng terminator, không bỏ trắng khác. Dòng rỗng khác EOF; EOF không thay newline. |
| `tcp-object` | `object` (`String`) | Một cặp Object stream mỗi kết nối; tạo và flush header đầu ghi trước khi chờ header đầu đọc; payload phải là `model` khai báo. |
| `udp-text` | `udpText` | Một datagram mỗi bước; payload `requestId;body`, bỏ phần ID trước khi áp `layout`/so sánh. ID không bắt buộc dài 8 byte. |
| `udp-object` | `udpText` | Payload `udpObject`: đúng 8 byte ID rồi đến một stream serialization độc lập trên datagram, không dấu `;`. Kiểm tra đúng offset/length, peer và giới hạn kích thước; không dùng toàn bộ buffer. |

Flush sau từng `send` phù hợp codec. `expectClose` kiểm tra EOF sạch, không có byte thừa, không coi reset là EOF sạch; nếu `expect` đã tiêu thụ EOF thì dùng trạng thái đã ghi nhận. Không dùng thêm gói tin “xác nhận” trái với đề. Với UDP, `capture` lấy byte ID do generator cung cấp theo `key` và lưu vào trạng thái phiên ngay khi gửi; `echo` bắt buộc khớp từng byte, đúng peer. UDP identity giữ nguyên dấu `;` đầu chuỗi.

`value: {"ref":"key"}` lấy dữ liệu từ `TestData` ở `send`, từ `ExpectedData` ở `expect`; framing/count lấy từ input hoặc binding phiên tin cậy (`identityBytes` là độ dài định danh đã mã hóa). `repeat` nhận count literal hoặc ref, giới hạn 4096 lượt, không lồng; binding mảng trong thân lấy phần tử theo chỉ số lượt từ 0, binding scalar dùng lại. `format` chỉ để đọc; `layout` là tên bộ parse/validate có sẵn theo đề, giữ trường rỗng, số trường, phân cách lồng `; , :` hoặc dấu cách, dấu phẩy cuối, kiểu số và các ràng buộc như `DD/MM/YYYY` khi nguồn yêu cầu. Không mặc định trim, normalize Unicode, split bỏ trường rỗng hoặc sửa phân cách.

| Comparator | Quy tắc |
|---|---|
| `exact` | Byte/chuỗi/primitive đúng giá trị; model đúng root và khớp mọi trường đã khai báo. Không bỏ trắng hoặc bỏ thứ tự. |
| `trim` | Chỉ với chuỗi và đề cho phép, dùng `String.trim()` hai đầu, rồi so exact. |
| `int` | Số nguyên theo layout đề, có thể dùng `BigInteger` cho số dài; không chấp nhận `5.0`, không áp dung sai. |
| `{"mode":"double","eps":…}` | Số hữu hạn, sai số tuyệt đối `abs(actual-expected) <= eps`; định dạng và số chữ số vẫn thuộc layout nếu đề quy định. |
| `setUnordered` | So tập phần tử đã parse, không xét thứ tự; layout loại trùng nếu đề cấm trùng. Nếu số lần xuất hiện có ý nghĩa, không dùng chế độ này, dùng checker đa tập hoặc exact. |
| `{"mode":"custom","checker":"key"}` | Checker Java đăng ký cho đề; trả lỗi cấu trúc hoặc sai giá trị, không chạy mã từ metadata. |

Ngoài Schema, bộ nạp kiểm tra variant/codec, cổng theo inventory đã duyệt, tên bước duy nhất, `expectClose` đúng vị trí, hướng `eof` không còn ghi/đọc cùng chiều sau đó, ref tồn tại và đúng kiểu/cỡ (kiểm cả từng lượt), model/layout/checker đúng đề, `capture` trước `echo` cùng key và định dạng. Lỗi cấu hình là Judge Error trước khi chạy client. Fixture phải biểu diễn được mọi payload trong giới hạn frame; không bổ sung delimiter chỉ để dễ chấm.

## Sáu flow mẫu từ inventory

Các binding minh họa dưới đây do lớp đề cung cấp, không phải dữ liệu test ẩn. Giá trị `timeoutMs` từng bước là **GIẢ ĐỊNH** kỹ thuật cho fixture minh họa; khi verify phải đối chiếu nguồn và ngân sách phiên. UTF-8 cho văn bản thô/line/UDP khi đề không ghi charset cũng là **GIẢ ĐỊNH**. Ví dụ không chuyển đề sang Verified.

### TCP byte — `tcp-1604-luy-thua` (`nxMRj8z`)

**GIẢ ĐỊNH:** định danh có độ dài byte biết trước từ snapshot; server ghi đúng chuỗi `a|b` không thêm dấu; client gửi số rồi đóng như đề, nên server nhận kết quả đến EOF. `inputBytes` đếm byte đã mã hóa của `input`; policy này không chứng minh được biên phía client phòng thi. Kiểm chứng tương thích bằng fixture và client tham khảo trước khi phát hành.

```json
{"schemaVersion":1,"problemId":"tcp-1604-luy-thua","variant":"tcp-byte","port":1604,"timeoutMs":5000,"charset":"UTF-8","steps":[
  {"op":"expectCode","name":"identity","type":"bytes","framing":{"mode":"fixedBytes","length":{"ref":"identityBytes"}},"timeoutMs":5000},
  {"op":"send","name":"input","type":"bytes","value":{"ref":"input"},"format":"a|b","framing":{"mode":"fixedBytes","length":{"ref":"inputBytes"}},"timeoutMs":5000},
  {"op":"expect","name":"power","type":"bytes","value":{"ref":"power"},"compare":"int","framing":{"mode":"eof"},"timeoutMs":5000},
  {"op":"expectClose","name":"close","timeoutMs":5000}
]}
```

### TCP data — `tcp-1605-ucln-bcnn` (`i9VhkNb`)

```json
{"schemaVersion":1,"problemId":"tcp-1605-ucln-bcnn","variant":"tcp-data","port":1605,"timeoutMs":5000,"steps":[
  {"op":"expectCode","name":"identity","type":"utf","timeoutMs":5000},
  {"op":"send","name":"firstNumber","type":"int","value":{"ref":"a"},"timeoutMs":5000},
  {"op":"send","name":"secondNumber","type":"int","value":{"ref":"b"},"timeoutMs":5000},
  {"op":"expect","name":"gcd","type":"int","value":{"ref":"gcd"},"compare":"exact","timeoutMs":5000},
  {"op":"expect","name":"lcm","type":"int","value":{"ref":"lcm"},"compare":"exact","timeoutMs":5000},
  {"op":"expectClose","name":"close","timeoutMs":5000}
]}
```

### TCP char — `tcp-1606-loai-bo-nguyen-am` (`x8c45mq`)

```json
{"schemaVersion":1,"problemId":"tcp-1606-loai-bo-nguyen-am","variant":"tcp-char","port":1606,"timeoutMs":5000,"lineEndings":"lfOrCrLf","steps":[
  {"op":"expectCode","name":"identity","type":"line","timeoutMs":5000},
  {"op":"send","name":"input","type":"line","value":{"ref":"input"},"timeoutMs":5000},
  {"op":"expect","name":"result","type":"line","value":{"ref":"result"},"compare":"exact","timeoutMs":5000},
  {"op":"expectClose","name":"close","timeoutMs":5000}
]}
```

### TCP object — `tcp-2209-san-pham-khoi-phuc-ten-va-so-luong` (`PoFyczA9`)

```json
{"schemaVersion":1,"problemId":"tcp-2209-san-pham-khoi-phuc-ten-va-so-luong","variant":"tcp-object","port":2209,"timeoutMs":5000,"steps":[
  {"op":"expectCode","name":"identity","type":"object","timeoutMs":5000},
  {"op":"send","name":"product","type":"object","model":"TCP.Product917","value":{"ref":"product"},"timeoutMs":5000},
  {"op":"expect","name":"updatedProduct","type":"object","model":"TCP.Product917","value":{"ref":"updatedProduct"},"compare":"exact","timeoutMs":5000},
  {"op":"expectClose","name":"close","timeoutMs":5000}
]}
```

### UDP text — `udp-2207-gia-tri-nho-nhat-gia-tri-lon-nhat` (`uWKK8u3W`)

```json
{"schemaVersion":1,"problemId":"udp-2207-gia-tri-nho-nhat-gia-tri-lon-nhat","variant":"udp-text","port":2207,"timeoutMs":5000,"steps":[
  {"op":"expectCode","name":"identity","type":"udpText","timeoutMs":5000},
  {"op":"send","name":"payload","type":"udpText","value":{"ref":"numbersCsv"},"requestId":{"mode":"capture","key":"requestId","delimiter":";"},"layout":"csv50Ints","timeoutMs":5000},
  {"op":"expect","name":"result","type":"udpText","value":{"ref":"maxMinCsv"},"requestId":{"mode":"echo","key":"requestId","delimiter":";"},"layout":"csv2Ints","compare":"exact","timeoutMs":5000}
]}
```

### UDP object — `udp-2209-san-pham` (`kZqFKEDL`)

```json
{"schemaVersion":1,"problemId":"udp-2209-san-pham","variant":"udp-object","port":2209,"timeoutMs":5000,"steps":[
  {"op":"expectCode","name":"identity","type":"udpText","timeoutMs":5000},
  {"op":"send","name":"product","type":"udpObject","model":"UDP.Product","value":{"ref":"product"},"requestId":{"mode":"capture","key":"requestId","bytes":8},"timeoutMs":5000},
  {"op":"expect","name":"updatedProduct","type":"udpObject","model":"UDP.Product","value":{"ref":"updatedProduct"},"requestId":{"mode":"echo","key":"requestId","bytes":8},"compare":"exact","timeoutMs":5000}
]}
```

### Phủ các ngoại lệ trong phân tích

| Mã nguồn | Cách biểu diễn |
|---|---|
| `dCNDHojG`, `doW5fnkq`, `oNGj55wV` | Lần lượt `send int → send utf CSV → expect utf`, `send utf → send int`, `send utf → expect int → expect int`; `oNGj55wV` giữ cổng 807. |
| `PpWEQ6F0`, `1pKJUCce` | `send int n → repeat {ref:n}` với thân `send int` dùng binding mảng; sau đó lần lượt sáu `expect float`, hoặc `expect int/float/float` theo dự thảo phương sai, cổng 2206. |
| `i9VhkNb`, `1T6hNnZ`, `nkBwM6AE`, `0LTGyX4p` | Hai `send int`, sau đó 2/3/4 `expect int` theo đúng đề; riêng `0LTGyX4p` một `expect utf` có layout `octal;HEX` theo giả định giai đoạn 1. |
| `wWTzyRuY`, `TdOpiEAP`, `uQWRjN4f` | Hai `send line` cho đề đầu; hai `expect line` cho hai đề sau, giữ thứ tự và dòng rỗng. |
| `we3kcWxZ`, `CVkVQheX`, `ji3fQD3Q` | Layout giữ dấu `, ` hoặc dấu phẩy cuối; oracle sắp ổn định theo độ dài hoặc đảo/nén từng từ theo đề, `exact` kiểm cả định dạng và thứ tự. |
| `wAKCZwjj`, `J5SE2YXc`, `JQCO3izC`, `2sIjAYaU`, `iv00Hrq6` | `udpText` có `capture/echo`, layout nhiều trường sau ID theo từng chiều; `2sIjAYaU` dự thảo `a;b` → `sum,difference`, dùng số nguyên dài; không phát hành khi chưa chốt. |
| `aKZwZxWk`, `CvlqJmaa`, `lIQVug9S`, `78CCQ6xD`, `9UfU4Vky` | Layout lồng `word:index`, danh sách sau `:` giữ dấu phẩy cuối, cặp chuỗi nhị phân trong một trường; hai đề sau tách ID và áp layout/oracle riêng theo issue. |
| `XtWjagNp`, `ySsumsIE`, `QABGDFxd` | Model độc lập theo đề, `XtWjagNp` giữ cổng 809; oracle tùy đề quyết định trường giữ/đổi, các vấn đề hireDate và tên model/tên người cần xác nhận trước khi phát hành. |
| `PUh9Ki1`, `RnPqP3f7`, `HyHAk4P5`, `4XNRzWzl`, `TL9Pol9D`, `zmNHK0Y7`, `oQifsr90`, `j5ELZdmS` | Framing `bytes` độc lập hai chiều nếu dùng raw; quy tắc số lượng, hòa, chỉ số, ngưỡng và ví dụ mâu thuẫn thuộc generator/oracle hoặc checker riêng. Không lấy fixture mâu thuẫn làm chuẩn. |
| `tcp-1606-dao-nguoc-chuoi` | `line` bình thường; chỉ chạy fixture nội bộ bằng qCode của hệ thống, ghi rõ thiếu qCode gốc, không lấy `BdxyEqh` làm bí danh. |

## Định danh và phân loại kết quả

API chặn enqueue nếu chưa có MSV hợp lệ; sinh và lưu qCode ổn định theo `(userId, problemId)`, không lấy mã minh họa từ đề. MSV/qCode chuẩn hóa lúc nhập/cấp, không chứa `;` hay xuống dòng; so chính xác, phân biệt hoa thường, không trim ở giao thức. Phiên mới giữ snapshot MSV và qCode để đổi hồ sơ không làm đổi job đang chạy. TCP nhận `studentCode;qCode`, UDP nhận `;studentCode;qCode`; `expectCode` chỉ kiểm định danh, không lấy code để chọn đề hay để cấp quyền API.

| Verdict | Điều kiện đã quan sát |
|---|---|
| `AC` | Tất cả test áp dụng đúng, phiên kết thúc và client thoát sạch. |
| `WA` | Nhận đúng frame, đúng định dạng, nhưng sai giá trị/thứ tự theo oracle. |
| `CE` | `javac` báo lỗi nguồn hoặc không xác định được main hợp lệ; lỗi hạ tầng chạy compiler không phải CE. |
| `RE` | Client thoát lỗi hoặc exception xác định được trước khi hoàn thành, không có bằng chứng cụ thể hơn về giao thức/tài nguyên. |
| `TLE` | Client còn chạy và hết ngân sách tính toán/toàn phiên khi chưa có bằng chứng lỗi cụ thể hơn; hoặc chưa thoát sau khi trao đổi xong trong ngân sách. |
| `MLE` | Có tín hiệu giới hạn bộ nhớ quy cho tiến trình bài nộp, ví dụ sự kiện OOM theo scope đã kiểm chứng; không suy từ mã thoát 137. |
| `Connection Error` | Server đã listen nhưng không có peer trước hạn accept khi client vẫn chạy, hoặc có lỗi kết nối được xác nhận; không suy ra IP/cổng sai chỉ từ im lặng. |
| `Protocol Error` | Sai định danh, framing/codec, thứ tự có bằng chứng, model/UID, request ID hoặc đóng sai; hết hạn ở bước bắt buộc sau khi peer đã xác lập khi deadline riêng của bước thắng watchdog và chưa có lỗi tiến trình rõ hơn. |
| `Format Error` | Frame hợp lệ nhưng nội dung sai cấu trúc: số trường, phân cách, lexical số, dấu phẩy cuối hoặc miền định dạng. |
| `Judge Error` | Lỗi cấu hình/generator/oracle, bind thất bại, Docker/runner/I/O lỗi, thiếu kết quả tin cậy hoặc không quy được OOM shared cho bài nộp. |

Trong một test, lưu nguyên nhân đầu tiên có bằng chứng; lỗi do cleanup sau đó không ghi đè. Khi giám sát báo đồng thời trước khi xác lập nguyên nhân, ưu tiên lỗi hệ thống/OOM đã quy nguồn, rồi lỗi frame/layout xác định được, rồi lỗi thoát tiến trình, cuối cùng deadline; không đoán “quên flush” nếu chỉ quan sát chờ hết hạn. Kết quả tổng: Judge Error bất kỳ có ưu tiên và không tính điểm; CE ở cấp bài, không có test chạy; còn lại lấy test không AC đầu tiên theo thứ tự cố định (public trước hidden). Test không chạy không được ghi AC. Điểm là số AC chia số test áp dụng; `run` không cập nhật thành tích. Mã thoát CLI `0` nghĩa là đã ghi kết quả hợp lệ (không đồng nghĩa AC), exit khác `0` hoặc thiếu file hợp lệ → worker phân loại lỗi hạ tầng trừ khi có bằng chứng độc lập về tài nguyên/thời gian của client.

## `result.json` và Network Debugger

Ghi atomically vào đường dẫn riêng chỉ harness ghi, có giới hạn kích thước. Envelope gồm `schemaVersion`, `problemId`, `problemVersion`, `mode`, `verdict`, `elapsedMs`, `passed`, `total`, `diagnosticCode`, `compile` và `tests`. `compile` chứa `verdict`, `elapsedMs`, `stdout`, `stderr`, `stdoutTruncated`, `stderrTruncated`; test có `ordinal`, `visibility`, `verdict`, `elapsedMs`, `stdout`, `stderr`, hai cờ cắt, và `events`. CE có `tests: []`; không đưa seed hoặc đường dẫn host vào envelope. Worker kiểm schema/kích thước/identity của job rồi ghi DB theo thế hệ chấm.

Event public có `seq`, `elapsedMs` tương đối, `step`, `iteration` nếu repeat, `direction` (`C->S`, `S->C`, `system`), `type`, `status`, `diagnosticCode`, `valuePreview`, `expectedPreview` khi cần, `hexPreview`, `byteLength`, `truncated`. Hiển thị text đã escape, không HTML từ client; định danh luôn che cả giá trị lẫn hex, request ID có thể che đồng nhất giữa hai datagram. **GIẢ ĐỊNH:** trần 4 KiB mỗi stdout/stderr và 128 event mỗi test, 256 byte preview/event, thêm giới hạn envelope toàn job; UI báo khi bị cắt.

Cho hidden, `result.json` chỉ chứa verdict, ordinal, timing làm tròn và mã lỗi tổng quát; stdout/stderr, cờ cắt, event chi tiết, trường lặp/độ dài/hex, giá trị, expected và exception thô đều không xuất. UI chỉ dựng thông báo tổng quát theo verdict. Không có endpoint hay log admin để đọc payload ẩn. Worker tiếp tục lọc theo allowlist trước ghi DB để phòng lọt dữ liệu từ phiên bản runner cũ; lỗi hạ tầng dùng mã tương quan, không dump seed, output client hoặc nội dung file.

## Quy ước triển khai giai đoạn 3

- Sáu ví dụ DSL ở trên là minh họa của giai đoạn 2. Các đề thực thi được khóa trong registry phiên bản `1`, chọn từ inventory theo yêu cầu dùng cổng 2206–2209. Mỗi thư mục đề có `metadata.json`, `flow.json`, `spec/`, `model/` nếu có, `solutions/reference/` và `solutions/wrong/<tên>/` với `expected.json` cạnh mã Java. Flow đóng gói vào JAR; manifest liệt kê rõ nguồn Java của bài, kể cả model nếu cần.
- CLI không bắt buộc `--seed-file`: harness sinh lại fixture public từ seed cố định (không cần lưu payload sinh sẵn). File tùy chọn xác nhận seed công khai và thêm `nonce` để dẫn xuất seed ẩn theo job. Không truyền seed/file vào tham số hay môi trường JVM bài nộp. Xem `TESTCASE_STRATEGY.md`.
- **GIẢ ĐỊNH:** bài TCP byte `ZRFRsEcM` dùng tám số hai chữ số trong fixture địa phương, tức 23 byte CSV chưa thêm delimiter. Định danh đọc đúng độ dài byte đã biết; kết quả đọc đến FIN như bước đóng trong đề. Điều này cho phép client tham khảo đọc đủ dữ liệu trong self-test mà không dùng biên theo `read()`/`available()`; chưa xác nhận biên ở máy thi, không coi đây là quy tắc của đề gốc.
- **GIẢ ĐỊNH:** văn bản raw/line/UDP dùng UTF-8; nhận LF hoặc CRLF cho dòng ký tự. Các bước dùng ngân sách 2 giây (2,5 giây cho định danh), toàn phiên tối đa 5 giây, gồm thời gian khởi chạy JVM; mốc timeout CLI có thể siết thêm. UDP không có tín hiệu đóng trên dây. `WriteByte` chỉ gửi một byte kết quả để có bằng chứng thiếu frame: nếu bốn byte ghép lại thành một `int` sai, riêng frame đó có thể là WA.
- Dừng chấm khi gặp lỗi đầu tiên. Ca ẩn giữ trường `visibility` để nhận diện, timing làm tròn 100 ms và lỗi dùng `TEST_FAILED`; event công khai bỏ prefix ID của UDP, che toàn bộ wire preview khi ID không đáng tin. Chỉ so sánh thời gian theo deadline, không yêu cầu số đo thực thi trùng giữa hai lượt.
- Harness ngoài Docker dành cho bài tin cậy. Dọn tiến trình con bằng `ProcessHandle` theo khả năng hệ điều hành; không thay cgroups/Job Objects. Chưa gán `MLE` từ mã thoát hoặc nội dung stderr; phải có tín hiệu OOM quy được khi tích hợp sandbox. Phân tích Schema tổng quát trong CI cũng chưa thuộc launcher.
## Chấm lời gọi RMI và SOAP

DSL `call` khai báo service, operation nhận/nộp và binding từ `ProblemSpec`. RMI bind registry 1099 trên IP thi, đặt `java.rmi.server.hostname` thành IP thi và export remote object ở cổng cố định 1100. SOAP publish WSDL và SOAP trên HTTP 8080, dưới `/JNPWS/`, bằng `javax.xml.ws.Endpoint` của JAX-WS RI 2.3.7.

Ghi operation, thứ tự, định danh và kết quả đối chiếu trong phiên; không xuất định danh hay dữ liệu ca ẩn. Sai service/định danh, nộp thiếu/thừa/sai thứ tự là lỗi giao thức; giá trị nộp sai là `WA`. Sai package/chữ ký có thể xuất hiện khi tra cứu hoặc gọi RMI; sai `serialVersionUID` có thể xuất hiện khi giải tuần tự tại hai đầu. Không suy ra căn nguyên khi chỉ có một mã thoát chung từ JVM.

Dùng contract tin cậy phía chấm và lọc giải tuần tự RMI; không tải lớp của bài nộp vào JVM chấm. Classpath SOAP phía client chỉ chứa stub và thư viện công khai, không chứa harness hay dữ liệu ẩn.
