from create_phase5_tcp import *

def udp(slug, seed, solve, mutations, assumption=None):
    item=next(p for p in bank.values() if p['variant']=='udp-text' and p['id'].endswith('-'+slug))
    id=item['id']; port=item['port']; folder=root/id; klass=''.join(part.capitalize() for part in id.split('-'))
    send={'mode':'capture','key':'request','delimiter':';'}; echo={**send,'mode':'echo'}
    dump(folder/'flow.json',dict(schemaVersion=1,problemId=id,variant='udp-text',port=port,timeoutMs=5000,charset='UTF-8',steps=[step('expectCode','identity','udpText'),step('send','payload','udpText',value={'ref':'payload'},requestId=send),step('expect','result','udpText',value={'ref':'result'},requestId=echo,compare='exact')]))
    statement=original(item); assert statement,id
    meta={**item,'version':'1','originalStatement':statement,'statement':f'Giao tiếp UDP cổng {port} bằng UTF-8. Gửi `;studentCode;qCode`. Nhận `{item["flow"][1]["format"]}`. {item["task"]} Gửi `{item["flow"][2]["format"]}`.',
          'assumptions':['GIẢ ĐỊNH: '+assumption] if assumption else [],'hints':['Gửi datagram định danh có dấu chấm phẩy đầu.','Tách requestId ở dấu chấm phẩy đầu tiên.',item['task'],'Gắn lại requestId nguyên vẹn và gửi kết quả.'],'tests':{'public':4,'hidden':6}}
    dump(folder/'metadata.json',meta)
    code=f'    static String solve(String payload) {{\n{solve}\n    }}\n'
    helpers='''    static int[] numbers(String text) {
        return Arrays.stream(text.split(",")).map(String::trim).mapToInt(Integer::parseInt).toArray();
    }
    static String csv(int[] values) {
        return Arrays.stream(values).mapToObj(Integer::toString).collect(java.util.stream.Collectors.joining(","));
    }
'''
    put(folder/f'spec/{klass}.java',f'''package samples;

import judge.ProblemSpec;
import java.util.*;

public final class {klass} implements ProblemSpec {{
    public TestData generate(Random random) {{
{seed}
        return new TestData(Map.of("request", Long.toUnsignedString(random.nextLong(), 36), "payload", payload));
    }}
    public ExpectedData expected(TestData input) {{
        return new ExpectedData(Map.of("result", solve((String) input.bindings().get("payload"))));
    }}
{code}{helpers}}}
''')
    client=f'''import java.net.*;
import java.util.*;
import static java.nio.charset.StandardCharsets.UTF_8;

public class Main {{
    public static void main(String[] args) throws Exception {{
        String host = System.getenv().getOrDefault("SELFTEST_HOST", "127.0.0.1");
        String identity = System.getenv().getOrDefault("SELFTEST_ID", "studentCode;qCode");
        try (var socket = new DatagramSocket()) {{
            socket.connect(InetAddress.getByName(host), {port});
            byte[] login = (";" + identity).getBytes(UTF_8);
            socket.send(new DatagramPacket(login, login.length));
            var packet = new DatagramPacket(new byte[65507], 65507);
            socket.receive(packet);
            String response = new String(packet.getData(), packet.getOffset(), packet.getLength(), UTF_8);
            int separator = response.indexOf(';');
            byte[] reply = (response.substring(0, separator + 1) + solve(response.substring(separator + 1))).getBytes(UTF_8);
            socket.send(new DatagramPacket(reply, reply.length));
        }}
    }}
'''
    put(folder/'solutions/reference/Main.java',client+code+helpers+'}\n')
    put(folder/'starter/Main.java',client+code.replace(solve,'        throw new UnsupportedOperationException("Chưa xử lý dữ liệu.");')+'}\n')
    for mutant,old,new in mutations:
        assert old in code
        put(folder/f'solutions/wrong/{mutant}/Main.java',client+code.replace(old,new,1)+helpers+'}\n')
        dump(folder/f'solutions/wrong/{mutant}/expected.json',{'verdict':'WA'})
    text=registry.read_text(encoding='utf-8'); marker='            default -> throw new IllegalArgumentException();'
    if 'case "'+id+'"' not in text:
        put(registry,text.replace(marker,f'            case "{id}" -> new Registry(id, "udp-text", {port}, new {klass}(), null);\n'+marker))

udp('gia-tri-nho-nhat-gia-tri-lon-nhat','        String payload = csv(random.ints(50, -50, 51).toArray());','''        int[] values = numbers(payload);
        var stats = Arrays.stream(values).summaryStatistics();
        return stats.getMax() + "," + stats.getMin();''',[('MinFirst','stats.getMax() + "," + stats.getMin()','stats.getMin() + "," + stats.getMax()'),('ReturnAverage','stats.getMax()','(int) stats.getAverage()')])
udp('chuan-hoa-xau-ky-tu','        String payload = "pROGrAMMING nETwOrK exAmPLE" + random.nextInt(100);','''        var result = new StringJoiner(" ");
        for (String word : payload.split(" ")) result.add(word.substring(0, 1).toUpperCase(Locale.ROOT) + word.substring(1).toLowerCase(Locale.ROOT));
        return result.toString();''',[('KeepTailCase','word.substring(1).toLowerCase(Locale.ROOT)','word.substring(1)'),('LowercaseFirst','substring(0, 1).toUpperCase','substring(0, 1).toLowerCase')])
udp('nho-thu-hai-va-lon-thu-2','''        int[] values = random.ints(50, -20, 21).toArray();
        values[0] = values[1] = -21;
        values[2] = values[3] = 21;
        String payload = csv(values);''','''        int[] sorted = Arrays.stream(numbers(payload)).distinct().sorted().toArray();
        return sorted[sorted.length - 2] + "," + sorted[1];''',[('CountDuplicates','.distinct()',''),('MinFirst','sorted[sorted.length - 2] + "," + sorted[1]','sorted[1] + "," + sorted[sorted.length - 2]')],'Lấy hạng theo giá trị phân biệt.')
udp('tim-so-con-thieu','''        int limit = random.nextInt(8, 100);
        String payload = limit + ";3,1,3,5," + limit;''','''        String[] fields = payload.split(";", 2);
        int limit = Integer.parseInt(fields[0]);
        var present = new HashSet<Integer>();
        for (int value : numbers(fields[1])) present.add(value);
        var result = new StringJoiner(",");
        for (int value = 1; value <= limit; value++) if (!present.contains(value)) result.add(Integer.toString(value));
        return result.toString();''',[('IncludeZero','int value = 1','int value = 0'),('EchoPresent','!present.contains(value)','present.contains(value)')],'Liệt kê theo thứ tự tăng dần như ví dụ.')
udp('dem-so-lan-xuat-hien','        String payload = "abbacbAA" + (char) random.nextInt(100, 123);','''        var count = new LinkedHashMap<Integer,Integer>();
        payload.codePoints().forEach(value -> count.merge(value, 1, Integer::sum));
        var result = new StringBuilder();
        count.forEach((value, frequency) -> result.append(frequency).appendCodePoint(value));
        return result.toString();''',[('CharacterFirst','result.append(frequency).appendCodePoint(value)','result.appendCodePoint(value).append(frequency)'),('UseUnitCounts','result.append(frequency)','result.append(1)')])
udp('loc-ky-tu','        String payload = "ba!aZb" + random.nextInt(10) + "Q";','        return payload.codePoints().filter(Character::isLetter).distinct().mapToObj(Character::toString).collect(java.util.stream.Collectors.joining());',[('KeepNumbers','Character::isLetter','Character::isLetterOrDigit'),('KeepDuplicates','.distinct()','')])
udp('ma-hoa-caesar','        String payload = "Abc XYZ!?;" + random.nextInt(1, 13);','''        int separator = payload.lastIndexOf(';');
        int shift = Integer.parseInt(payload.substring(separator + 1));
        var result = new StringBuilder();
        for (char value : payload.substring(0, separator).toCharArray()) {
            char base = value >= 'A' && value <= 'Z' ? 'A' : value >= 'a' && value <= 'z' ? 'a' : 0;
            result.append(base == 0 ? value : (char) (base + Math.floorMod(value - base - shift, 26)));
        }
        return result.toString();''',[('ShiftForward','value - base - shift','value - base + shift'),('Lowercase','result.toString()','result.toString().toLowerCase(Locale.ROOT)')],'Dịch lùi để giải mã, chỉ đổi chữ ASCII.')
udp('ky-tu-xuat-hien-nhieu-lan-nhat','        String payload = "a8bc8d8ea" + (char) random.nextInt(102, 123);','''        var count = new LinkedHashMap<Character,Integer>();
        for (char value : payload.toCharArray()) count.merge(value, 1, Integer::sum);
        char best = Collections.max(count.entrySet(), Map.Entry.comparingByValue()).getKey();
        var result = new StringBuilder().append(best).append(':');
        for (int index = 0; index < payload.length(); index++) if (payload.charAt(index) == best) result.append(index + 1).append(',');
        return result.toString();''',[('ZeroBased','append(index + 1)','append(index)'),('MissingLastComma','return result.toString()','return result.substring(0, result.length() - 1)')],'Chỉ sinh một ký tự có tần suất lớn nhất, đánh số từ 1 và giữ dấu phẩy cuối.')
udp('hieu-cua-hai-tap-ky-tu','        String payload = "yyyyB!Ba;ya" + (char) random.nextInt(99, 123);','''        String[] fields = payload.split(";", 2);
        return fields[0].chars().filter(value -> fields[1].indexOf(value) < 0).mapToObj(Character::toString).collect(java.util.stream.Collectors.joining());''',[('Intersection','indexOf(value) < 0','indexOf(value) >= 0'),('DropDuplicates','.mapToObj','.distinct().mapToObj')],'Theo bước c, giữ ký tự đặc biệt và các lần lặp nếu không có trong chuỗi thứ hai.')
udp('liet-ke-so-nguyen-to','        String payload = Integer.toString(random.nextInt(4, 101));','''        int limit = Integer.parseInt(payload);
        var result = new StringJoiner(",");
        for (int candidate = 2, count = 0; count < limit; candidate++) {
            if (java.math.BigInteger.valueOf(candidate).isProbablePrime(100)) {
                result.add(Integer.toString(candidate));
                count++;
            }
        }
        return result.toString();''',[('BelowN','count < limit','candidate <= limit'),('SkipTwo','candidate = 2','candidate = 3')],'Gửi một n sau requestId như mã tham khảo; đề in lặp “n, n”.')
udp('tong-hai-so-nguyen-lon','''        String first = "1" + random.ints(99, 0, 10).mapToObj(Integer::toString).collect(java.util.stream.Collectors.joining());
        String second = "9" + random.ints(99, 0, 10).mapToObj(Integer::toString).collect(java.util.stream.Collectors.joining());
        String payload = first + ";" + second;''','''        String[] fields = payload.split(";", 2);
        var first = new java.math.BigInteger(fields[0]);
        var second = new java.math.BigInteger(fields[1]);
        return first.add(second) + "," + first.subtract(second);''',[('AbsoluteDifference','first.subtract(second)','first.subtract(second).abs()'),('WrongSeparator','+ "," +','+ ";" +')],'Ngăn cách đầu vào bằng dấu chấm phẩy và đầu ra bằng dấu phẩy như ví dụ/mã nguồn.')
udp('sap-xep-theo-tu-dien-nguoc','        String payload = "The brown animal zebra Word" + random.nextInt(100);','''        String[] words = payload.strip().split("\\\\s+");
        Arrays.sort(words, String.CASE_INSENSITIVE_ORDER.reversed());
        return String.join(",", words);''',[('CaseSensitive','String.CASE_INSENSITIVE_ORDER.reversed()','Comparator.reverseOrder()'),('Ascending','String.CASE_INSENSITIVE_ORDER.reversed()','String.CASE_INSENSITIVE_ORDER')],'Dùng so sánh không phân biệt hoa thường theo ghi chú, không theo thứ tự sai trong ví dụ.')
udp('phan-tu-lon-nhat-cua-day-con','''        int size = random.nextInt(8, 24), window = random.nextInt(2, size);
        String payload = size + ";" + window + ";" + csv(random.ints(size, -50, 0).toArray());''','''        String[] fields = payload.split(";", 3);
        int size = Integer.parseInt(fields[0]), window = Integer.parseInt(fields[1]);
        int[] values = numbers(fields[2]);
        var result = new StringJoiner(",");
        for (int start = 0; start <= size - window; start++) {
            int best = Integer.MIN_VALUE;
            for (int index = start; index < start + window; index++) best = Math.max(best, values[index]);
            result.add(Integer.toString(best));
        }
        return result.toString();''',[('ZeroBaseline','Integer.MIN_VALUE','0'),('SkipLast','start <= size - window','start < size - window')])
udp('sap-xep-theo-vi-tri-ban-dau','        String payload = "apple:3,zoo:1,word" + (char) random.nextInt(97, 123) + ":2";','''        var ordered = new TreeMap<Integer,String>();
        for (String entry : payload.split(",")) {
            String[] fields = entry.split(":", 2);
            ordered.put(Integer.parseInt(fields[1]), fields[0]);
        }
        return String.join(",", ordered.values());''',[('Descending','new TreeMap<Integer,String>()','new TreeMap<Integer,String>(Comparator.reverseOrder())'),('ReturnIndices','return String.join(",", ordered.values());','return ordered.keySet().stream().map(Object::toString).collect(java.util.stream.Collectors.joining(","));')])
udp('tong-hai-so-nhi-phan','        String payload = Integer.toBinaryString(random.nextInt(16, 40)) + "," + Integer.toBinaryString(random.nextInt(12, 70));','''        String[] fields = payload.split(",", 2);
        var first = new java.math.BigInteger(fields[0], 2);
        var second = new java.math.BigInteger(fields[1], 2);
        return first.add(second).toString();''',[('BinaryOutput','first.add(second).toString()','first.add(second).toString(2)'),('DropSecond','first.add(second).toString()','first.toString()')])
