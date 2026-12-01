"""Check the flow schema subset used by this repository."""

import json
import re
import sys
from decimal import Decimal
from pathlib import Path


ROOT = Path(__file__).resolve().parents[1]
KEYWORDS = set("""
    $schema $defs $ref type const enum required properties additionalProperties
    minimum maximum minLength maxLength pattern minItems maxItems prefixItems items
    allOf anyOf oneOf not if then else
""".split())
TYPES = {
    "object": lambda value: isinstance(value, dict),
    "array": lambda value: isinstance(value, list),
    "string": lambda value: isinstance(value, str),
    "integer": lambda value: type(value) is int or (
        isinstance(value, Decimal) and value == value.to_integral_value()
    ),
    "number": lambda value: type(value) in (int, Decimal),
    "boolean": lambda value: type(value) is bool,
    "null": lambda value: value is None,
}


def reject_constant(token):
    raise ValueError(f"Hằng JSON không hợp lệ: {token}")


def load_json(path):
    return json.loads(path.read_text(encoding="utf-8"), parse_float=Decimal,
                      parse_constant=reject_constant)


def resolve(root, ref):
    if not ref.startswith("#/"):
        raise ValueError(f"Không hỗ trợ tham chiếu: {ref}")
    target = root
    for part in ref[2:].split("/"):
        target = target[part.replace("~1", "/").replace("~0", "~")]
    return target


def check_schema(rule, root):
    if not isinstance(rule, dict):
        raise ValueError("Schema con phải là một đối tượng")
    unsupported = rule.keys() - KEYWORDS
    if unsupported:
        raise ValueError(f"Từ khóa schema chưa hỗ trợ: {', '.join(sorted(unsupported))}")
    if "$ref" in rule:
        resolve(root, rule["$ref"])
    if "pattern" in rule:
        re.compile(rule["pattern"])
    if type(rule.get("additionalProperties", True)) is not bool:
        raise ValueError("Chỉ hỗ trợ additionalProperties dạng boolean")
    for keyword in ("$defs", "properties"):
        for child in rule.get(keyword, {}).values():
            check_schema(child, root)
    for keyword in ("allOf", "anyOf", "oneOf", "prefixItems"):
        for child in rule.get(keyword, []):
            check_schema(child, root)
    for keyword in ("if", "then", "else", "not", "items"):
        if keyword in rule:
            check_schema(rule[keyword], root)


def equal(value, expected):
    if TYPES["number"](value) and TYPES["number"](expected):
        return value == expected
    return type(value) is type(expected) and value == expected


def validate(value, rule, root, path="$"):
    def nested(child):
        return validate(value, child, root, path)

    errors = []
    if "$ref" in rule:
        errors.extend(nested(resolve(root, rule["$ref"])))
    if "type" in rule:
        kinds = rule["type"] if isinstance(rule["type"], list) else [rule["type"]]
        if not any(TYPES[kind](value) for kind in kinds):
            return [f"{path}: cần kiểu {' hoặc '.join(kinds)}"]
    if "const" in rule and not equal(value, rule["const"]):
        errors.append(f"{path}: cần giá trị {rule['const']!r}")
    if "enum" in rule and not any(equal(value, option) for option in rule["enum"]):
        errors.append(f"{path}: giá trị ngoài enum {rule['enum']!r}")
    if isinstance(value, dict):
        properties = rule.get("properties", {})
        for key in rule.get("required", []):
            if key not in value:
                errors.append(f"{path}.{key}: thiếu trường bắt buộc")
        for key, item in value.items():
            if key in properties:
                errors.extend(validate(item, properties[key], root, f"{path}.{key}"))
            elif rule.get("additionalProperties") is False:
                errors.append(f"{path}.{key}: trường không được phép")
    limits = ()
    if isinstance(value, list):
        limits = (len(value), "minItems", "maxItems")
        prefix = rule.get("prefixItems", [])
        for index, item in enumerate(value):
            child = prefix[index] if index < len(prefix) else rule.get("items")
            if child is not None:
                errors.extend(validate(item, child, root, f"{path}[{index}]"))
    elif isinstance(value, str):
        limits = (len(value), "minLength", "maxLength")
        if "pattern" in rule and not re.search(rule["pattern"], value):
            errors.append(f"{path}: không khớp mẫu {rule['pattern']!r}")
    elif TYPES["number"](value):
        limits = (value, "minimum", "maximum")
    if limits:
        measure, lower, upper = limits
        if lower in rule and measure < rule[lower]:
            errors.append(f"{path}: nhỏ hơn {lower}={rule[lower]}")
        if upper in rule and measure > rule[upper]:
            errors.append(f"{path}: lớn hơn {upper}={rule[upper]}")
    for child in rule.get("allOf", []):
        errors.extend(nested(child))
    for keyword in ("anyOf", "oneOf"):
        if keyword not in rule:
            continue
        branches = [nested(child) for child in rule[keyword]]
        matches = branches.count([])
        if matches == 0:
            errors.append(f"{path}: không khớp nhánh nào của {keyword}")
            errors.extend(dict.fromkeys(error for branch in branches for error in branch))
        elif keyword == "oneOf" and matches != 1:
            errors.append(f"{path}: khớp {matches} nhánh của oneOf, cần đúng một nhánh")
    if "not" in rule and not nested(rule["not"]):
        forbidden = rule["not"].get("required")
        detail = f" (trường: {', '.join(forbidden)})" if forbidden else ""
        errors.append(f"{path}: khớp điều kiện bị cấm{detail}")
    if "if" in rule:
        branch = "else" if nested(rule["if"]) else "then"
        errors.extend(nested(rule.get(branch, {})))
    return errors


def main():
    schema_path = ROOT / "judge/schema/flow.schema.json"
    try:
        schema = load_json(schema_path)
        check_schema(schema, schema)
    except (OSError, ValueError, TypeError, KeyError, re.error) as error:
        print(f"LỖI {schema_path.relative_to(ROOT).as_posix()}: {error}", file=sys.stderr)
        return 1
    print(f"OK {schema_path.relative_to(ROOT).as_posix()}: JSON hợp lệ")
    flows = sorted(ROOT.glob("problems/*/flow.json"))
    if not flows:
        print("Không tìm thấy problems/*/flow.json", file=sys.stderr)
        return 1
    passed = 0
    for path in flows:
        name = path.relative_to(ROOT).as_posix()
        try:
            errors = validate(load_json(path), schema, schema)
        except (OSError, ValueError, TypeError, KeyError, RecursionError) as error:
            errors = [str(error)]
        if errors:
            print(f"LỖI {name}:\n  " + "\n  ".join(errors), file=sys.stderr)
        else:
            print(f"OK {name}")
            passed += 1
    print(f"{passed}/{len(flows)} flow khớp schema.")
    return 0 if passed == len(flows) else 1


if __name__ == "__main__":
    sys.exit(main())
