"""Kiểm tra Markdown của các đề đã xuất bản bằng thư viện chuẩn."""

import json
import re
import sys
import unicodedata
from collections import Counter
from pathlib import Path


PROBLEMS = Path(__file__).resolve().parents[1] / "problems"
IP = re.compile(r"\d+\.\d+\.\d+\.\d+")
CODE = re.compile(r"^```[^\n]*\n.*?^```[ \t]*$|(`+)[^\n]+?\1", re.M | re.S)
HTML = re.compile(r"<!--|<![A-Za-z\[]|<\?|</?[A-Za-z][\w:-]*(?:\s[^<>]*)?\s*/?>")
SPLIT_WORD = re.compile(
    r"(?<=[^\W\d_])[ \t]+(?:[\u0300-\u036f]|(?:ức|ợc|ưới|ưỡng|ể|ử|ỏi)\b)"
    r"|\b(?:ti\s+ếp|đ\s+ịnh|nh\s+ận|g\s+ửi|k\s+ết|d\s+ữ|y\s+êu)\b",
    re.I,
)


def inspect_statement(metadata):
    statement = metadata.get("statementMarkdown")
    if not isinstance(statement, str) or not statement.strip():
        return ["Thiếu statementMarkdown"]

    errors = []
    port = metadata.get("port")
    if not isinstance(port, int) or not re.search(
        rf"(?:\bcổng\s+`?{port}`?\b|:{port}(?=/))", statement, re.I
    ):
        errors.append(f"Thiếu cổng đúng: {port}")
    if IP.search(statement):
        errors.append("Chứa địa chỉ IP")
    original_codes = [
        code for code in metadata.get("qcodes", []) if code.casefold() in statement.casefold()
    ]
    if original_codes:
        errors.append(f"Chứa qCode gốc: {', '.join(original_codes)}")

    prose = CODE.sub("\n", statement)
    if HTML.search(prose):
        errors.append("Chứa HTML thô")
    match = SPLIT_WORD.search(unicodedata.normalize("NFC", prose))
    if match:
        errors.append(f"Nghi lỗi tách dấu: {match.group().strip()!r}")
    return errors


def main():
    totals = Counter()
    print(f"{'Đề':58} | {'Kết quả':8} | Chi tiết")
    print("-" * 91)
    for path in sorted(PROBLEMS.glob("*/metadata.json")):
        try:
            metadata = json.loads(path.read_text(encoding="utf-8-sig"))
            if metadata["status"] != "published":
                totals["skipped"] += 1
                continue
            totals["published"] += 1
            errors = inspect_statement(metadata)
        except (UnicodeError, ValueError, OSError, KeyError, TypeError, AttributeError) as error:
            errors = [f"Metadata không hợp lệ: {error}"]
        totals["failed" if errors else "passed"] += 1
        result = "Lỗi" if errors else "Đạt"
        print(f"{path.parent.name:58} | {result:8} | {'; '.join(errors) or '—'}")

    print("-" * 91)
    print(
        f"Tổng: {totals['published']} đề published | {totals['passed']} đạt | "
        f"{totals['failed']} lỗi | {totals['skipped']} bỏ qua"
    )
    if not totals["published"]:
        print("Không tìm thấy đề published để kiểm tra.")
    return int(bool(totals["failed"]) or not totals["published"])


if __name__ == "__main__":
    if hasattr(sys.stdout, "reconfigure"):
        sys.stdout.reconfigure(encoding="utf-8")
    sys.exit(main())
