from pathlib import Path
import json,re,sys
root=Path('problems')
bank={p['id']:p for p in json.loads((root/'_inventory.json').read_text(encoding='utf-8'))}
registry=Path('judge/src/judge/Registry.java')
def put(path,text):
    path.parent.mkdir(parents=True,exist_ok=True)
    path.write_text(text,encoding='utf-8',newline='\n')
def dump(path,data): put(path,json.dumps(data,ensure_ascii=False,indent=2)+'\n')
def original(item):
    blocks=[]
    for ref in item['sources']:
        path=Path('sources/raw')/(Path(ref['file']).stem+'.txt')
        if not path.is_file(): continue
        lines=path.read_text(encoding='utf-8').splitlines()
        line=re.search(r'dòng (\d+)',ref['ref'])
        start=int(line[1])-1 if line else None
        if start is None:
            start=next((i for i,part in enumerate(lines) if any(code in part for code in item['qcodes'])),None)
        if start is None: continue
        end=next((i for i in range(start+1,len(lines)) if re.match(r'(?i)^\s*(?:BÀI\s*(?:\d|\.)|ĐỀ SỐ|Mã bài tập|HẾT)',lines[i])),len(lines))
        blocks.append('\n'.join(part for part in lines[start:end] if not re.match(r'^\s*(?:--- page|Trang\s+\d+\s*$)',part)).strip())
    return '\n\n'.join(blocks)
def step(op,name,kind=None,**fields):
    return dict(op=op,name=name,timeoutMs=2500 if op=='expectCode' else 2000,**({'type':kind} if kind else {}),**fields)

def make(id, maker, solver, mutations, assumptions=(), hints=(), compares=None):
    item=bank[id]; variant=item['variant']; folder=root/id; port=item['port']; kind=item['flow'][0]['type']
    compares=compares or {}
    assert variant in ('tcp-data','tcp-char')
    klass=''.join(part.capitalize() for part in id.split('-'))
    statement=original(item)
    assert statement,id
    inputs={}; outputs={}; counts={}; steps=[step('expectCode','identity',kind)]
    types={'utf':'String','line':'String','int':'int','float':'float'}
    for field in item['flow'][1:]:
        direction=field['dir']
        if direction=='close': continue
        name=field['name']; wire=field['type']; send=direction=='S->C'
        repeated=wire=='repeat'; codec=field['itemType'] if repeated else wire
        mapping=inputs if send else outputs
        mapping[name]=(codec,repeated)
        fields={'value':{'ref':name}}
        if not send: fields['compare']=compares.get(name,{'mode':'double','eps':1e-5} if codec=='float' else 'exact')
        action=step('send' if send else 'expect',name,codec,**fields)
        if repeated:
            count=field['count']; action=step('repeat',name+'Group',count=count,steps=[action]); counts[name]=count
        steps.append(action)
    steps.append(step('expectClose','close'))
    flow=dict(schemaVersion=1,problemId=id,variant=variant,port=port,timeoutMs=5000,charset='UTF-8',steps=steps)
    if kind=='line': flow['lineEndings']='lfOrCrLf'
    dump(folder/'flow.json',flow)
    description=' '.join(f'{"Nhận" if f["dir"]=="S->C" else "Gửi"} `{f["name"]}` ({f.get("format",f["type"])}).' for f in item['flow'][1:] if 'name' in f)
    meta={**item,'version':'1','originalStatement':statement,'statement':f'Kết nối TCP cổng {port}, gửi định danh `studentCode;qCode` ({kind}). {description} {item["task"]} Đóng kết nối sau khi gửi.',
          'assumptions':['GIẢ ĐỊNH: '+note for note in assumptions],'hints':['Gửi định danh rồi flush.','Đọc các trường theo đúng kiểu và thứ tự.',*hints,item['task'],'Gửi kết quả theo đúng thứ tự rồi đóng socket.'],'tests':{'public':4,'hidden':6}}
    dump(folder/'metadata.json',meta)
    def jtype(codec,repeated): return types[codec] if not repeated else 'List<'+{'int':'Integer','float':'Float'}[codec]+'>'
    def params(mapping): return ', '.join(f'{jtype(*pair)} {name}' for name,pair in mapping.items())
    result=f'    record Result({params(outputs)}) {{}}\n    static Result solve({params(inputs)}) {{\n{solver}\n    }}\n'
    mapper=lambda keys: ', '.join(f'"{name}", {name}' for name in keys)
    unpack=[]
    for name,(codec,repeated) in inputs.items():
        cast={'int':'Integer','float':'Float'}.get(codec,types[codec]) if not repeated else jtype(codec,repeated)
        unpack.append(f'        var {name} = ({cast}) test.bindings().get("{name}");')
    expected=', '.join(f'"{name}", result.{name}()' for name in outputs)
    put(folder/f'spec/{klass}.java',f'''package samples;

import judge.ProblemSpec;
import java.util.*;

public final class {klass} implements ProblemSpec {{
    public TestData generate(Random random) {{
{maker}
        return new TestData(Map.of({mapper(inputs)}));
    }}
    @SuppressWarnings("unchecked")
    public ExpectedData expected(TestData test) {{
{chr(10).join(unpack)}
        var result = solve({', '.join(inputs)});
        return new ExpectedData(Map.of({expected}));
    }}
{result}}}
''')
    setup='''            var incoming = new DataInputStream(socket.getInputStream());
            var output = new DataOutputStream(socket.getOutputStream());
            output.writeUTF(identity);''' if kind=='utf' else '''            var incoming = new BufferedReader(new InputStreamReader(socket.getInputStream(), java.nio.charset.StandardCharsets.UTF_8));
            var output = new BufferedWriter(new OutputStreamWriter(socket.getOutputStream(), java.nio.charset.StandardCharsets.UTF_8));
            output.write(identity);
            output.newLine();'''
    call={'line':'Line','utf':'UTF','int':'Int','float':'Float'}
    read=[]; write=[]
    for name,(codec,repeated) in inputs.items():
        method=f'incoming.read{call[codec]}()'
        if repeated:
            count=counts[name]['ref']
            read.extend([f'            {jtype(codec,repeated)} {name} = new ArrayList<>();', f'            for (int index = 0; index < {count}; index++) {name}.add({method});'])
        else: read.append(f'            var {name} = {method};')
    for name,(codec,repeated) in outputs.items():
        accessor=f'result.{name}()'
        if codec=='line': write.extend([f'            output.write({accessor});','            output.newLine();'])
        elif repeated: write.append(f'            for (var value : {accessor}) output.write{call[codec]}(value);')
        else: write.append(f'            output.write{call[codec]}({accessor});')
    client=f'''import java.io.*;
import java.net.Socket;
import java.util.*;

public class Main {{
    public static void main(String[] args) throws Exception {{
        String host = System.getenv().getOrDefault("SELFTEST_HOST", "127.0.0.1");
        String identity = System.getenv().getOrDefault("SELFTEST_ID", "studentCode;qCode");
        try (var socket = new Socket(host, {port})) {{
{setup}
            output.flush();
{chr(10).join(read)}
            var result = solve({', '.join(inputs)});
{chr(10).join(write)}
            output.flush();
        }}
    }}
'''
    put(folder/'solutions/reference/Main.java',client+result+'}\n')
    put(folder/'starter/Main.java',client+result.replace(solver,'        throw new UnsupportedOperationException("Chưa xử lý dữ liệu.");')+'}\n')
    for name,old,new in mutations:
        assert old in solver
        put(folder/f'solutions/wrong/{name}/Main.java',client+result.replace(old,new,1)+'}\n')
        dump(folder/f'solutions/wrong/{name}/expected.json',{'verdict':'WA'})
    text=registry.read_text(encoding='utf-8'); marker='            default -> throw new IllegalArgumentException();'
    if 'case "'+id+'"' not in text:
        put(registry,text.replace(marker,f'            case "{id}" -> new Registry(id, "{variant}", {port}, new {klass}(), null);\n'+marker))

def data():
    make('tcp-1605-ucln-bcnn','''        int factor = random.nextInt(2, 26);
        int a = factor * 5, b = factor * 7;''','''        int left = a, right = b;
        while (right != 0) {
            int remainder = left % right;
            left = right;
            right = remainder;
        }
        return new Result(left, a / left * b);''',[('AlwaysCoprime','new Result(left, a / left * b)','new Result(1, a * b)'),('SwapOutputs','new Result(left, a / left * b)','new Result(a / left * b, left)')])
    make('tcp-1605-tong-hieu-tich','''        int a = random.nextInt(3, 45), b = random.nextInt(46, 81);''','        return new Result(a + b, a - b, a * b);',[('AbsoluteDifference','a - b','Math.abs(a - b)'),('SwapOutputs','a + b, a - b, a * b','a * b, a - b, a + b')])
    make('tcp-2207-ma-hoa-caesar','''        int shift = random.nextInt(1, 13);
        String ciphertext = "Abc XYZ! " + random.nextInt(100);''','''        var decoded = new StringBuilder();
        for (char value : ciphertext.toCharArray()) {
            char base = value >= 'A' && value <= 'Z' ? 'A' : value >= 'a' && value <= 'z' ? 'a' : 0;
            decoded.append(base == 0 ? value : (char) (base + Math.floorMod(value - base - shift, 26)));
        }
        return new Result(decoded.toString());''',[('ShiftForward','value - base - shift','value - base + shift'),('Lowercase','decoded.toString()','decoded.toString().toLowerCase(Locale.ROOT)')],['Giải mã theo phần giải: dịch lùi trên bảng chữ cái ASCII.'])
    make('tcp-2207-tung-xuc-xac','''        int n = random.nextInt(9, 35);
        var rolls = random.ints(n, 1, 5).boxed().toList();''','''        int[] frequency = new int[6];
        for (int roll : rolls) frequency[roll - 1]++;
        var probabilities = new ArrayList<Float>();
        for (int count : frequency) probabilities.add((float) count / n);
        return new Result(probabilities);''',[('IntegerDivision','(float) count / n','(float) (count / n)'),('ReverseFaces','return new Result(probabilities);','return new Result(probabilities.reversed());')],['Các lượt là int theo mã tham khảo; tính tần suất từ số lần đếm thay vì dùng số thập phân sai trong ví dụ.'])
    make('tcp-2206-phuong-sai','''        int n = random.nextInt(4, 15);
        var numbers = random.ints(n, -40, 41).boxed().toList();''','''        int sum = numbers.stream().mapToInt(Integer::intValue).sum();
        double mean = (double) sum / n;
        double squared = 0;
        for (int number : numbers) squared += (number - mean) * (number - mean);
        return new Result(sum, (float) mean, (float) (squared / n));''',[('SampleVariance','squared / n','squared / (n - 1)'),('StandardDeviation','(float) (squared / n)','(float) Math.sqrt(squared / n)')],['Theo đề dùng cổng 2206; thứ tự n rồi n số int, phương sai chia n theo mã tham khảo.'])
    make('tcp-807-doi-chieu-va-bien-thien','''        int offset = random.nextInt(-30, 30);
        String numbers = offset + "," + (offset + 4) + "," + (offset + 4) + "," + (offset + 3) + "," + (offset + 8);''','''        int[] values = Arrays.stream(numbers.split(",")).mapToInt(Integer::parseInt).toArray();
        int previous = 0, turns = 0, variation = 0;
        for (int index = 1; index < values.length; index++) {
            int delta = values[index] - values[index - 1];
            int direction = Integer.signum(delta);
            if (direction == 0) continue;
            if (previous != 0 && previous != direction) turns++;
            previous = direction;
            variation += Math.abs(delta);
        }
        return new Result(turns, variation);''',[('ResetOnPlateau','if (direction == 0) continue;','if (direction == 0) { previous = 0; continue; }'),('SignedVariation','Math.abs(delta)','delta')],['Giữ cổng 807 theo đề; hiệu bằng 0 không tạo hướng mới.'])
    make('tcp-2207-dao-nguoc-doan-dai-k','''        int k = random.nextInt(3, 8);
        String list = random.ints(2 * k + 2, -20, 21).mapToObj(Integer::toString).collect(java.util.stream.Collectors.joining(","));''','''        String[] values = list.split(",");
        var output = new StringJoiner(",");
        for (int start = 0; start < values.length; start += k) {
            for (int index = Math.min(start + k, values.length) - 1; index >= start; index--) output.add(values[index]);
        }
        return new Result(output.toString());''',[('DropTail','start < values.length','start + k <= values.length'),('SkipFirstChunk','int start = 0','int start = k')])
    for slug,base,hexadecimal in [('he-co-so-8-va-16',8,True),('he-co-so-2-va-16',2,True),('he-co-so-2',2,False)]:
        expression=f'Integer.toString(number, {base})'
        suffix=' + ";" + Integer.toString(number, 16).toUpperCase(Locale.ROOT)' if hexadecimal else ''
        make('tcp-2207-'+slug,'        int number = 16 * random.nextInt(1, 2048) + random.nextInt(10, 16);',f'        return new Result({expression}{suffix});',
             [('WrongBase',expression,'Integer.toString(number, 10)'),('ShiftNumber',expression,f'Integer.toString(number + 1, {base})')],
             ['Một UTF chứa hai biểu diễn, phân tách bằng dấu chấm phẩy theo ví dụ và mã.'] if base==8 else [])


def chars():
    make('tcp-1606-loai-bo-nguyen-am','        String input = "bcaeiou" + "bcdfghjklmnpqrstvwxyz".charAt(random.nextInt(20));','        return new Result(input.replaceAll("[aeiou]", ""));',[('OnlyVowels','[aeiou]','[^aeiou]'),('KeepU','[aeiou]','[aeio]')])
    make('tcp-1606-ten-mien-dung','        String domains = "z" + random.nextInt(1000) + ".edu, ptit.vn, abc.edu.vn, a.edu";','''        var selected = Arrays.stream(domains.split(",")).map(String::trim).filter(domain -> domain.endsWith(".edu"));
        return new Result(selected.collect(java.util.stream.Collectors.joining(", ")));''',[('ContainsEdu','domain.endsWith','domain.contains'),('SortSelected','selected.collect','selected.sorted().collect')])
    make('tcp-2208-loc-ky-tu','        String input = "ba!aZb " + random.nextInt(10) + "Q";','        return new Result(input.chars().filter(Character::isLetter).distinct().mapToObj(Character::toString).collect(java.util.stream.Collectors.joining()));',[('KeepDigits','Character::isLetter','Character::isLetterOrDigit'),('KeepDuplicates','.distinct()','')])
    make('tcp-2208-sap-xep-chuoi','        String input = "zeta  beta Zebra apple word" + random.nextInt(100);','''        String[] words = input.strip().split("\\\\s+");
        Arrays.sort(words);
        return new Result(String.join(" ", words));''',[('IgnoreCase','Arrays.sort(words)','Arrays.sort(words, String.CASE_INSENSITIVE_ORDER)'),('ReverseOrder','Arrays.sort(words)','Arrays.sort(words, Comparator.reverseOrder())')],['Mỗi thông điệp là một dòng; kết quả cách nhau bởi một dấu cách.'])
    make('tcp-2208-dem-so-lan-xuat-hien','        String input = "baB2bb aa22!" + random.nextInt(10);','''        var frequency = new LinkedHashMap<Integer, Integer>();
        input.chars().filter(Character::isLetterOrDigit).forEach(value -> frequency.merge(value, 1, Integer::sum));
        var result = new StringBuilder();
        frequency.forEach((value, count) -> {
            if (count > 1) result.appendCodePoint(value).append(':').append(count).append(',');
        });
        return new Result(result.toString());''',[('SortKeys','new LinkedHashMap','new TreeMap'),('IncludeSingles','count > 1','count >= 1')],['Xuất theo thứ tự xuất hiện đầu tiên và có dấu phẩy cuối theo ví dụ.'])
    make('tcp-2208-tim-tu-dai-nhat','        String input = "short  " + "abcdefghijklmnopqrst".substring(0, random.nextInt(10, 20)) + " end";','''        String longest = "";
        for (String word : input.strip().split("\\\\s+")) if (word.length() > longest.length()) longest = word;
        return new Result(longest, Integer.toString(input.indexOf(longest)));''',[('OneBased','input.indexOf(longest)','input.indexOf(longest) + 1'),('FindShortest','word.length() > longest.length()','longest.isEmpty() || word.length() < longest.length()')],['Nếu hòa, lấy từ đầu tiên; chỉ số tính từ 0.'],compares={'index':'int'})
    make('tcp-2208-loc-ky-tu-thanh-hai-chuoi','        String input = "t#Y@z" + random.nextInt(100) + "!x";','''        var lettersDigits = new StringBuilder();
        var specials = new StringBuilder();
        input.codePoints().forEach(value -> (Character.isLetterOrDigit(value) ? lettersDigits : specials).appendCodePoint(value));
        return new Result(lettersDigits.toString(), specials.toString());''',[('IgnoreDigits','Character.isLetterOrDigit','Character.isLetter'),('ReverseOutputs','lettersDigits.toString(), specials.toString()','specials.toString(), lettersDigits.toString()')])
    make('tcp-2208-sap-xep-theo-do-dai','        String input = "zebra  apple b a " + "short word".substring(random.nextInt(1,5));','''        String[] words = input.strip().split("\\\\s+");
        Arrays.sort(words, Comparator.comparingInt(String::length));
        return new Result(String.join(", ", words));''',[('SortLexically','Comparator.comparingInt(String::length)','Comparator.naturalOrder()'),('BreakTiesLexically','Comparator.comparingInt(String::length)','Comparator.comparingInt(String::length).thenComparing(Comparator.naturalOrder())')])
    make('tcp-2208-nen-rle','        String input = "hello  a" + "b".repeat(random.nextInt(2, 13)) + "c book";','''        var result = new StringJoiner(" ");
        for (String word : input.strip().split("\\\\s+")) {
            String reversed = new StringBuilder(word).reverse().toString();
            var encoded = new StringBuilder();
            int start = 0;
            while (start < reversed.length()) {
                int end = start + 1;
                while (end < reversed.length() && reversed.charAt(end) == reversed.charAt(start)) end++;
                encoded.append(reversed.charAt(start));
                if (end - start > 1) encoded.append(end - start);
                start = end;
            }
            result.add(encoded.toString());
        }
        return new Result(result.toString());''',[('DoNotReverse','new StringBuilder(word).reverse().toString()','word'),('PrintOne','end - start > 1','end - start >= 1')])

if __name__=='__main__':
    {'tcp-data': data, 'tcp-char': chars}[sys.argv[1]]()
