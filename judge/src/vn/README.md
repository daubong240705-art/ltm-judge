# Client SOAP của đề thi

Các tệp `.java` trong `medianews/` là client đã sinh từ WSDL, lấy từ `vn/medianews/` của kho tài liệu INT1433. Giữ nguyên annotation, chữ ký, model JAXB và URL thi mặc định; không đưa các `.class` trong kho tài liệu vào đây.

`Build.java` đóng gói thư mục `vn/` đã biên dịch vào `ws/client.jar`, tách khỏi `judge.jar`. Khi kiểm thử cục bộ, dùng constructor `*_Service(URL)` để chọn WSDL trên loopback mà không sửa stub. Docker dùng IP thi trên loopback ảo nên hỗ trợ cả constructor mặc định.
