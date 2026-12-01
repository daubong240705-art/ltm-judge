import argparse
import json
import re
import sys
from collections import Counter
from pathlib import Path


INVENTORY = Path(__file__).resolve().parents[1] / 'problems' / '_inventory.json'
REQUIRED = set('id title qcodes sources protocol variant port service model flow task examples '
               'knowledge difficulty has_reference_solution issues scope status'.split())
VARIANTS = {
    'TCP': {'tcp-byte', 'tcp-data', 'tcp-char', 'tcp-object'},
    'UDP': {'udp-text', 'udp-object'},
    'RMI': {'rmi-byte', 'rmi-character', 'rmi-data', 'rmi-object'},
    'WS': {'ws-data', 'ws-character', 'ws-object'},
}


def validate(items):
    if not isinstance(items, list) or not items:
        raise ValueError('Danh mục phải là mảng không rỗng.')
    errors = []
    ids, qcodes, sources = set(), set(), set()
    for index, item in enumerate(items, 1):
        if not isinstance(item, dict) or (missing := REQUIRED - item.keys()):
            detail = ', '.join(sorted(missing)) if isinstance(item, dict) else 'không phải object'
            errors.append(f'Mục {index}: thiếu trường hoặc sai cấu trúc: {detail}')
            continue
        problem_id = item['id']
        prefix = item['protocol'].lower() if isinstance(item['protocol'], str) else ''
        service = item['service']
        stem = f"{prefix}-{str(service or item['port']).lower()}-"
        external = isinstance(problem_id, str) and isinstance(item['variant'], str) and re.fullmatch(
            rf"{re.escape(item['variant'])}-jnp-\d+", problem_id)
        if not isinstance(problem_id, str) or not re.fullmatch(r'[a-z0-9]+(?:-[a-z0-9]+)+', problem_id) or not (problem_id.startswith(stem) or external):
            errors.append(f'Mục {index}: ID sai định dạng: {problem_id!r}')
        else:
            if problem_id in ids:
                errors.append(f'{problem_id}: ID bị trùng.')
            ids.add(problem_id)
        if item['variant'] not in VARIANTS.get(prefix.upper(), ()):
            errors.append(f'{problem_id}: variant không khớp giao thức.')
        scope = 'v1' if prefix in {'tcp', 'udp'} else 'later'
        if item['scope'] != scope or item['status'] not in {'draft', 'verified', 'published'}:
            errors.append(f'{problem_id}: scope hoặc status không hợp lệ.')
        if type(item['port']) is not int or not 1 <= item['port'] <= 65535:
            errors.append(f'{problem_id}: cổng không hợp lệ.')
        pending_import = external and item['status'] == 'draft' and bool(item.get('draftReason'))
        if (scope == 'v1' and service is not None) or (scope == 'later' and not service and not pending_import):
            errors.append(f'{problem_id}: service không khớp phạm vi.')
        for field in ('title', 'task'):
            if not isinstance(item[field], str) or not item[field].strip():
                errors.append(f'{problem_id}: {field} phải là chuỗi không rỗng.')
        for field in ('sources', 'flow', 'qcodes', 'examples', 'knowledge', 'issues'):
            required_items = field == 'sources' or field in {'flow', 'knowledge'} and not pending_import
            if not isinstance(item[field], list) or (required_items and not item[field]):
                errors.append(f'{problem_id}: {field} không phải danh sách hợp lệ.')
        if isinstance(item['sources'], list):
            for source in item['sources']:
                if not isinstance(source, dict) or not all(isinstance(source.get(key), str) and source[key].strip() for key in ('file', 'ref')):
                    errors.append(f'{problem_id}: thiếu tệp hoặc vị trí nguồn.')
                    continue
                key = (source['file'], source['ref'])
                if key in sources:
                    errors.append(f'{problem_id}: vị trí nguồn được đếm hai lần: {key}.')
                sources.add(key)
        if isinstance(item['qcodes'], list):
            for code in item['qcodes']:
                if not isinstance(code, str) or not re.fullmatch(r'[A-Za-z0-9]+', code):
                    errors.append(f'{problem_id}: qCode không hợp lệ: {code!r}.')
                    continue
                if code in qcodes:
                    errors.append(f'{problem_id}: qCode bị trùng: {code}.')
                qcodes.add(code)
        flow = item['flow']
        if isinstance(flow, list) and flow:
            if flow[-1] != {'dir': 'close'} or not all(
                isinstance(step, dict) and step.get('dir') in {'S->C', 'C->S'} and step.get('type')
                for step in flow[:-1]
            ):
                errors.append(f'{problem_id}: luồng không hợp lệ hoặc thiếu bước đóng.')
            elif scope == 'v1' and (len(flow) < 4 or flow[0]['dir'] != 'C->S'
                                   or flow[1]['dir'] != 'S->C' or flow[-2]['dir'] != 'C->S'):
                errors.append(f'{problem_id}: thiếu bước nhận đề hoặc trả kết quả.')
    if errors:
        raise ValueError('\n'.join(errors))


def counts(items):
    return (Counter(source['file'] for item in items for source in item['sources']),
            Counter(item['variant'] for item in items), Counter(item['scope'] for item in items))


def markdown(items):
    by_source, by_variant, by_scope = counts(items)
    source_ids = {source: index for index, source in enumerate(sorted(by_source), 1)}
    lines = ['# Danh mục đề INT1433', '',
             f'**{by_source.total()} lượt đề trong {len(by_source)} tài liệu; {len(items)} đề sau gộp** '
             f'({by_scope["v1"]} v1, {by_scope["later"]} để sau).', '',
             'Không tính mục lục, mẫu đăng nhập và các bước cài đặt thành đề. Cột “Đề chung” đếm '
             'các lượt có bản tương đương ở một nguồn khác; mỗi nhóm trùng chỉ tính một lần ở tổng sau gộp.', '',
             '| Nguồn | Tài liệu | Lượt thô | Đề riêng | Đề chung |', '|---:|---|---:|---:|---:|']
    for source, index in source_ids.items():
        shared = sum(len(item['sources']) > 1 for item in items if any(ref['file'] == source for ref in item['sources']))
        lines.append(f'| {index} | {source} | {by_source[source]} | {by_source[source] - shared} | {shared} |')
    lines += ['', '## Theo biến thể', '', '| Biến thể | Số đề |', '|---|---:|']
    lines += [f'| `{variant}` | {number} |' for variant, number in sorted(by_variant.items())]
    lines += ['', '## Toàn bộ đề', '',
              'Có lời giải = có mã tham khảo phù hợp về bài toán, không phải đã chạy đạt. “Dòng” chỉ dòng trong bản trích tại `sources/raw/`.', '',
              '| ID | Tên | Biến thể | Cổng | Nguồn và vị trí | Lời giải | Issue | Scope | Status |',
              '|---|---|---|---:|---|---|---:|---|---|']
    for item in items:
        refs = '; '.join(f'#{source_ids[ref["file"]]} {ref["ref"]}' for ref in item['sources'])
        solution = 'Có' if item['has_reference_solution'] else 'Không'
        lines.append(f'| `{item["id"]}` | {item["title"]} | `{item["variant"]}` | {item["port"]} | {refs} | '
                     f'{solution} | {len(item["issues"])} | `{item["scope"]}` | `{item["status"]}` |')
    return '\n'.join(lines)


def main():
    if hasattr(sys.stdout, 'reconfigure'):
        sys.stdout.reconfigure(encoding='utf-8')
        sys.stderr.reconfigure(encoding='utf-8')
    parser = argparse.ArgumentParser(description='Kiểm tra và thống kê danh mục đề.')
    parser.add_argument('--markdown', action='store_true', help='In bảng Markdown đầy đủ.')
    args = parser.parse_args()
    try:
        items = json.loads(INVENTORY.read_text(encoding='utf-8'))
        validate(items)
    except (OSError, ValueError) as error:
        print(f'Lỗi danh mục: {error}', file=sys.stderr)
        return 1
    if args.markdown:
        print(markdown(items))
        return 0
    by_source, by_variant, by_scope = counts(items)
    for label, counter in [('Theo nguồn (lượt thô)', by_source), ('Theo biến thể', by_variant), ('Theo phạm vi', by_scope)]:
        print(f'{label}:')
        for name, number in sorted(counter.items()):
            print(f'  {name}: {number}')
    print(f'Tổng: {by_source.total()} lượt thô / {len(items)} đề sau gộp.')
    print('Hợp lệ: ID duy nhất, đủ trường bắt buộc, không trùng vị trí nguồn.')
    return 0


if __name__ == '__main__':
    raise SystemExit(main())
