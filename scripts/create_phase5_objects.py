from create_phase5_tcp import *

def make_object(id, seed, solve, mutations, assumptions=()):
    item=bank[id]; model=item['model']; full=model['class']; package, name=full.split('.'); tcp=package=='TCP'; port=item['port']; variant=item['variant']; folder=root/id
    fields=model['fields']; fields=sorted(fields,key=lambda field: ['id','name','salary','hireDate'].index(field[0])) if name=='Employee' else fields; args=', '.join(f'{kind} {field}' for field,kind in fields); klass=''.join(part.capitalize() for part in id.split('-'))
    put(folder/f'model/{package}/{name}.java',f'''package {package};

public final class {name} implements java.io.Serializable {{
    private static final long serialVersionUID = {model['serialVersionUID']};
{chr(10).join(f'    public final {kind} {field};' for field,kind in fields)}

    public {name}({args}) {{
{chr(10).join(f'        this.{field} = {field};' for field,kind in fields)}
    }}
}}
''')
    spec=f'''    static {name} solve({name} value) {{
{solve}
    }}
'''
    helpers='''    static String title(String word) {
        return word.substring(0, 1).toUpperCase(Locale.ROOT) + word.substring(1).toLowerCase(Locale.ROOT);
    }
    static String titles(String text) {
        return Arrays.stream(text.strip().split("\\\\s+")).map(Main::title).collect(java.util.stream.Collectors.joining(" "));
    }
''' if re.search(r'\btitles?\(',solve) else ''
    request='''        byte[] request = new byte[8];
        random.nextBytes(request);
''' if not tcp else ''
    bindings=('"request", request, ' if not tcp else '')+f'"input", new {name}({seed})'
    put(folder/f'spec/{klass}.java',f'''package samples;

import judge.ProblemSpec;
import {full};
import java.util.*;

public final class {klass} implements ProblemSpec {{
    public TestData generate(Random random) {{
{request}        return new TestData(Map.of({bindings}));
    }}
    public ExpectedData expected(TestData test) {{
        return new ExpectedData(Map.of("result", solve(({name}) test.bindings().get("input"))));
    }}
{spec}{helpers.replace('Main::',klass+'::')}}}
''')
    if tcp:
        code=f'''        try (var socket = new Socket(host, {port})) {{
            var output = new ObjectOutputStream(socket.getOutputStream());
            output.flush();
            var input = new ObjectInputStream(socket.getInputStream());
            output.writeObject(identity);
            output.flush();
            var value = ({name}) input.readObject();
            output.writeObject(solve(value));
            output.flush();
        }}'''
    else:
        code=f'''        try (var socket = new DatagramSocket()) {{
            socket.connect(InetAddress.getByName(host), {port});
            byte[] login = (";" + identity).getBytes(UTF_8);
            socket.send(new DatagramPacket(login, login.length));
            var packet = new DatagramPacket(new byte[65507], 65507);
            socket.receive(packet);
            var bytes = new ByteArrayInputStream(packet.getData(), packet.getOffset() + 8, packet.getLength() - 8);
            var input = new ObjectInputStream(bytes);
            var value = ({name}) input.readObject();
            var response = new ByteArrayOutputStream();
            response.write(packet.getData(), packet.getOffset(), 8);
            try (var output = new ObjectOutputStream(response)) {{
                output.writeObject(solve(value));
            }}
            byte[] payload = response.toByteArray();
            socket.send(new DatagramPacket(payload, payload.length));
        }}'''
    head=f'''import {full};
import java.io.*;
import java.net.*;
import java.util.*;
import static java.nio.charset.StandardCharsets.UTF_8;

public class Main {{
    public static void main(String[] args) throws Exception {{
        String host = System.getenv().getOrDefault("SELFTEST_HOST", "127.0.0.1");
        String identity = System.getenv().getOrDefault("SELFTEST_ID", "studentCode;qCode");
{code}
    }}
'''
    put(folder/'solutions/reference/Main.java',head+spec+helpers+'}\n')
    put(folder/'starter/Main.java',head+spec.replace(solve,'        throw new UnsupportedOperationException("Chưa xử lý đối tượng.");')+'}\n')
    for mutant, old, new in mutations:
        assert old in spec
        put(folder/f'solutions/wrong/{mutant}/Main.java',head+spec.replace(old,new,1)+helpers+'}\n')
        dump(folder/f'solutions/wrong/{mutant}/expected.json',{'verdict':'WA'})
    kind='object' if tcp else 'udpObject'
    send={} if tcp else {'requestId':{'mode':'capture','key':'request','bytes':8}}
    expect={} if tcp else {'requestId':{'mode':'echo','key':'request','bytes':8}}
    steps=[step('expectCode','identity','object' if tcp else 'udpText'),step('send','input',kind,value={'ref':'input'},model=full,**send),step('expect','result',kind,value={'ref':'result'},model=full,compare='fields',**expect)]
    steps[2]['compare']={'mode':'custom','checker':'fields'}
    path=folder/f'spec/{klass}.java'; content=path.read_text(encoding='utf-8')
    compare=' && '.join(f'Objects.equals(left.{field}, right.{field})' for field,_ in fields)
    put(path,content[:-2]+f'''    public Set<String> checkers() {{ return Set.of("fields"); }}
    public boolean check(String name, Object actual, Object expected) {{
        return actual instanceof {name} left && expected instanceof {name} right && {compare};
    }}
}}
''')
    if tcp: steps.append(step('expectClose','close'))
    dump(folder/'flow.json',dict(schemaVersion=1,problemId=id,variant=variant,port=port,timeoutMs=5000,charset='UTF-8',steps=steps))
    meta={**item,'version':'1','originalStatement':original(item),'statement':f'Kết nối cổng {port} bằng {package}. Gửi định danh, nhận đối tượng `{full}` rồi trả đối tượng cùng kiểu. {item["task"]} Giữ nguyên các trường không yêu cầu sửa.',
          'tests':{'public':4,'hidden':6}, 'assumptions':['GIẢ ĐỊNH: '+note for note in assumptions],
          'hints':['Dùng đúng lớp model và serialVersionUID.','Gửi định danh theo giao thức trước khi đọc đối tượng.',item['task'],'Gửi đối tượng đã cập nhật và giữ nguyên các trường còn lại.']}
    if not tcp: meta['hints'].insert(2,'Tách 8 byte requestId và giữ nguyên khi gói phản hồi.')
    assert meta['originalStatement'],id
    dump(folder/'metadata.json',meta)
    text=registry.read_text(encoding='utf-8'); marker='            default -> throw new IllegalArgumentException();'
    if 'case "'+id+'"' not in text:
        put(registry,text.replace(marker,f'            case "{id}" -> new Registry(id, "{variant}", {port}, new {klass}(), {full}.class);\n'+marker))

def customer(prefix):
    tcp=prefix=='tcp'
    name='Customer918' if tcp else 'Customer'
    identifier='random.nextInt(1, 900)' if tcp else '"K" + random.nextInt(1, 900)'
    make_object(prefix+'-2209-khach-hang', identifier+', "KH", "ngUYEn van hAi dUOnG", "10-" + (11 + random.nextInt(10)) + "-2012", ""',f'''        String[] words = value.name.strip().split("\\\\s+");
        String[] birthday = value.dayOfBirth.split("-");
        var user = new StringBuilder();
        for (int index = 0; index < words.length - 1; index++) user.append(words[index].charAt(0));
        String last = words[words.length - 1];
        user.append(last);
        String person = last.toUpperCase(Locale.ROOT) + ", " + titles(String.join(" ", Arrays.copyOf(words, words.length - 1)));
        return new {name}(value.id, value.code, person, birthday[1] + "/" + birthday[0] + "/" + birthday[2], user.toString().toLowerCase(Locale.ROOT));''',[('DoNotSwapDate','birthday[1] + "/" + birthday[0]','birthday[0] + "/" + birthday[1]'),('OmitInitials','user.toString().toLowerCase','last.toLowerCase')],['Giữ tên lớp và UID trong đề, không theo lớp khác tên trong lời giải nguồn.'] if tcp else [])

def tcp_objects():
    make_object('tcp-2209-san-pham-khoi-phuc-ten-va-so-luong','random.nextInt(1, 900), "SP917", "T520 thinkpad lenovo", 1000 + 10 * random.nextInt(1, 25) + 9','''        String[] words = value.name.strip().split("\\\\s+");
        String first = words[0];
        words[0] = words[words.length - 1];
        words[words.length - 1] = first;
        int quantity = Integer.parseInt(new StringBuilder(Integer.toString(value.quantity)).reverse().toString());
        return new Product917(value.id, value.code, String.join(" ", words), quantity);''',[('KeepName','String.join(" ", words)','value.name'),('KeepQuantity',', quantity);',', value.quantity);')],['Dùng TCP.Product917 với UID 917L theo đề, không thay bằng TCP.Laptop.'])
    customer('tcp')
    make_object('tcp-2209-sinh-vien','random.nextInt(1, 900), "SV", "?", 2.1f + random.nextInt(8) / 10f','''        float gpa = value.gpa;
        String grade = gpa >= 3.7f ? "A" : gpa >= 3.0f ? "B" : gpa >= 2.0f ? "C" : gpa >= 1.0f ? "D" : "F";
        return new Student(value.id, value.code, grade, gpa);''',[('RoundGpa','float gpa = value.gpa','float gpa = Math.round(value.gpa)'),('AlwaysFail','value.code, grade','value.code, "F"')],['Các khoảng điểm trong đề chồng ở ngưỡng; sinh ca cách ngưỡng, chưa kiểm tra cách xử lý đúng tại ngưỡng.'])
    make_object('tcp-809-dia-chi-khach-hang','random.nextInt(1, 900), "DC", "123   nGuYEN!!! van cu", "Hanoi", "abc123-" + random.nextInt(100, 1000)','''        String address = titles(value.addressLine.replaceAll("[^\\\\p{L}\\\\p{N}\\\\s]", ""));
        return new Address(value.id, value.code, address, value.city, value.postalCode.replaceAll("[^0-9-]", ""));''',[('KeepSpecials','value.addressLine.replaceAll("[^\\\\p{L}\\\\p{N}\\\\s]", "")','value.addressLine'),('StripHyphen','[^0-9-]','[^0-9]')])


def udp_objects():
    customer('udp')
    make_object('udp-2209-bai-toan-quan-ly-sinh-vien','"SV" + random.nextInt(1, 900), "K1", "ngUYEn van tuAN NAM", ""','''        String normalized = titles(value.name);
        String[] words = normalized.toLowerCase(Locale.ROOT).split(" ");
        var email = new StringBuilder(words[words.length - 1]);
        for (int index = 0; index < words.length - 1; index++) email.append(words[index].charAt(0));
        return new Student(value.id, value.code, normalized, email + "@ptit.edu.vn");''',[('OnlyFirstName','index < words.length - 1','index < 0'),('KeepOriginalName','value.code, normalized','value.code, value.name')],['Đối tượng trả về là UDP.Student; chữ Customer ở bước gửi là lỗi ghi nhầm.'])
    make_object('udp-2209-chuan-hoa-thong-tin-sach','"B" + random.nextInt(1, 900), "nETwork proGRAMMING", "nguYEN VAN NAM", "2485368573116", "2007-05-16"','''        String title = titles(value.title);
        String[] names = value.author.strip().split(" +", 2);
        String author = names[0].toUpperCase(Locale.ROOT) + ", " + titles(names[1]);
        String isbn = value.isbn.replaceFirst("^(...)(.)(..)(......)(.)$", "$1-$2-$3-$4-$5");
        String[] date = value.publishDate.split("-");
        return new Book(value.id, title, author, isbn, date[1] + "/" + date[0]);''',[('WrongDate','date[1] + "/" + date[0]','date[2] + "/" + date[0]'),('KeepIsbn',', isbn, date[1]',', value.isbn, date[1]')])
    make_object('udp-2209-quan-ly-thong-tin-nhan-vien','"NV" + random.nextInt(1, 900), "jOHn dOE", 100.0 * random.nextInt(10, 40), "2024-07-15"','''        String[] date = value.hireDate.split("-");
        int percent = date[0].chars().map(character -> character - '0').sum();
        double salary = value.salary + value.salary * percent / 100;
        return new Employee(value.id, titles(value.name), salary, date[2] + "/" + date[1] + "/" + date[0]);''',[('AddFlatAmount','value.salary + value.salary * percent / 100','value.salary + percent'),('UseMonth','int percent = date[0]','int percent = date[1]')],['Không có ngày sinh trong model; lấy tổng chữ số năm trong hireDate theo mã tham khảo.'])

if __name__=='__main__': {'tcp-object': tcp_objects, 'udp-object': udp_objects}[sys.argv[1]]()
