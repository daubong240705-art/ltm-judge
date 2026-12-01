# 05 · Kỹ thuật xử lý hay gặp

**Khi luyện trên LTM Judge:** Chạy mã Java bằng JDK 21 trên máy của bạn. Lấy địa chỉ **Exam Server**, cổng và **Mã câu hỏi** trên trang đề; dùng mã sinh viên đã lưu trong Hồ sơ. Xem dữ liệu và kết quả ở mục **Lịch sử giao tiếp** trên trang đề. Các đoạn Java bên dưới là khung minh hoạ; luôn ưu tiên giao thức và mẫu lớp trên đề đang luyện.

Các đoạn dưới đây dùng thư viện chuẩn: `import java.util.*;`.

## 1. Chuỗi ↔ mảng số

```java
// "1,3,9,19" -> int[]
String[] s = data.trim().split(",");          // cách nhau bằng khoảng trắng: split("\\s+")
int[] a = new int[s.length];
for (int i = 0; i < s.length; i++) a[i] = Integer.parseInt(s[i].trim());

// "1,3,9,19" -> List<Integer>
List<Integer> list = new ArrayList<>();
for (String x : data.trim().split(",")) list.add(Integer.parseInt(x.trim()));

// int[] / List -> "1,3,9,19"
String kq = "";
for (int i = 0; i < a.length; i++) {
    kq += a[i];
    if (i < a.length - 1) kq += ",";
}
// List<String> -> "a,b,c"
String kq2 = String.join(",", listString);
```

## 2. Max, min, tổng, trung bình

```java
int max = Integer.MIN_VALUE, min = Integer.MAX_VALUE, tong = 0;
for (int x : a) {
    max = Math.max(max, x);
    min = Math.min(min, x);
    tong += x;
}
double tb = (double) tong / a.length;          // ép double trước khi chia
String tb2 = String.format("%.2f", tb);       // làm tròn 2 chữ số

// Số lớn thứ hai (khác số lớn nhất)
int max1 = Integer.MIN_VALUE, max2 = Integer.MIN_VALUE;
for (int x : a) {
    if (x > max1) { max2 = max1; max1 = x; }
    else if (x > max2 && x < max1) max2 = x;
}
```

Tổng có thể vượt quá `int` (lớn hơn khoảng 2,1 tỉ) thì dùng `long`.

## 3. Sắp xếp

```java
Arrays.sort(a);                                        // int[] tăng dần
Collections.sort(list);                                // List tăng dần
list.sort(Collections.reverseOrder());                 // List giảm dần

// Chuỗi: theo độ dài tăng, bằng nhau thì theo alphabet
words.sort((x, y) -> {
    if (x.length() != y.length()) return x.length() - y.length();
    return x.compareTo(y);
});

// Object: theo giá giảm dần (double dùng Double.compare)
products.sort((p1, p2) -> Double.compare(p2.getPrice(), p1.getPrice()));
```

`sort` của Java là **ổn định**: hai phần tử bằng nhau giữ nguyên thứ tự ban đầu. Đề hay có câu "giữ nguyên thứ tự xuất hiện", và điều kiện này đã tự đúng.

## 4. Đếm tần suất

```java
// LinkedHashMap: giữ thứ tự xuất hiện lần đầu (đề hay yêu cầu)
Map<Character, Integer> dem = new LinkedHashMap<>();
for (char c : s.toCharArray()) dem.put(c, dem.getOrDefault(c, 0) + 1);

for (Map.Entry<Character, Integer> e : dem.entrySet()) {
    System.out.println(e.getKey() + ":" + e.getValue());
}
```

- `HashMap`: không có thứ tự · `LinkedHashMap`: theo thứ tự thêm vào · `TreeMap`: theo khóa tăng dần.
- Loại trùng, giữ thứ tự: `new LinkedHashSet<>(list)`.

## 5. Xử lý chuỗi

```java
String dao = new StringBuilder(s).reverse().toString();     // đảo chuỗi
String[] tu = s.trim().split("\\s+");                       // tách từ (nhiều dấu cách)

// Chuẩn hóa tên: "nGuyEn  vAn   a" -> "Nguyen Van A"
String ten = "";
for (String w : s.trim().toLowerCase().split("\\s+")) {
    ten += Character.toUpperCase(w.charAt(0)) + w.substring(1) + " ";
}
ten = ten.trim();

// Kiểm tra ký tự
Character.isLetter(c); Character.isDigit(c); Character.isLetterOrDigit(c);
Character.isUpperCase(c); Character.toUpperCase(c);

// Đếm nguyên âm
int cnt = 0;
for (char c : s.toCharArray()) if ("aeiouAEIOU".indexOf(c) >= 0) cnt++;

// Giữ lại chỉ chữ cái (bỏ số, ký tự đặc biệt)
String chu = s.replaceAll("[^a-zA-Z]", "");

// Caesar: dịch LÙI k (giải mã). Đổi -k thành +k nếu là mã hóa.
k %= 26;
String kq = "";
for (char c : s.toCharArray()) {
    if (Character.isUpperCase(c)) c = (char) ((c - 'A' - k + 26) % 26 + 'A');
    else if (Character.isLowerCase(c)) c = (char) ((c - 'a' - k + 26) % 26 + 'a');
    kq += c;
}
```

## 6. Số học

```java
// Số nguyên tố
static boolean isPrime(int n) {
    if (n < 2) return false;
    for (int i = 2; (long) i * i <= n; i++) if (n % i == 0) return false;
    return true;
}

// UCLN, BCNN
static long gcd(long a, long b) { return b == 0 ? a : gcd(b, a % b); }
long bcnn = a / gcd(a, b) * b;

// Tổng các chữ số
int t = 0; for (char c : s.toCharArray()) if (Character.isDigit(c)) t += c - '0';

// Đổi cơ số
Integer.toBinaryString(n);   // 10 -> "1010"
Integer.toOctalString(n);    // 10 -> "12"
Integer.toHexString(n);      // 255 -> "ff"   (in hoa: .toUpperCase())
Integer.parseInt("1010", 2); // "1010" (cơ số 2) -> 10
Integer.parseInt("ff", 16);  // -> 255
```

## 7. Ngày tháng dạng chuỗi

```java
// "25-12-2002" -> "12/25/2002" (đổi thứ tự ngày-tháng)
String[] d = s.split("-");
String kq = d[1] + "/" + d[0] + "/" + d[2];

// Thêm số 0 đằng trước: 5 -> "05"
String.format("%02d", 5);
```

## 8. byte[] (RMI ByteService)

```java
byte[] data = sv.requestData(MSV, QCODE);
// byte -> hex: {10, -1} -> "0aff"
String hex = "";
for (byte b : data) hex += String.format("%02x", b);
// byte có dấu (-128..127); muốn giá trị 0..255 thì dùng: b & 0xFF
// byte[] <-> String
String s = new String(data);
byte[] back = s.getBytes();
```

## 9. Mẹo tự kiểm tra trước khi gửi

- **Chạy tay ví dụ trong đề**: thay dữ liệu nhận được bằng chuỗi ví dụ, ví dụ `String data = "1,3,9,19,33,20";`, và kiểm tra kết quả có khớp đề không. Đúng rồi mới đổi lại thành đọc từ server.
- Luôn `System.out.println` dữ liệu nhận và kết quả gửi, để khi log báo Sai thì so được ngay.
