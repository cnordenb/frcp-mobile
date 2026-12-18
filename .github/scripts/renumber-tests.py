import itertools
import re
import subprocess
import sys
from pathlib import Path

ROOT = Path(subprocess.run(["git", "rev-parse", "--show-toplevel"], capture_output=True, text=True).stdout.strip())
TESTS = ROOT / "app/src/test/java"
SUITE = TESTS / "net/frcp/app/AllTests.kt"
DOC = ROOT / "documentation/TESTS.md"
CONTENTS = "## Table of contents per category"
CATEGORIES = [
    "Functional completeness & correctness tests:",
    "Accessibility tests:",
    "Maintainability tests:",
]
TEST = re.compile(r"@Test(?:\([^)]*\))?\s+fun\s+(?:t(\d+)_)?(\w+)\s*\(")
STUB = "TO WRITE"
ENTRY = re.compile(r"## Test (\d+)\n")
LISTED = re.compile(r"- \[Test (\d+)\]\(#test-\d+\): (.*)$")


def read(path):
    return path.read_text(encoding="utf-8").replace("\r\n", "\n")


def write(path, text):
    path.write_text(text, encoding="utf-8", newline="\n")


def unimported(names, imports):
    return [n for n in names if n not in imports]


def check_imported(names, imports):
    missing = unimported(names, imports)
    if missing:
        sys.exit("AllTests.kt lists classes it does not import: " + ", ".join(missing))


def suite_files():
    text = read(SUITE)
    imports = dict((i.split(".")[-1], i) for i in re.findall(r"^import (net\.frcp\.app\.[\w.]+)$", text, re.M))
    names = re.findall(r"^\s+(\w+)::class,", text, re.M)
    check_imported(names, imports)
    return [TESTS / (imports[n].replace(".", "/") + ".kt") for n in names]


def indent_of(line):
    return len(line) - len(line.lstrip())


def next_text_line(lines, n):
    return next((line for line in lines[n + 1:] if line.strip()), None)


def stands_alone(lines, n, indent):
    following = next_text_line(lines, n)
    return following is None or indent_of(following) <= indent


def closes(chunk):
    return sum(line.count("{") - line.count("}") for line in chunk) <= 0


def ends_at(lines, start, n, indent):
    chunk = lines[start:n + 1]
    return closes(chunk) if any("{" in line for line in chunk) else stands_alone(lines, n, indent)


def last_line(lines, start):
    indent = indent_of(lines[start])
    ends = (n for n in range(start, len(lines)) if ends_at(lines, start, n, indent))
    return next(ends, len(lines) - 1)


def def_line(lines, name):
    return next(n for n, line in enumerate(lines) if re.search(r"\bfun\s+" + name + r"\s*\(", line))


def first_annotated(lines, at):
    above = list(itertools.takewhile(lambda line: line.strip().startswith("@"), reversed(lines[:at])))
    return at - len(above)


def span(first, last):
    return f"lines {first + 1}-{last + 1}" if last > first else f"line {first + 1}"


def residence(path, text, name):
    lines = text.split("\n")
    at = def_line(lines, name)
    first = first_annotated(lines, at)
    return f"`{path.relative_to(ROOT).as_posix()}`, {span(first, last_line(lines, at))}"


def test_record(path, old, method, number, width):
    name = f"t{number:0{width}d}_{method}"
    return {"path": path, "old": old and int(old), "method": method, "number": number, "name": name}


def numbered(files):
    found = [(path, m.group(1), m.group(2)) for path in files for m in TEST.finditer(read(path))]
    width = max(3, len(str(len(found))))
    return [test_record(path, old, method, n, width) for n, (path, old, method) in enumerate(found, 1)]


def in_file(tests, path):
    return [t for t in tests if t["path"] == path]


def rename_all(text, tests):
    for t in tests:
        text = re.sub(r"\bfun\s+(?:t\d+_)?" + t["method"] + r"\s*\(", "fun " + t["name"] + "(", text, count=1)
    return text


def renumber_file(path, tests):
    mine = in_file(tests, path)
    text = rename_all(read(path), mine)
    write(path, text)
    for t in mine:
        t["residence"] = residence(path, text, t["name"])


def renumber_code(files):
    tests = numbered(files)
    for path in files:
        renumber_file(path, tests)
    return tests


def old_entries(body):
    blocks = re.split(r"(?m)^(?=## Test \d+$)", body)
    return {int(ENTRY.match(b).group(1)): b for b in blocks if ENTRY.match(b)}


def category_of(line, current):
    return line if line in CATEGORIES else current


def categorised(lines):
    category = None
    for line in lines:
        category = category_of(line, category)
        yield category, line


def old_contents(body):
    pairs = ((category, LISTED.match(line)) for category, line in categorised(body.split("\n")))
    return {int(m.group(1)): (category, m.group(2)) for category, m in pairs if m}


def words(method):
    return re.sub(r"([a-z0-9])([A-Z])", r"\1 \2", method).lower()


def entry(t, entries):
    block = entries.get(t["old"])
    if block is None:
        fields = ["Purpose", "Assertion expectation", "Origin"]
        block = "## Test 0\n\n### File residence:\nx\n\n" + "".join(f"### {f}:\n{STUB}\n\n" for f in fields)
    block = re.sub(r"\A## Test \d+", f"## Test {t['number']}", block)
    block = re.sub(r"(### File residence:\n).*", lambda m: m.group(1) + t["residence"], block, count=1)
    return block.rstrip("\n") + "\n"


def describe(t, listed):
    category, t["text"] = listed.get(t["old"], (None, words(t["method"])))
    return category


def classify(tests, listed):
    described = [(t, describe(t, listed)) for t in tests]
    return {t["path"]: category for t, category in described if category}


def listing(tests, by_class, category):
    return [
        f"- [Test {t['number']}](#test-{t['number']}): {t['text']}"
        for t in tests if by_class.get(t["path"], CATEGORIES[0]) == category
    ]


def contents(tests, by_class):
    out = []
    for category in CATEGORIES:
        out += [category, ""] + listing(tests, by_class, category) + [""]
    return out


def new_numbers(tests, entries):
    return [t["number"] for t in tests if t["old"] not in entries]


def rewrite_doc(tests):
    head, body = read(DOC).split(CONTENTS, 1)
    entries = old_entries(body)
    by_class = classify(tests, old_contents(body))
    out = [head.rstrip("\n"), "", CONTENTS, ""] + contents(tests, by_class) + [entry(t, entries) for t in tests]
    write(DOC, "\n".join(out).rstrip("\n") + "\n")
    return new_numbers(tests, entries)


def moved_count(tests):
    return sum(1 for t in tests if t["old"] != t["number"])


def report_new(new):
    if new:
        print(f"Write the fields marked {STUB} in documentation/TESTS.md for: " + ", ".join(f"Test {n}" for n in new))


def main():
    tests = renumber_code(suite_files())
    new = rewrite_doc(tests)
    print(f"{len(tests)} tests, {moved_count(tests)} renumbered.")
    report_new(new)


main()
