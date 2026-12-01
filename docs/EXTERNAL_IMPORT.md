# Đối chiếu nguồn đề bên ngoài

193 bản ghi: 29 đề mới, 88 bản ghi trùng, 76 bản ghi bị loại.

Đối chiếu yêu cầu xử lý, cổng, định dạng và model. Mã JNP chỉ dùng để định vị nguồn; mã trong ví dụ không phải mã định danh đề.
Đề giống thuật toán nhưng khác cổng hoặc hợp đồng model không bị gộp. Với RMI không ghi cổng: dùng registry 1099 theo cấu hình dự án.
Khi nhập, các đề WS nguồn ngoài ghi cổng 2221 được giữ cổng gốc và để nháp. Cập nhật lượt 12b `ws-data`: hai đề `ws-data-jnp-1411` và `ws-data-jnp-961` đã xuất bản, giữ WSDL `http://<Exam Server>:2221/DataService?wsdl`. Exam Server lấy cổng từ catalog. Các dòng trong bảng ghi lại quyết định tại thời điểm nhập.

Cập nhật lượt 12b `ws-character`: `ws-character-jnp-1422` và `ws-character-jnp-1428` đã xuất bản, giữ WSDL `http://<Exam Server>:2221/CharacterService?wsdl`. Mã câu hỏi lấy từ hai mục `WS_CHARACTER1` và `WS_CHARACTER2` trong nguồn `nvbangg-DBPTIT/README.md`.

| Tệp nguồn | Mục | Kết luận | ID ngân hàng | Ghi chú khi nhập |
|---|---|---|---|---|
| `dbpshit-client/master_jnp_questions_bank.json` | `JNP-1319` | Trùng | `rmi-rmibyteservice-phan-tu-xuat-hien-it-lan-nhat` |  |
| `dbpshit-client/master_jnp_questions_bank.json` | `JNP-1320` | Trùng | `rmi-rmibyteservice-phan-tu-xuat-hien-nhieu-lan-nhat` |  |
| `dbpshit-client/master_jnp_questions_bank.json` | `JNP-1335` | Trùng | `rmi-rmicharacterservice-ma-hoa-url` |  |
| `dbpshit-client/master_jnp_questions_bank.json` | `JNP-1337` | Trùng | `rmi-rmicharacterservice-chuyen-doi-thap-phan-la-ma` |  |
| `dbpshit-client/master_jnp_questions_bank.json` | `JNP-1411` | Mới | `ws-data-jnp-1411` | Cổng 2221 ngoài danh sách cổng Exam Server được phép mở. Gần `ws-dataservice-tong-cac-so-trong-mang` nhưng khác hợp đồng giao tiếp hoặc yêu cầu xử lý. |
| `dbpshit-client/master_jnp_questions_bank.json` | `JNP-1422` | Mới | `ws-character-jnp-1422` | Cổng 2221 ngoài danh sách cổng Exam Server được phép mở. Gần `ws-characterservice-xoay-vong-ky-tu` nhưng khác hợp đồng giao tiếp hoặc yêu cầu xử lý. |
| `dbpshit-client/master_jnp_questions_bank.json` | `JNP-1428` | Mới | `ws-character-jnp-1428` | Cổng 2221 ngoài danh sách cổng Exam Server được phép mở. Gần `ws-characterservice-nhom-cac-tu-theo-cung-so-nguyen-am` nhưng khác hợp đồng giao tiếp hoặc yêu cầu xử lý. |
| `dbpshit-client/master_jnp_questions_bank.json` | `JNP-1433` | Mới | `ws-object-jnp-1433` | Cổng 2221 ngoài danh sách cổng Exam Server được phép mở. Gần `ws-objectservice-bai-toan-quan-ly-nhan-vien` nhưng khác hợp đồng giao tiếp hoặc yêu cầu xử lý. |
| `dbpshit-client/master_jnp_questions_bank.json` | `JNP-1439` | Mới | `ws-object-jnp-1439` | Cổng 2221 ngoài danh sách cổng Exam Server được phép mở. Gần `ws-objectservice-bai-toan-quan-ly-khach-hang-theo-dia-diem` nhưng khác hợp đồng giao tiếp hoặc yêu cầu xử lý. |
| `dbpshit-client/master_jnp_questions_bank.json` | `JNP-1443` | Loại | `—` | Biến thể `TCP_GZIP` ngoài phạm vi. |
| `dbpshit-client/master_jnp_questions_bank.json` | `JNP-1444` | Loại | `—` | Biến thể `TCP_GZIP` ngoài phạm vi. |
| `dbpshit-client/master_jnp_questions_bank.json` | `JNP-1451` | Loại | `—` | Biến thể `TCP_NIO` ngoài phạm vi. |
| `dbpshit-client/master_jnp_questions_bank.json` | `JNP-1452` | Loại | `—` | Biến thể `TCP_NIO` ngoài phạm vi. |
| `dbpshit-client/master_jnp_questions_bank.json` | `JNP-1453` | Loại | `—` | Biến thể `TCP_NIO` ngoài phạm vi. |
| `dbpshit-client/master_jnp_questions_bank.json` | `JNP-1455` | Loại | `—` | Biến thể `TCP_NIO` ngoài phạm vi. |
| `dbpshit-client/master_jnp_questions_bank.json` | `Q1511` | Mới | `tcp-byte-jnp-1511` | Đã xuất bản ở giai đoạn 12b; mã tham chiếu lấy từ `userAlias`. |
| `dbpshit-client/master_jnp_questions_bank.json` | `Q1521` | Mới | `tcp-data-jnp-1521` | Chưa có bộ chấm được kiểm chứng qua Exam Server. |
| `dbpshit-client/master_jnp_questions_bank.json` | `Q1522` | Mới | `tcp-data-jnp-1522` | Chưa có bộ chấm được kiểm chứng qua Exam Server. |
| `dbpshit-client/master_jnp_questions_bank.json` | `Q1531` | Mới | `tcp-char-jnp-1531` | Chưa có bộ chấm được kiểm chứng qua Exam Server. |
| `dbpshit-client/master_jnp_questions_bank.json` | `Q1541` | Mới | `tcp-object-jnp-1541` | Chưa có bộ chấm được kiểm chứng qua Exam Server. |
| `dbpshit-client/master_jnp_questions_bank.json` | `Q1542` | Mới | `tcp-object-jnp-1542` | Chưa có bộ chấm được kiểm chứng qua Exam Server. |
| `dbpshit-client/master_jnp_questions_bank.json` | `Q1561` | Loại | `—` | Biến thể `TCP_NIO` ngoài phạm vi. |
| `dbpshit-client/master_jnp_questions_bank.json` | `Q1562` | Loại | `—` | Biến thể `TCP_NIO` ngoài phạm vi. |
| `dbpshit-client/master_jnp_questions_bank.json` | `Q1811` | Mới | `tcp-byte-jnp-1811` | Đã xuất bản ở giai đoạn 12b; mã tham chiếu lấy từ `userAlias`. |
| `dbpshit-client/master_jnp_questions_bank.json` | `Q1821` | Mới | `tcp-data-jnp-1821` | Chưa có bộ chấm được kiểm chứng qua Exam Server. |
| `dbpshit-client/master_jnp_questions_bank.json` | `Q1822` | Mới | `tcp-data-jnp-1822` | Chưa có bộ chấm được kiểm chứng qua Exam Server. |
| `dbpshit-client/master_jnp_questions_bank.json` | `Q1831` | Mới | `tcp-char-jnp-1831` | Chưa có bộ chấm được kiểm chứng qua Exam Server. |
| `dbpshit-client/master_jnp_questions_bank.json` | `Q1832` | Mới | `tcp-char-jnp-1832` | Chưa có bộ chấm được kiểm chứng qua Exam Server. |
| `dbpshit-client/master_jnp_questions_bank.json` | `Q1841` | Mới | `tcp-object-jnp-1841` | Chưa có bộ chấm được kiểm chứng qua Exam Server. |
| `dbpshit-client/master_jnp_questions_bank.json` | `Q1842` | Mới | `tcp-object-jnp-1842` | Chưa có bộ chấm được kiểm chứng qua Exam Server. |
| `dbpshit-client/master_jnp_questions_bank.json` | `Q1861` | Loại | `—` | Biến thể `TCP_NIO` ngoài phạm vi. |
| `dbpshit-client/master_jnp_questions_bank.json` | `Q1862` | Loại | `—` | Biến thể `TCP_NIO` ngoài phạm vi. |
| `dbpshit-client/master_jnp_questions_bank.json` | `Q1921` | Mới | `rmi-data-jnp-1921` | Đã xuất bản ở giai đoạn 12b; qCode lấy từ `RMI_DATA1`. |
| `dbpshit-client/master_jnp_questions_bank.json` | `Q1922` | Mới | `rmi-data-jnp-1922` | Chưa có bộ chấm được kiểm chứng qua Exam Server. |
| `dbpshit-client/master_jnp_questions_bank.json` | `Q1941` | Mới | `rmi-object-jnp-1941` | Chưa có bộ chấm được kiểm chứng qua Exam Server. |
| `dbpshit-client/master_jnp_questions_bank.json` | `Q2011` | Loại | `—` | Biến thể `REST_DATA` ngoài phạm vi. |
| `dbpshit-client/master_jnp_questions_bank.json` | `Q2021` | Loại | `—` | Biến thể `REST_CHARACTER` ngoài phạm vi. |
| `dbpshit-client/master_jnp_questions_bank.json` | `Q2032` | Loại | `—` | Biến thể `REST_OBJECT` ngoài phạm vi. |
| `dbpshit-client/master_jnp_questions_bank.json` | `Q2072` | Loại | `—` | Biến thể `REST_METHOD` ngoài phạm vi. |
| `dbpshit-client/master_jnp_questions_bank.json` | `Q2082` | Loại | `—` | Biến thể `REST_HEADER` ngoài phạm vi. |
| `dbpshit-client/master_jnp_questions_bank.json` | `Q2112` | Loại | `—` | Biến thể `GRPC_DATA` ngoài phạm vi. |
| `dbpshit-client/master_jnp_questions_bank.json` | `Q2113` | Loại | `—` | Biến thể `GRPC_DATA` ngoài phạm vi. |
| `dbpshit-client/master_jnp_questions_bank.json` | `Q2121` | Loại | `—` | Biến thể `GRPC_CHARACTER` ngoài phạm vi. |
| `dbpshit-client/master_jnp_questions_bank.json` | `Q2122` | Loại | `—` | Biến thể `GRPC_CHARACTER` ngoài phạm vi. |
| `dbpshit-client/master_jnp_questions_bank.json` | `Q2131` | Loại | `—` | Biến thể `GRPC_OBJECT` ngoài phạm vi. |
| `dbpshit-client/master_jnp_questions_bank.json` | `Q2133` | Loại | `—` | Biến thể `GRPC_OBJECT` ngoài phạm vi. |
| `dbpshit-client/master_jnp_questions_bank.json` | `Q2142` | Loại | `—` | Biến thể `REST_DATA` ngoài phạm vi. |
| `dbpshit-client/master_jnp_questions_bank.json` | `Q2151` | Loại | `—` | Biến thể `REST_CHARACTER` ngoài phạm vi. |
| `dbpshit-client/master_jnp_questions_bank.json` | `Q2162` | Loại | `—` | Biến thể `REST_OBJECT` ngoài phạm vi. |
| `dbpshit-client/master_jnp_questions_bank.json` | `Q2172` | Loại | `—` | Biến thể `REST_METHOD` ngoài phạm vi. |
| `dbpshit-client/master_jnp_questions_bank.json` | `Q2184` | Loại | `—` | Biến thể `REST_HEADER` ngoài phạm vi. |
| `dbpshit-client/master_jnp_questions_bank.json` | `Q2193` | Loại | `—` | Biến thể `REST_PATH` ngoài phạm vi. |
| `dbpshit-client/master_jnp_questions_bank.json` | `Q2194` | Loại | `—` | Biến thể `REST_PATH` ngoài phạm vi. |
| `dbpshit-client/master_jnp_questions_bank.json` | `Q2213` | Loại | `—` | Biến thể `SOAP_DATA` ngoài phạm vi. |
| `dbpshit-client/master_jnp_questions_bank.json` | `Q2221` | Loại | `—` | Biến thể `SOAP_CHARACTER` ngoài phạm vi. |
| `dbpshit-client/master_jnp_questions_bank.json` | `Q2231` | Loại | `—` | Biến thể `SOAP_OBJECT` ngoài phạm vi. |
| `dbpshit-client/master_jnp_questions_bank.json` | `Q2241` | Loại | `—` | Biến thể `SOAP_DATA` ngoài phạm vi. |
| `dbpshit-client/master_jnp_questions_bank.json` | `Q2252` | Loại | `—` | Biến thể `SOAP_CHARACTER` ngoài phạm vi. |
| `dbpshit-client/master_jnp_questions_bank.json` | `Q2262` | Loại | `—` | Biến thể `SOAP_OBJECT` ngoài phạm vi. |
| `dbpshit-client/master_jnp_questions_bank.json` | `JNP-600` | Mới | `tcp-char-jnp-600` | Chưa có bộ chấm được kiểm chứng qua Exam Server. Gần `tcp-1606-ten-mien-dung` nhưng khác hợp đồng giao tiếp hoặc yêu cầu xử lý. |
| `dbpshit-client/master_jnp_questions_bank.json` | `JNP-700` | Mới | `tcp-byte-jnp-700` | Đã xuất bản ở giai đoạn 12b; mã tham chiếu lấy từ `userAlias`. Gần `tcp-1604-tong-cac-so` nhưng khác hợp đồng giao tiếp hoặc yêu cầu xử lý. |
| `dbpshit-client/master_jnp_questions_bank.json` | `JNP-701` | Trùng | `tcp-2206-khoang-cach-nho-nhat` |  |
| `dbpshit-client/master_jnp_questions_bank.json` | `JNP-702` | Trùng | `tcp-2206-lon-thu-hai` |  |
| `dbpshit-client/master_jnp_questions_bank.json` | `JNP-704` | Mới | `tcp-byte-jnp-704` | Đã xuất bản ở giai đoạn 12b; mã tham chiếu lấy từ `userAlias`. |
| `dbpshit-client/master_jnp_questions_bank.json` | `JNP-705` | Trùng | `tcp-2206-day-con-lien-tiep-khong-lap-dai-nhat` |  |
| `dbpshit-client/master_jnp_questions_bank.json` | `JNP-721` | Trùng | `tcp-2208-dem-so-lan-xuat-hien` |  |
| `dbpshit-client/master_jnp_questions_bank.json` | `JNP-800` | Mới | `tcp-data-jnp-800` | Chưa có bộ chấm được kiểm chứng qua Exam Server. |
| `dbpshit-client/master_jnp_questions_bank.json` | `JNP-802` | Trùng | `udp-2207-tim-so-con-thieu` |  |
| `dbpshit-client/master_jnp_questions_bank.json` | `JNP-803` | Trùng | `udp-2208-ky-tu-xuat-hien-nhieu-lan-nhat` |  |
| `dbpshit-client/master_jnp_questions_bank.json` | `JNP-914` | Trùng | `tcp-2207-ma-hoa-caesar` |  |
| `dbpshit-client/master_jnp_questions_bank.json` | `JNP-915` | Trùng | `tcp-2208-loc-ky-tu` |  |
| `dbpshit-client/master_jnp_questions_bank.json` | `JNP-917` | Mới | `tcp-object-jnp-917` | Chưa có bộ chấm được kiểm chứng qua Exam Server. Gần `tcp-2209-san-pham-khoi-phuc-ten-va-so-luong` nhưng khác hợp đồng giao tiếp hoặc yêu cầu xử lý. |
| `dbpshit-client/master_jnp_questions_bank.json` | `JNP-918` | Mới | `tcp-object-jnp-918` | Chưa có bộ chấm được kiểm chứng qua Exam Server. Gần `tcp-2209-khach-hang` nhưng khác hợp đồng giao tiếp hoặc yêu cầu xử lý. |
| `dbpshit-client/master_jnp_questions_bank.json` | `JNP-931` | Trùng | `udp-2207-gia-tri-nho-nhat-gia-tri-lon-nhat` |  |
| `dbpshit-client/master_jnp_questions_bank.json` | `JNP-932` | Trùng | `udp-2208-chuan-hoa-xau-ky-tu` |  |
| `dbpshit-client/master_jnp_questions_bank.json` | `JNP-933` | Trùng | `udp-2209-bai-toan-quan-ly-sinh-vien` |  |
| `dbpshit-client/master_jnp_questions_bank.json` | `JNP-938` | Trùng | `udp-2209-khach-hang` |  |
| `dbpshit-client/master_jnp_questions_bank.json` | `JNP-953` | Loại | `—` | Biến thể `MIXED` ngoài phạm vi. |
| `dbpshit-client/master_jnp_questions_bank.json` | `JNP-954` | Loại | `—` | Biến thể `MIXED` ngoài phạm vi. |
| `dbpshit-client/master_jnp_questions_bank.json` | `JNP-961` | Mới | `ws-data-jnp-961` | Cổng 2221 ngoài danh sách cổng Exam Server được phép mở. Gần `ws-dataservice-tim-so-lon-nhat` nhưng khác hợp đồng giao tiếp hoặc yêu cầu xử lý. |
| `dbpshit-client/master_jnp_questions_bank.json` | `JNP-981` | Trùng | `tcp-2207-tung-xuc-xac` |  |
| `dbpshit-client/master_jnp_questions_bank.json` | `JNP-983` | Trùng | `tcp-2209-san-pham-tinh-giam-gia-theo-gia` |  |
| `dbpshit-client/master_jnp_questions_bank.json` | `JNP-988` | Mới | `tcp-data-jnp-988` | Chưa có bộ chấm được kiểm chứng qua Exam Server. Gần `tcp-2206-phuong-sai` nhưng khác hợp đồng giao tiếp hoặc yêu cầu xử lý. |
| `dbpshit-client/master_jnp_questions_bank.json` | `JNP-989` | Trùng | `tcp-2208-tim-tu-dai-nhat` |  |
| `dbpshit-client/master_jnp_questions_bank.json` | `JNP-994` | Trùng | `tcp-2206-day-so-collatz` |  |
| `dbpshit-client/master_jnp_questions_bank.json` | `JNP-996` | Trùng | `tcp-2207-he-co-so-2-va-16` |  |
| `dbpshit-client/all_jnp_public_questions.json` | `JNP-600` | Trùng | `tcp-char-jnp-600` | Chưa có bộ chấm được kiểm chứng qua Exam Server. Gần `tcp-1606-ten-mien-dung` nhưng khác hợp đồng giao tiếp hoặc yêu cầu xử lý. |
| `dbpshit-client/all_jnp_public_questions.json` | `JNP-701` | Trùng | `tcp-2206-khoang-cach-nho-nhat` |  |
| `dbpshit-client/all_jnp_public_questions.json` | `JNP-702` | Trùng | `tcp-2206-lon-thu-hai` |  |
| `dbpshit-client/all_jnp_public_questions.json` | `JNP-721` | Trùng | `tcp-2208-dem-so-lan-xuat-hien` |  |
| `dbpshit-client/all_jnp_public_questions.json` | `JNP-800` | Trùng | `tcp-data-jnp-800` | Chưa có bộ chấm được kiểm chứng qua Exam Server. |
| `dbpshit-client/all_jnp_public_questions.json` | `JNP-802` | Trùng | `udp-2207-tim-so-con-thieu` |  |
| `dbpshit-client/all_jnp_public_questions.json` | `JNP-803` | Trùng | `udp-2208-ky-tu-xuat-hien-nhieu-lan-nhat` |  |
| `dbpshit-client/all_jnp_public_questions.json` | `JNP-914` | Trùng | `tcp-2207-ma-hoa-caesar` |  |
| `dbpshit-client/all_jnp_public_questions.json` | `JNP-917` | Trùng | `tcp-object-jnp-917` | Chưa có bộ chấm được kiểm chứng qua Exam Server. Gần `tcp-2209-san-pham-khoi-phuc-ten-va-so-luong` nhưng khác hợp đồng giao tiếp hoặc yêu cầu xử lý. |
| `dbpshit-client/all_jnp_public_questions.json` | `JNP-918` | Trùng | `tcp-object-jnp-918` | Chưa có bộ chấm được kiểm chứng qua Exam Server. Gần `tcp-2209-khach-hang` nhưng khác hợp đồng giao tiếp hoặc yêu cầu xử lý. |
| `dbpshit-client/all_jnp_public_questions.json` | `JNP-931` | Trùng | `udp-2207-gia-tri-nho-nhat-gia-tri-lon-nhat` |  |
| `dbpshit-client/all_jnp_public_questions.json` | `JNP-932` | Trùng | `udp-2208-chuan-hoa-xau-ky-tu` |  |
| `dbpshit-client/all_jnp_public_questions.json` | `JNP-933` | Trùng | `udp-2209-bai-toan-quan-ly-sinh-vien` |  |
| `dbpshit-client/all_jnp_public_questions.json` | `JNP-938` | Trùng | `udp-2209-khach-hang` |  |
| `dbpshit-client/all_jnp_public_questions.json` | `JNP-953` | Loại | `—` | Biến thể `MIXED` ngoài phạm vi. |
| `dbpshit-client/all_jnp_public_questions.json` | `JNP-954` | Loại | `—` | Biến thể `MIXED` ngoài phạm vi. |
| `dbpshit-client/all_jnp_public_questions.json` | `JNP-961` | Trùng | `ws-data-jnp-961` | Cổng 2221 ngoài danh sách cổng Exam Server được phép mở. Gần `ws-dataservice-tim-so-lon-nhat` nhưng khác hợp đồng giao tiếp hoặc yêu cầu xử lý. |
| `dbpshit-client/all_jnp_public_questions.json` | `JNP-1319` | Trùng | `rmi-rmibyteservice-phan-tu-xuat-hien-it-lan-nhat` |  |
| `dbpshit-client/all_jnp_public_questions.json` | `JNP-1320` | Trùng | `rmi-rmibyteservice-phan-tu-xuat-hien-nhieu-lan-nhat` |  |
| `dbpshit-client/all_jnp_public_questions.json` | `JNP-1335` | Trùng | `rmi-rmicharacterservice-ma-hoa-url` |  |
| `dbpshit-client/all_jnp_public_questions.json` | `JNP-1337` | Trùng | `rmi-rmicharacterservice-chuyen-doi-thap-phan-la-ma` |  |
| `dbpshit-client/all_jnp_public_questions.json` | `JNP-1411` | Trùng | `ws-data-jnp-1411` | Cổng 2221 ngoài danh sách cổng Exam Server được phép mở. Gần `ws-dataservice-tong-cac-so-trong-mang` nhưng khác hợp đồng giao tiếp hoặc yêu cầu xử lý. |
| `dbpshit-client/all_jnp_public_questions.json` | `JNP-1422` | Trùng | `ws-character-jnp-1422` | Cổng 2221 ngoài danh sách cổng Exam Server được phép mở. Gần `ws-characterservice-xoay-vong-ky-tu` nhưng khác hợp đồng giao tiếp hoặc yêu cầu xử lý. |
| `dbpshit-client/all_jnp_public_questions.json` | `JNP-1428` | Trùng | `ws-character-jnp-1428` | Cổng 2221 ngoài danh sách cổng Exam Server được phép mở. Gần `ws-characterservice-nhom-cac-tu-theo-cung-so-nguyen-am` nhưng khác hợp đồng giao tiếp hoặc yêu cầu xử lý. |
| `dbpshit-client/all_jnp_public_questions.json` | `JNP-1433` | Trùng | `ws-object-jnp-1433` | Cổng 2221 ngoài danh sách cổng Exam Server được phép mở. Gần `ws-objectservice-bai-toan-quan-ly-nhan-vien` nhưng khác hợp đồng giao tiếp hoặc yêu cầu xử lý. |
| `dbpshit-client/all_jnp_public_questions.json` | `JNP-1439` | Trùng | `ws-object-jnp-1439` | Cổng 2221 ngoài danh sách cổng Exam Server được phép mở. Gần `ws-objectservice-bai-toan-quan-ly-khach-hang-theo-dia-diem` nhưng khác hợp đồng giao tiếp hoặc yêu cầu xử lý. |
| `dbpshit-client/all_jnp_public_questions.json` | `JNP-1443` | Loại | `—` | Biến thể `TCP_GZIP` ngoài phạm vi. |
| `dbpshit-client/all_jnp_public_questions.json` | `JNP-1444` | Loại | `—` | Biến thể `TCP_GZIP` ngoài phạm vi. |
| `dbpshit-client/all_jnp_public_questions.json` | `JNP-1451` | Loại | `—` | Biến thể `TCP_NIO` ngoài phạm vi. |
| `dbpshit-client/all_jnp_public_questions.json` | `JNP-1455` | Loại | `—` | Biến thể `TCP_NIO` ngoài phạm vi. |
| `dbpshit-client/all_jnp_public_questions.json` | `Q1921` | Trùng | `rmi-data-jnp-1921` | Đã xuất bản ở giai đoạn 12b; qCode lấy từ `RMI_DATA1`. |
| `dbpshit-client/all_jnp_public_questions.json` | `Q1922` | Trùng | `rmi-data-jnp-1922` | Chưa có bộ chấm được kiểm chứng qua Exam Server. |
| `dbpshit-client/all_jnp_public_questions.json` | `Q1941` | Trùng | `rmi-object-jnp-1941` | Chưa có bộ chấm được kiểm chứng qua Exam Server. |
| `dbpshit-client/all_jnp_public_questions.json` | `Q2011` | Loại | `—` | Biến thể `REST_DATA` ngoài phạm vi. |
| `dbpshit-client/all_jnp_public_questions.json` | `Q2021` | Loại | `—` | Biến thể `REST_CHARACTER` ngoài phạm vi. |
| `dbpshit-client/all_jnp_public_questions.json` | `Q2032` | Loại | `—` | Biến thể `REST_OBJECT` ngoài phạm vi. |
| `dbpshit-client/all_jnp_public_questions.json` | `Q2072` | Loại | `—` | Biến thể `REST_METHOD` ngoài phạm vi. |
| `dbpshit-client/all_jnp_public_questions.json` | `Q2082` | Loại | `—` | Biến thể `REST_HEADER` ngoài phạm vi. |
| `dbpshit-client/all_jnp_public_questions.json` | `Q2112` | Loại | `—` | Biến thể `GRPC_DATA` ngoài phạm vi. |
| `dbpshit-client/all_jnp_public_questions.json` | `Q2113` | Loại | `—` | Biến thể `GRPC_DATA` ngoài phạm vi. |
| `dbpshit-client/all_jnp_public_questions.json` | `Q2121` | Loại | `—` | Biến thể `GRPC_CHARACTER` ngoài phạm vi. |
| `dbpshit-client/all_jnp_public_questions.json` | `Q2122` | Loại | `—` | Biến thể `GRPC_CHARACTER` ngoài phạm vi. |
| `dbpshit-client/all_jnp_public_questions.json` | `Q2131` | Loại | `—` | Biến thể `GRPC_OBJECT` ngoài phạm vi. |
| `dbpshit-client/all_jnp_public_questions.json` | `Q2133` | Loại | `—` | Biến thể `GRPC_OBJECT` ngoài phạm vi. |
| `dbpshit-client/all_jnp_public_questions.json` | `Q2142` | Loại | `—` | Biến thể `REST_DATA` ngoài phạm vi. |
| `dbpshit-client/all_jnp_public_questions.json` | `Q2151` | Loại | `—` | Biến thể `REST_CHARACTER` ngoài phạm vi. |
| `dbpshit-client/all_jnp_public_questions.json` | `Q2162` | Loại | `—` | Biến thể `REST_OBJECT` ngoài phạm vi. |
| `dbpshit-client/all_jnp_public_questions.json` | `Q2172` | Loại | `—` | Biến thể `REST_METHOD` ngoài phạm vi. |
| `dbpshit-client/all_jnp_public_questions.json` | `Q2184` | Loại | `—` | Biến thể `REST_HEADER` ngoài phạm vi. |
| `dbpshit-client/all_jnp_public_questions.json` | `Q2193` | Loại | `—` | Biến thể `REST_PATH` ngoài phạm vi. |
| `dbpshit-client/all_jnp_public_questions.json` | `Q2194` | Loại | `—` | Biến thể `REST_PATH` ngoài phạm vi. |
| `dbpshit-client/all_jnp_public_questions.json` | `Q2213` | Loại | `—` | Biến thể `SOAP_DATA` ngoài phạm vi. |
| `dbpshit-client/all_jnp_public_questions.json` | `Q2221` | Loại | `—` | Biến thể `SOAP_CHARACTER` ngoài phạm vi. |
| `dbpshit-client/all_jnp_public_questions.json` | `Q2231` | Loại | `—` | Biến thể `SOAP_OBJECT` ngoài phạm vi. |
| `dbpshit-client/all_jnp_public_questions.json` | `Q2241` | Loại | `—` | Biến thể `SOAP_DATA` ngoài phạm vi. |
| `dbpshit-client/all_jnp_public_questions.json` | `Q2252` | Loại | `—` | Biến thể `SOAP_CHARACTER` ngoài phạm vi. |
| `dbpshit-client/all_jnp_public_questions.json` | `Q2262` | Loại | `—` | Biến thể `SOAP_OBJECT` ngoài phạm vi. |
| `nvbangg-DBPTIT/README.md` | `TCP_CHARACTER1` | Trùng | `tcp-char-jnp-600` | Chưa có bộ chấm được kiểm chứng qua Exam Server. Gần `tcp-1606-ten-mien-dung` nhưng khác hợp đồng giao tiếp hoặc yêu cầu xử lý. |
| `nvbangg-DBPTIT/README.md` | `TCP_BYTE_RAW1` | Trùng | `tcp-2206-khoang-cach-nho-nhat` |  |
| `nvbangg-DBPTIT/README.md` | `TCP_BYTE_RAW2` | Trùng | `tcp-2206-lon-thu-hai` |  |
| `nvbangg-DBPTIT/README.md` | `TCP_CHARACTER2` | Trùng | `tcp-2208-dem-so-lan-xuat-hien` |  |
| `nvbangg-DBPTIT/README.md` | `TCP_DATA1` | Trùng | `tcp-data-jnp-800` | Chưa có bộ chấm được kiểm chứng qua Exam Server. |
| `nvbangg-DBPTIT/README.md` | `UDP_DATA1` | Trùng | `udp-2207-tim-so-con-thieu` |  |
| `nvbangg-DBPTIT/README.md` | `UDP_STRING1` | Trùng | `udp-2208-ky-tu-xuat-hien-nhieu-lan-nhat` |  |
| `nvbangg-DBPTIT/README.md` | `TCP_DATA2` | Trùng | `tcp-2207-ma-hoa-caesar` |  |
| `nvbangg-DBPTIT/README.md` | `TCP_OBJECT1` | Trùng | `tcp-object-jnp-917` | Chưa có bộ chấm được kiểm chứng qua Exam Server. Gần `tcp-2209-san-pham-khoi-phuc-ten-va-so-luong` nhưng khác hợp đồng giao tiếp hoặc yêu cầu xử lý. |
| `nvbangg-DBPTIT/README.md` | `TCP_OBJECT2` | Trùng | `tcp-object-jnp-918` | Chưa có bộ chấm được kiểm chứng qua Exam Server. Gần `tcp-2209-khach-hang` nhưng khác hợp đồng giao tiếp hoặc yêu cầu xử lý. |
| `nvbangg-DBPTIT/README.md` | `UDP_DATA2` | Trùng | `udp-2207-gia-tri-nho-nhat-gia-tri-lon-nhat` |  |
| `nvbangg-DBPTIT/README.md` | `UDP_STRING2` | Trùng | `udp-2208-chuan-hoa-xau-ky-tu` |  |
| `nvbangg-DBPTIT/README.md` | `UDP_OBJECT1` | Trùng | `udp-2209-bai-toan-quan-ly-sinh-vien` |  |
| `nvbangg-DBPTIT/README.md` | `UDP_OBJECT2` | Trùng | `udp-2209-khach-hang` |  |
| `nvbangg-DBPTIT/README.md` | `WS_DATA1` | Trùng | `ws-data-jnp-961` | Cổng 2221 ngoài danh sách cổng Exam Server được phép mở. Gần `ws-dataservice-tim-so-lon-nhat` nhưng khác hợp đồng giao tiếp hoặc yêu cầu xử lý. |
| `nvbangg-DBPTIT/README.md` | `RMI_BYTE1` | Trùng | `rmi-rmibyteservice-phan-tu-xuat-hien-it-lan-nhat` |  |
| `nvbangg-DBPTIT/README.md` | `RMI_BYTE2` | Trùng | `rmi-rmibyteservice-phan-tu-xuat-hien-nhieu-lan-nhat` |  |
| `nvbangg-DBPTIT/README.md` | `RMI_CHARACTER1` | Trùng | `rmi-rmicharacterservice-ma-hoa-url` |  |
| `nvbangg-DBPTIT/README.md` | `RMI_CHARACTER2` | Trùng | `rmi-rmicharacterservice-chuyen-doi-thap-phan-la-ma` |  |
| `nvbangg-DBPTIT/README.md` | `WS_DATA2` | Trùng | `ws-data-jnp-1411` | Cổng 2221 ngoài danh sách cổng Exam Server được phép mở. Gần `ws-dataservice-tong-cac-so-trong-mang` nhưng khác hợp đồng giao tiếp hoặc yêu cầu xử lý. |
| `nvbangg-DBPTIT/README.md` | `WS_CHARACTER1` | Trùng | `ws-character-jnp-1422` | Cổng 2221 ngoài danh sách cổng Exam Server được phép mở. Gần `ws-characterservice-xoay-vong-ky-tu` nhưng khác hợp đồng giao tiếp hoặc yêu cầu xử lý. |
| `nvbangg-DBPTIT/README.md` | `WS_CHARACTER2` | Trùng | `ws-character-jnp-1428` | Cổng 2221 ngoài danh sách cổng Exam Server được phép mở. Gần `ws-characterservice-nhom-cac-tu-theo-cung-so-nguyen-am` nhưng khác hợp đồng giao tiếp hoặc yêu cầu xử lý. |
| `nvbangg-DBPTIT/README.md` | `WS_OBJECT1` | Trùng | `ws-object-jnp-1433` | Cổng 2221 ngoài danh sách cổng Exam Server được phép mở. Gần `ws-objectservice-bai-toan-quan-ly-nhan-vien` nhưng khác hợp đồng giao tiếp hoặc yêu cầu xử lý. |
| `nvbangg-DBPTIT/README.md` | `WS_OBJECT2` | Trùng | `ws-object-jnp-1439` | Cổng 2221 ngoài danh sách cổng Exam Server được phép mở. Gần `ws-objectservice-bai-toan-quan-ly-khach-hang-theo-dia-diem` nhưng khác hợp đồng giao tiếp hoặc yêu cầu xử lý. |
| `nvbangg-DBPTIT/README.md` | `TCP_GZIP1` | Loại | `—` | Biến thể `TCP_GZIP` ngoài phạm vi. |
| `nvbangg-DBPTIT/README.md` | `TCP_GZIP2` | Loại | `—` | Biến thể `TCP_GZIP` ngoài phạm vi. |
| `nvbangg-DBPTIT/README.md` | `TCP_NIO1` | Loại | `—` | Biến thể `TCP_NIO` ngoài phạm vi. |
| `nvbangg-DBPTIT/README.md` | `TCP_NIO2` | Loại | `—` | Biến thể `TCP_NIO` ngoài phạm vi. |
| `nvbangg-DBPTIT/README.md` | `RMI_DATA1` | Trùng | `rmi-data-jnp-1921` | Đã xuất bản ở giai đoạn 12b; qCode lấy từ `RMI_DATA1`. |
| `nvbangg-DBPTIT/README.md` | `RMI_DATA2` | Trùng | `rmi-data-jnp-1922` | Chưa có bộ chấm được kiểm chứng qua Exam Server. |
| `nvbangg-DBPTIT/README.md` | `RMI_OBJECT1` | Trùng | `rmi-object-jnp-1941` | Chưa có bộ chấm được kiểm chứng qua Exam Server. |
| `nvbangg-DBPTIT/README.md` | `SOAP_DATA1` | Loại | `—` | Biến thể `SOAP_DATA` ngoài phạm vi. |
| `nvbangg-DBPTIT/README.md` | `SOAP_CHARACTER1` | Loại | `—` | Biến thể `SOAP_CHARACTER` ngoài phạm vi. |
| `nvbangg-DBPTIT/README.md` | `SOAP_OBJECT1` | Loại | `—` | Biến thể `SOAP_OBJECT` ngoài phạm vi. |
| `nvbangg-DBPTIT/README.md` | `SOAP_DATA2` | Loại | `—` | Biến thể `SOAP_DATA` ngoài phạm vi. |
| `nvbangg-DBPTIT/README.md` | `SOAP_CHARACTER2` | Loại | `—` | Biến thể `SOAP_CHARACTER` ngoài phạm vi. |
| `nvbangg-DBPTIT/README.md` | `SOAP_OBJECT2` | Loại | `—` | Biến thể `SOAP_OBJECT` ngoài phạm vi. |
| `manhvu-CODE/README.md` | `1. TCP - Byte Stream` | Trùng | `tcp-2206-day-so-collatz` |  |
| `manhvu-CODE/README.md` | `2. TCP - Character Stream` | Trùng | `tcp-2208-loc-ky-tu` |  |
| `manhvu-CODE/README.md` | `3. TCP - Data Stream` | Trùng | `tcp-2207-he-co-so-2-va-16` |  |
| `manhvu-CODE/README.md` | `4. TCP - Object Stream` | Trùng | `tcp-object-jnp-917` | Chưa có bộ chấm được kiểm chứng qua Exam Server. Gần `tcp-2209-san-pham-khoi-phuc-ten-va-so-luong` nhưng khác hợp đồng giao tiếp hoặc yêu cầu xử lý. |
| `manhvu-CODE/README.md` | `5. UDP - Data Type` | Trùng | `udp-2207-phan-tu-lon-nhat-cua-day-con` |  |
| `manhvu-CODE/README.md` | `6. UDP - String` | Trùng | `udp-2208-hieu-cua-hai-tap-ky-tu` |  |
| `manhvu-CODE/README.md` | `7. UDP - Object` | Trùng | `udp-2209-chuan-hoa-thong-tin-sach` |  |
| `manhvu-CODE/README.md` | `8. RMI - Byte` | Trùng | `rmi-rmibyteservice-ma-hoa-caesar-2` |  |
| `manhvu-CODE/README.md` | `9. RMI - Character` | Trùng | `rmi-rmicharacterservice-dem-so-lan-xuat-hien-2` |  |
| `manhvu-CODE/README.md` | `10. RMI - Object` | Trùng | `rmi-rmiobjectservice-san-pham-2` |  |
| `manhvu-CODE/README.md` | `11. WS - Character Service` | Trùng | `ws-characterservice-chuan-hoa-chuoi` |  |
| `manhvu-CODE/README.md` | `12. WS - Data Service` | Trùng | `ws-dataservice-chuyen-doi-thap-phan-sang-nhi-phan` |  |
| `manhvu-CODE/README.md` | `13. WS - Object Service` | Trùng | `ws-objectservice-bai-toan-quan-ly-nhan-vien` |  |
