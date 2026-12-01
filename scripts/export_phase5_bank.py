from collections import Counter
from create_phase5_tcp import bank, dump, original, put, root
import json
from pathlib import Path

def main():
    entries=[]
    counts=Counter()
    rows=['# Kiểm chứng ngân hàng đề','','| Đề | Variant | Trạng thái | Lý do / kết quả |','|---|---|---|---|']
    for id,entry in bank.items():
        if entry['scope']!='v1': continue
        folder=root/id
        path=folder/'metadata.json'
        meta={**entry,**json.loads(path.read_text(encoding='utf-8'))}
        statement=original(meta)
        if statement: meta['originalStatement']=statement
        dump(path,meta)
        status=meta['status']
        report=Path('docs/verify')/(id+'.md')
        text=report.read_text(encoding='utf-8')
        assert f'- Trạng thái: `{status}`' in text,id
        outcome=text.split('\n\n')[2]
        if status!='draft':
            assert 'Chuẩn 10/10 (4 public, 6 hidden)' in outcome,id
            assert len(json.loads((folder/'tests/public.json').read_text(encoding='utf-8')))==4,id
            assert len(list((folder/'solutions/wrong').glob('*/expected.json')))>=2,id
        else: outcome=meta['draftReason']
        counts[status]+=1
        entries.append(meta)
        rows.append('| '+' | '.join(v.replace('|','\\|').replace('\n',' ') for v in (id,meta['variant'],status,outcome))+' |')
    assert len(entries)==59
    put(root/'_bank.json', '[\n'+',\n'.join(json.dumps(item,ensure_ascii=False,separators=(',',':')) for item in entries)+'\n]\n')
    rows.extend(['',f'**Tổng:** {counts["published"]} published, {counts["verified"]} verified, {counts["draft"]} draft.',
                 '', 'Bảng lấy kết quả mới nhất của từng đề từ `docs/verify/`; có thể tổng hợp sau khi chạy lại một lô hoặc một ID.'])
    put(Path('docs/VERIFY_REPORT.md'),'\n'.join(rows)+'\n')
    print(f'{len(entries)} v1: {counts["published"]} published, {counts["verified"]} verified, {counts["draft"]} draft')

if __name__=='__main__': main()
