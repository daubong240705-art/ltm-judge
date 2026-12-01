import argparse
import collections
import copy
import html
import json
from pathlib import Path
import re


ROOT = Path(__file__).resolve().parents[1]
EXTERNAL = ROOT / "sources/external"
INVENTORY = ROOT / "problems/_inventory.json"
REPORT = ROOT / "docs/EXTERNAL_IMPORT.md"

VARIANTS = {
    "TCP_BYTE_RAW": "tcp-byte", "TCP_CHARACTER": "tcp-char",
    "TCP_DATA": "tcp-data", "TCP_OBJECT": "tcp-object",
    "UDP_DATA": "udp-text", "UDP_STRING": "udp-text", "UDP_OBJECT": "udp-object",
    **{f"RMI_{kind}": f"rmi-{kind.lower()}" for kind in ("BYTE", "CHARACTER", "DATA", "OBJECT")},
    **{f"WS_{kind}": f"ws-{kind.lower()}" for kind in ("CHARACTER", "DATA", "OBJECT")},
}
PORTS = {"TCP": {1604, 1605, 1606, 2206, 2207, 2208, 2209},
         "UDP": {2207, 2208, 2209}, "RMI": {1099, 1100}, "WS": {8080}}

DUPLICATES = {
    701: "TbzkNfL3", 702: "4XNRzWzl", 705: "HyHAk4P5", 721: "CVkVQheX", 802: "wAKCZwjj",
    803: "CvlqJmaa", 914: "doW5fnkq", 915: "mhUhFT2v", 931: "uWKK8u3W", 932: "NRVwBVvx",
    933: "QABGDFxd", 938: "4MpxJ947", 981: "PpWEQ6F0", 983: "151GNZvT", 989: "TdOpiEAP",
    994: "BDF0CKv5", 996: "UsLuWWET", 1319: "L7A2NPQU", 1320: "1mPMIkGJ",
    1335: "KkihaRAB", 1337: "ADu6zRYE",
}
TITLES = {
    600: "Lọc tên miền .edu", 700: "Tổng dãy số phân tách bằng dấu gạch đứng",
    704: "Dãy con tăng ngặt dài nhất không cần liên tiếp", 800: "Tổng và tích của hai số nguyên",
    917: "Khôi phục tên và số lượng laptop", 918: "Chuẩn hóa thông tin khách hàng TCP.Customer",
    961: "Ghép dãy số thành số lớn nhất", 988: "Tổng, trung bình và phương sai của dãy số",
    1411: "Tổng các số nguyên trong danh sách", 1422: "Xoay phải theo mã ASCII của ký tự đầu",
    1428: "Nhóm từ theo số nguyên âm và sắp theo từ điển", 1433: "Sắp nhân viên theo ngày bắt đầu làm việc",
    1439: "Lọc khách có tổng chi tiêu trên 5000 và ít nhất 5 giao dịch",
    1511: "Tổng kiểm các byte không dấu theo modulo 256", 1521: "Giá trị nhỏ nhất, lớn nhất và tổng",
    1522: "Trung bình, phân vị 95 và số phần tử trên trung bình", 1531: "Che email, số điện thoại và token",
    1541: "Tính lại giá sau chiết khấu", 1542: "Viết hoa mã và xếp loại GPA",
    1811: "Tổng tại vị trí nguyên tố và XOR toàn dãy", 1821: "Tổng doanh thu và nhóm có doanh thu cao nhất",
    1822: "Trung bình cắt biên và độ lệch chuẩn", 1831: "Lọc giao dịch rủi ro cao",
    1832: "Ba cụm hai từ phổ biến nhất", 1841: "Tính giá sau chiết khấu, thuế và phí",
    1842: "Chuẩn hóa mã sinh viên và xếp loại GPA", 1921: "Vị trí các đỉnh cục bộ",
    1922: "Trung bình, độ lệch chuẩn và phân vị 95", 1941: "Phân tầng xử lý SLA ticket",
}
NEAR = {600: "n6Ag5dA", 700: "PUh9Ki1", 917: "PoFyczA9", 918: "6Tw3qHNF",
        961: "RiRH8wfk", 988: "1pKJUCce", 1411: "hnVAHv3I", 1422: "YDcPHFgN",
        1428: "32He7sZg", 1433: "vewbvojZ", 1439: "lgKj7lIF"}
NVBANGG = dict(zip(
    "TCP_CHARACTER1 TCP_BYTE_RAW1 TCP_BYTE_RAW2 TCP_CHARACTER2 TCP_DATA1 UDP_DATA1 UDP_STRING1 "
    "TCP_DATA2 TCP_OBJECT1 TCP_OBJECT2 UDP_DATA2 UDP_STRING2 UDP_OBJECT1 UDP_OBJECT2 WS_DATA1 RMI_BYTE1 "
    "RMI_BYTE2 RMI_CHARACTER1 RMI_CHARACTER2 WS_DATA2 WS_CHARACTER1 WS_CHARACTER2 WS_OBJECT1 WS_OBJECT2 "
    "RMI_DATA1 RMI_DATA2 RMI_OBJECT1".split(),
    (600, 701, 702, 721, 800, 802, 803, 914, 917, 918, 931, 932, 933, 938, 961, 1319,
     1320, 1335, 1337, 1411, 1422, 1428, 1433, 1439, 1921, 1922, 1941), strict=True))
MANHVU = (994, 915, 996, 917, "iv00Hrq6", "JQCO3izC", "LFACr5Bi", "i0EVI2TB", "ctRfIejL",
          "PY43T66m", "sBQjqANT", "2jS1DTpU", "vewbvojZ")


def text_only(raw):
    return " ".join(html.unescape(re.sub(r"<[^>]+>", " ", raw)).split())


def main(check):
    current = json.loads(INVENTORY.read_text(encoding="utf-8"))
    inventory = copy.deepcopy(current)
    by_code = {code: row for row in inventory for code in row["qcodes"]}
    by_id = {row["id"]: row for row in inventory}
    seen = set()
    counts = collections.Counter()
    rows = []
    master = {}

    def add(path, ref, kind, target, raw):
        source = {"file": path.relative_to(ROOT).as_posix(), "ref": ref}
        reason = ""
        if kind not in VARIANTS:
            outcome, identity, reason = "Loại", "—", f"Biến thể `{kind}` ngoài phạm vi."
        elif isinstance(target, str):
            row = by_code[target]
            identity, outcome = row["id"], "Trùng"
        elif target in DUPLICATES:
            row = by_code[DUPLICATES[target]]
            identity, outcome = row["id"], "Trùng"
        else:
            protocol = kind.split("_")[0]
            match = re.search(r"(?:cổng\s+|:)(\d{4,5})(?!\d)", text_only(raw), re.I)
            port = int(match[1]) if match else 1099 if protocol == "RMI" else None
            if port is None:
                raise ValueError(f"Không xác định được cổng: {source}")
            variant = VARIANTS[kind]
            identity = f"{variant}-jnp-{target}"
            reason = (f"Cổng {port} ngoài danh sách cổng Exam Server được phép mở." if port not in PORTS[protocol]
                      else "Chưa có bộ chấm được kiểm chứng qua Exam Server.")
            if target in NEAR:
                reason += f" Gần `{by_code[NEAR[target]]['id']}` nhưng khác hợp đồng giao tiếp hoặc yêu cầu xử lý."
            if identity not in by_id:
                row = {"id": identity, "title": TITLES[target], "qcodes": [], "sources": [],
                       "protocol": protocol, "variant": variant, "port": port, "service": None,
                       "model": None, "flow": [], "task": TITLES[target], "examples": [], "knowledge": [],
                       "difficulty": master[target]["level"].lower(), "has_reference_solution": None,
                       "issues": [], "scope": "later" if protocol in {"RMI", "WS"} else "v1", "status": "draft",
                       "draftReason": reason}
                inventory.append(row)
                by_id[identity] = row
            row = by_id[identity]
            outcome = "Trùng" if identity in seen else "Mới"
        if outcome != "Loại":
            seen.add(identity)
            if source not in row["sources"]:
                row["sources"].append(source)
        counts[outcome] += 1
        rows.append(f"| `{path.parent.name}/{path.name}` | `{ref}` | {outcome} | `{identity}` | {reason} |")

    for name in ("master_jnp_questions_bank.json", "all_jnp_public_questions.json"):
        path = EXTERNAL / "dbpshit-client" / name
        for question in json.loads(path.read_text(encoding="utf-8")):
            code = question["code"]
            if name.startswith("master"):
                master[code] = question
            elif any(question[field] != master[code][field] for field in ("description", "protocolType")):
                raise ValueError(f"Hai bản {question['alias']} không còn cùng nội dung.")
            add(path, question["alias"], question["protocolType"], code, question["description"])

    path = EXTERNAL / "nvbangg-DBPTIT/README.md"
    sections = re.split(r"^## `([A-Z_]+\d+)`[^\n]*\n", path.read_text(encoding="utf-8"), flags=re.M)
    for ref, raw in zip(sections[1::2], sections[2::2], strict=True):
        add(path, ref, ref.rstrip("0123456789"), NVBANGG.get(ref), raw)

    path = EXTERNAL / "manhvu-CODE/README.md"
    sections = re.split(r"^### (\d+)\. ([^\n]*)\n", path.read_text(encoding="utf-8"), flags=re.M)
    for number, label, raw in zip(sections[1::3], sections[2::3], sections[3::3], strict=True):
        target = MANHVU[int(number) - 1]
        kind = master[target]["protocolType"] if isinstance(target, int) else next(
            kind for kind, variant in VARIANTS.items() if variant == by_code[target]["variant"])
        add(path, f"{number}. {label}", kind, target, raw)

    if len(rows) != 193:
        raise ValueError(f"Số bản ghi nguồn thay đổi: {len(rows)}")
    summary = f"{len(rows)} bản ghi: {counts['Mới']} đề mới, {counts['Trùng']} bản ghi trùng, {counts['Loại']} bản ghi bị loại."
    report = "\n".join([
        "# Đối chiếu nguồn đề bên ngoài", "", summary, "",
        "Đối chiếu yêu cầu xử lý, cổng, định dạng và model. Mã JNP chỉ dùng để định vị nguồn; mã trong ví dụ không phải mã định danh đề.",
        "Đề giống thuật toán nhưng khác cổng hoặc hợp đồng model không bị gộp. Với RMI không ghi cổng: dùng registry 1099 theo cấu hình dự án.",
        "Đề WS nguồn ngoài ghi cổng 2221 giữ cổng gốc và ở trạng thái nháp; không thêm listener.", "",
        "| Tệp nguồn | Mục | Kết luận | ID ngân hàng | Ghi chú khi nhập |", "|---|---|---|---|---|", *rows, "",
    ])
    expected = json.dumps(inventory, ensure_ascii=False, indent=2) + "\n"
    if check:
        if inventory != current or report != REPORT.read_text(encoding="utf-8"):
            raise SystemExit("Inventory hoặc báo cáo chưa khớp kết quả đối chiếu.")
    else:
        INVENTORY.write_text(expected, encoding="utf-8", newline="\n")
        REPORT.write_text(report, encoding="utf-8", newline="\n")
    print(summary)


if __name__ == "__main__":
    parser = argparse.ArgumentParser()
    parser.add_argument("--check", action="store_true")
    main(parser.parse_args().check)
