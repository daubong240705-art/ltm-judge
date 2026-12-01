from pathlib import Path
import json,re
root=Path('problems')
bank={p['id']:p for p in json.loads((root/'_inventory.json').read_text(encoding='utf-8'))}
registry=Path('judge/src/judge/Registry.java')
def put(path, text):
    path.parent.mkdir(parents=True,exist_ok=True)
    path.write_text(text,encoding='utf-8',newline='\n')
def dump(path,data): put(path,json.dumps(data,ensure_ascii=False,indent=2)+'\n')
def step(op,name,kind=None,**fields):
    return dict(op=op,name=name,timeoutMs=2500 if op=='expectCode' else 2000,**({'type':kind} if kind else {}),**fields)
def raw(slug, maker, solver, wrong1, wrong2, compare='exact', assumption=None):
    item=next(p for p in bank.values() if p['id'].startswith('tcp-') and p['id'].endswith('-'+slug))
    id=item['id']; port=item['port']; folder=root/id
    klass=''.join(x.capitalize() for x in slug.split('-'))
    matching=[]
    for ref in item['sources']:
        prefix=re.sub(r'\.(docx|pdf)$','',ref['file'],flags=re.I)
        path=Path('sources/raw')/(prefix+'.txt')
        if path.exists():
            lines=path.read_text(encoding='utf-8').splitlines()
            for code in item['qcodes']:
                match=next(i for i,line in enumerate(lines) if code in line)
                end=next((i+1 for i in range(match+1,len(lines)) if re.search(r'(?i)đóng kết nối|đóng socket',lines[i])),match+10)
                matching.append('\n'.join(lines[match:end]))
    assert matching, id
    meta={**item,'version':'1','originalStatement':'\n\n'.join(matching),'statement':f"Kết nối TCP cổng {port}. Gửi `studentCode;qCode` dưới dạng byte UTF-8. Nhận {item['flow'][1]['format']}. {item['task']} Gửi {item['flow'][2]['format']} dưới dạng UTF-8 rồi đóng kết nối.",
          'assumptions':['GIẢ ĐỊNH: Máy chủ mô phỏng đóng nửa ghi sau dữ liệu; client đọc đến EOF, vẫn ghi được phản hồi. Không thêm ký tự phân cách vào thông điệp.']+([assumption] if assumption else []),
          'hints':['Gửi định danh trước khi đọc dữ liệu.', 'Đọc luồng byte đến EOF và giải mã UTF-8.',item['task'],'Gửi đúng định dạng rồi đóng socket.'], 'tests':{'public':4,'hidden':6}}
    dump(folder/'metadata.json',meta)
    dump(folder/'flow.json',dict(schemaVersion=1,problemId=id,variant='tcp-byte',port=port,timeoutMs=5000,charset='UTF-8',steps=[
        step('expectCode','identity','bytes',framing={'mode':'fixedBytes','length':{'ref':'identityBytes'}}),
        step('send','input','bytes',value={'ref':'input'},framing={'mode':'eof'}),
        step('expect','result','bytes',value={'ref':'result'},compare='exact' if compare == 'pair' else compare,framing={'mode':'eof'},**({'layout':'pair'} if compare == 'pair' else {})),step('expectClose','close')]))
    solve='''    static String solve(String input) {
%s
    }
'''%solver
    helpers='''    static int[] numbers(String input) {
        return Arrays.stream(input.split("[,|]")).map(String::trim).mapToInt(Integer::parseInt).toArray();
    }
    static String csv(int[] values) {
        return Arrays.stream(values).mapToObj(Integer::toString).collect(java.util.stream.Collectors.joining(","));
    }
'''
    layout = '''    public Set<String> layouts() { return Set.of("pair"); }
    public Object layout(String name, String text) {
        if (!text.matches("-?[0-9]+,-?[0-9]+")) throw new IllegalArgumentException();
        return Arrays.stream(numbers(text)).sorted().boxed().toList();
    }
''' if compare == 'pair' else ''
    put(folder/f'spec/{klass}.java',f'''package samples;

import judge.ProblemSpec;
import java.util.*;

public final class {klass} implements ProblemSpec {{
    public TestData generate(Random random) {{
{maker}
        return new TestData(Map.of("input", input));
    }}
    public ExpectedData expected(TestData input) {{
        return new ExpectedData(Map.of("result", solve((String) input.bindings().get("input"))));
    }}
{solve}{helpers}{layout}}}
''')
    client='''import java.net.Socket;
import java.nio.charset.StandardCharsets;
import java.util.*;

public class Main {
    public static void main(String[] args) throws Exception {
        String host = System.getenv().getOrDefault("SELFTEST_HOST", "127.0.0.1");
        String identity = System.getenv().getOrDefault("SELFTEST_ID", "studentCode;qCode");
        try (Socket socket = new Socket(host, PORT)) {
            var output = socket.getOutputStream();
            output.write(identity.getBytes(StandardCharsets.UTF_8));
            output.flush();
            String input = new String(socket.getInputStream().readAllBytes(), StandardCharsets.UTF_8);
            output.write(solve(input).getBytes(StandardCharsets.UTF_8));
        }
    }
'''.replace('PORT',str(port))
    put(folder/'solutions/reference/Main.java',client+solve+helpers+'}\n')
    put(folder/'starter/Main.java',client+'''    static String solve(String input) {
        throw new UnsupportedOperationException("Chưa xử lý dữ liệu.");
    }
}
''')
    for name,old,new in (wrong1,wrong2):
        assert old in solve
        put(folder/f'solutions/wrong/{name}/Main.java',client+solve.replace(old,new,1)+helpers+'}\n')
        dump(folder/f'solutions/wrong/{name}/expected.json',{'verdict':'WA'})
    text=registry.read_text(encoding='utf-8')
    marker='            default -> throw new IllegalArgumentException();'
    if 'case "'+id+'"' not in text:
        put(registry,text.replace(marker,f'            case "{id}" -> new Registry(id, "tcp-byte", {port}, new {klass}(), null);\n'+marker))

raw('luy-thua','        String input = random.nextInt(2, 8) + "|" + random.nextInt(2, 11);', '''        int[] values = numbers(input);
        return java.math.BigInteger.valueOf(values[0]).pow(values[1]).toString();''',('MultiplyInstead','java.math.BigInteger.valueOf(values[0]).pow(values[1])','java.math.BigInteger.valueOf(values[0] * values[1])'),('OffByOneExponent','.pow(values[1])','.pow(values[1] - 1)'),'int','GIẢ ĐỊNH: Chỉ sinh số mũ nguyên không âm để kết quả là số nguyên.')
raw('tong-cac-so','        String input = random.ints(4, -30, 31).mapToObj(Integer::toString).collect(java.util.stream.Collectors.joining("|"));','        return Long.toString(Arrays.stream(numbers(input)).asLongStream().sum());',('SkipFirst','numbers(input)).asLongStream()','numbers(input)).skip(1).asLongStream()'),('JustTwo','numbers(input)).asLongStream()','numbers(input)).limit(2).asLongStream()'),'int','GIẢ ĐỊNH: Theo ví dụ, danh sách có thể có nhiều hơn hai số.')
raw('day-con-lien-tiep-tang-dai-nhat','''        int start = random.nextInt(-40, 40);
        String input = csv(new int[]{start, start + 1, start + 2, start - 3, start - 3, start - 2});''','''        int[] values = numbers(input);
        int best = 1, run = 1;
        for (int index = 1; index < values.length; index++) {
            run = values[index] > values[index - 1] ? run + 1 : 1;
            best = Math.max(best, run);
        }
        return Integer.toString(best);''',('LastRun','return Integer.toString(best)','return Integer.toString(run)'),('CountEdges','return Integer.toString(best)','return Integer.toString(best - 1)'),'int','GIẢ ĐỊNH: Đo độ dài đoạn liên tiếp tăng nghiêm ngặt; đoạn ví dụ chứa cả 50 và dài 5.')
raw('day-con-lien-tiep-khong-lap-dai-nhat','''        int length = random.nextBoolean() ? 10 : random.nextInt(11, 1001);
        int offset = random.nextInt(21);
        String cycle = "abcdef".chars().mapToObj(code -> Character.toString(code + offset)).collect(java.util.stream.Collectors.joining());
        String input = cycle.repeat((length + 5) / 6).substring(0, length);''','''        int left = 0, start = 0, length = 0;
        Map<Character,Integer> previous = new HashMap<>();
        for (int right = 0; right < input.length(); right++) {
            Integer index = previous.put(input.charAt(right), right);
            if (index != null) left = Math.max(left, index + 1);
            if (right - left + 1 > length) {
                length = right - left + 1;
                start = left;
            }
        }
        return input.substring(start, start + length) + ";" + length;''',('LastTie','right - left + 1 > length','right - left + 1 >= length'),('IncludeDuplicate','index + 1','index'))
raw('lon-thu-hai','''        int shift = random.nextInt(-60, 60);
        String input = csv(new int[]{shift + 1, shift + 9, shift + 2, shift + 13, shift + 9});''','''        int[] values = numbers(input);
        int second = Arrays.stream(values).distinct().sorted().toArray()[Arrays.stream(values).distinct().toArray().length - 2];
        int index = 0;
        while (values[index] != second) index++;
        return second + "," + index;''',('OneBased','+ "," + index','+ "," + (index + 1)'),('LastDuplicate','int index = 0;\n        while (values[index] != second) index++;','int index = values.length - 1;\n        while (values[index] != second) index--;'),assumption='GIẢ ĐỊNH: Xếp hạng theo giá trị phân biệt; nếu trùng giá trị, lấy vị trí xuất hiện đầu tiên, tính từ 0.')
raw('day-so-collatz','        String input = Integer.toString(random.nextInt(1, 400));','''        long value = Long.parseLong(input);
        var output = new StringJoiner(" ");
        int count = 1;
        while (value != 1) {
            output.add(Long.toString(value));
            value = value % 2 == 0 ? value / 2 : 3 * value + 1;
            count++;
        }
        output.add("1");
        return output + "; " + count;''',('OmitOne','output.add("1");','output.add("0");'),('CountTransitions','+ "; " + count','+ "; " + (count - 1)'),assumption='GIẢ ĐỊNH: n dương, nhỏ hơn 400, để quá trình có thể dừng ở 1.')
raw('sap-xep-chan-le','''        int offset = 2 * random.nextInt(-15, 15);
        String input = csv(new int[]{offset + 4, offset + 5, offset, offset + 1, offset + 3, offset});''','''        int[] values = numbers(input);
        int[] even = Arrays.stream(values).filter(value -> value % 2 == 0).sorted().toArray();
        int[] odd = Arrays.stream(values).filter(value -> value % 2 != 0).sorted().toArray();
        return Arrays.toString(even) + ";" + Arrays.toString(odd);''',('OddFirst','Arrays.toString(even) + ";" + Arrays.toString(odd)','Arrays.toString(odd) + ";" + Arrays.toString(even)'),('UnsortedEven','value % 2 == 0).sorted().toArray()','value % 2 == 0).toArray()'))
raw('khoang-cach-nho-nhat','''        int offset = random.nextInt(-40, 40);
        String input = csv(new int[]{offset + 11, offset + 6, offset, offset + 10, offset + 5});''','''        int[] values = numbers(input);
        Arrays.sort(values);
        long best = Long.MAX_VALUE;
        int pair = 1;
        for (int index = 1; index < values.length; index++) {
            long distance = (long) values[index] - values[index - 1];
            if (distance <= best) {
                best = distance;
                pair = index;
            }
        }
        return best + "," + values[pair - 1] + "," + values[pair];''',('FirstTie','distance <= best','distance < best'),('ReversePair','values[pair - 1] + "," + values[pair]','values[pair] + "," + values[pair - 1]'))
raw('tong-gap-doi-trung-binh','''        int offset = random.nextInt(-35, 35);
        int scale = random.nextInt(1, 8);
        String input = csv(new int[]{offset - 6 * scale, offset - 4 * scale, offset - 2 * scale, offset + scale, offset + 8 * scale});''','''        int[] values = numbers(input);
        long target = 2 * Arrays.stream(values).asLongStream().sum();
        long best = Long.MAX_VALUE;
        int first = 0, second = 1;
        for (int left = 0; left < values.length; left++) {
            for (int right = left + 1; right < values.length; right++) {
                long distance = Math.abs(((long) values[left] + values[right]) * values.length - target);
                if (distance < best) {
                    best = distance;
                    first = left;
                    second = right;
                }
            }
        }
        return values[first] + "," + values[second];''',('UseMaximum','distance < best','best == Long.MAX_VALUE || distance > best'),('RepeatFirst','+ values[second]','+ values[first]'),'pair','GIẢ ĐỊNH: Sinh cặp tối ưu duy nhất và chấp nhận cả hai thứ tự của cặp.')
raw('vi-tri-can-bang-tong','''        int scale = random.nextInt(1, 20);
        String input = " " + csv(new int[]{3 * scale, 7 * scale, 2 * scale, 5 * scale, 8 * scale, scale});''','''        int[] values = numbers(input);
        long left = 0, right = Arrays.stream(values).asLongStream().sum(), best = Long.MAX_VALUE;
        String result = "";
        for (int index = 0; index < values.length; index++) {
            right -= values[index];
            long difference = Math.abs(left - right);
            if (difference < best) {
                best = difference;
                result = index + "," + left + "," + right + "," + best;
            }
            left += values[index];
        }
        return result;''',('OneBased','result = index +','result = (index + 1) +'),('IncludePivot','right -= values[index];','right -= 0;'),assumption='GIẢ ĐỊNH: Chỉ sinh dãy có đúng một vị trí tối ưu.')
