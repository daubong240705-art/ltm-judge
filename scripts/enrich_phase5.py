from create_phase5_tcp import *
starts={
 'tcp-2206-tong-cac-so-nguyen-to':('            int sum = Arrays.stream','    private static boolean prime'),
 'tcp-2207-phep-toan-co-ban':('            int left = first',None),
 'tcp-2208-hieu-cua-hai-tap-ky-tu':('            for (int index',None),
 'tcp-2209-san-pham-tinh-giam-gia-theo-gia':('            long integer',None),
 'udp-2207-tong-cac-chu-so':('            int sum = parts','    private static void send'),
 'udp-2209-san-pham':('            String[] words =',None),
}
for id,(start,helper) in starts.items():
    item=bank[id]; folder=root/id
    client=(folder/'solutions/reference/Main.java').read_text(encoding='utf8')
    body=client[:client.index(start)].replace('System.getenv("SELFTEST_ID")','System.getenv().getOrDefault("SELFTEST_ID", "studentCode;qCode")')
    put(folder/'starter/Main.java',body+'            throw new UnsupportedOperationException("Chưa xử lý dữ liệu.");\n        }\n    }\n'+(client[client.index(helper):] if helper and id.startswith('udp') else '}\n'))
    path=folder/'metadata.json'; meta={**item,**json.loads(path.read_text(encoding='utf8'))}
    meta['originalStatement']=original(item)
    meta['statement']=f"Giao tiếp {item['protocol']} cổng {item['port']} bằng giao thức {item['variant']}. Gửi `{'；' if item['protocol']=='UDP' else ''}studentCode;qCode`. {item['task']} Gửi kết quả theo thứ tự và định dạng trong đề, rồi đóng socket.".replace('；',';')
    meta['assumptions']=['GIẢ ĐỊNH: Dữ liệu server luôn dài đúng 23 byte với mẫu hiện tại; phản hồi kết thúc tại EOF.'] if id.startswith('tcp-2206') else []
    meta['hints']=['Đọc đúng kiểu và thứ tự mô tả trong đề.',item['task'],'Gửi kết quả rồi đóng socket.']
    if id.startswith('udp'): meta['hints'].insert(1,'Giữ nguyên requestId khi phản hồi.' + (' Tách đúng 8 byte đầu.' if item['variant']=='udp-object' else ''))
    assert meta['originalStatement'],id
    dump(path,meta)
id='tcp-1606-dao-nguoc-chuoi'; item=bank[id]; folder=root/id
reason='Thiếu qCode trong đề gốc; mã tham khảo dùng cổng 1605 và UTF, không khớp cổng 1606 và luồng ký tự của đề.'
dump(folder/'metadata.json',{**item,'version':'1','originalStatement':original(item),'statement':'Kết nối TCP cổng 1606 bằng luồng ký tự; nhận một chuỗi, đảo thứ tự ký tự và gửi lại. Chưa chốt định danh do tài liệu không cung cấp qCode phù hợp.','assumptions':[],'hints':[],'draftReason':reason})
for path in root.glob('*/**/*.java'):
    old=path.read_text(encoding='utf8'); new=old.replace('"\\s+"','"\\\\s+"')
    if new!=old: put(path,new)
