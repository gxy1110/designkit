#!/usr/bin/env python3
"""Check the local template, generate the reviewable API baseline, compile real snippets."""
import argparse
import difflib
import json
import os
from pathlib import Path
import re
import subprocess
import tempfile
import textwrap
import xml.etree.ElementTree as ET

ROOT = Path(__file__).resolve().parents[1]
CAT = ROOT / "catalog/src/main/java/dev/daji/designkit/catalog"
UI = ROOT / "components/src/main/java/dev/daji/designkit/ui"
THEME = ROOT / "core/src/main/java/dev/daji/designkit/core/theme/DkTheme.kt"
BASELINE = ROOT / "api/designkit.json"


def read(path):
    return path.read_text(encoding="utf-8")


def require(ok, message):
    if not ok:
        raise SystemExit(message)


def signatures(text):
    # Public top-level Dk functions use one declaration per line. Balance callbacks
    # and default calls to avoid truncating (T) -> Unit and nested defaults.
    for match in re.finditer(r"^fun (?:<[^>]+>\s*)?(?:\w+\.)?(Dk\w+)\(", text, re.M):
        depth = 1
        for i in range(match.end(), len(text)):
            depth += (text[i] == "(") - (text[i] == ")")
            if not depth:
                yield match[1], " ".join(text[match.start():i + 1].split())
                break
        else:
            raise ValueError("Unbalanced signature " + match[1])


def resources(module):
    def values(folder):
        path = ROOT / module / "src/main/res" / folder / "strings.xml"
        items = ET.parse(path).findall("string")
        result = {node.attrib["name"]: node.text or "" for node in items}
        require(len(items) == len(result), f"Duplicate resource in {path}")
        return result
    en, zh = values("values"), values("values-zh-rCN")
    require(en.keys() == zh.keys(), f"{module} locale mismatch: {en.keys() ^ zh.keys()}")
    for key in en:
        fmt = lambda s: sorted(re.findall(r"%\d+\$[dsf]", s))
        require(en[key] and zh[key] and fmt(en[key]) == fmt(zh[key]), f"Invalid {module}:{key}")
    return en


def inspect():
    for module in ("app", "components"):
        resources(module)
    translations = resources("catalog")
    names = {}
    for source in sorted(UI.glob("Dk*.kt")) + [THEME]:
        for name, sig in signatures(read(source)):
            names.setdefault(name, []).append(sig)
    catalog = read(CAT / "DkCatalog.kt")
    previews = read(CAT / "Showcase.kt") + read(CAT / "ExtraPreviews.kt")
    icons = read(CAT / "CatalogIcons.kt")
    entries = {}
    for block in re.findall(r"^    DkCatalogEntry\(\n(.*?)^    \),", catalog, re.M | re.S):
        key, name = (re.search(k + r' = "([^"]+)"', block)[1] for k in ("id", "name"))
        require(key not in entries and name not in entries.values(), "Duplicate " + key)
        require(name in names, "Missing function " + name)
        require(re.search('"' + re.escape(key) + r'"(?:, "[^"]+")* ->', previews), "Missing preview " + key)
        require('"' + key + '"' in icons, "Missing icon " + key)
        for field in ("titleRes", "descriptionRes"):
            res = re.search(field + r" = R.string.(\w+)", block)
            require(res and res[1] in translations, f"Missing {field} for {key}")
        entries[key] = name
    snippets = [textwrap.dedent(s).strip() for s in re.findall(r'snippet = """(.*?)""".trimIndent', catalog, re.S)]
    require(len(entries) == len(snippets) == catalog.count("    DkCatalogEntry(\n") > 0, "Catalog parse/count mismatch")
    for name, code in zip(entries.values(), snippets):
        require(name + "(" in code, "Unrelated snippet for " + name)
    version = re.search(r'versionName = "([^"]+)"', read(ROOT / "app/build.gradle.kts"))[1]
    tokens = [x.strip() for x in read(UI / "DkTokens.kt").splitlines()
              if x.strip() and not x.strip().startswith(("package ", "import ", "/"))]
    return {"version": version, "catalog": entries, "functions": names, "tokens": tokens}, snippets


def compile_examples(snippets, skill, offline):
    source = """package dev.daji.designkit.examples

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import dev.daji.designkit.ui.*
import dev.daji.designkit.core.theme.*
"""
    for i, code in enumerate(snippets):
        source += f"\n@Composable private fun Example{i}() {{\n{textwrap.indent(code, '    ')}\n}}\n"
    sources = [source]
    for path in [ROOT / "README.md"] + ([skill / "references/page-recipes.md"] if skill else []):
        code = "\n".join(re.findall(r"\x60{3}kotlin\n(.*?)\x60{3}", read(path), re.S))
        require("@Composable" in code, f"No examples in {path}")
        sources.append("package dev.daji.designkit.examples\n" + code)
    if skill:
        sources.extend(read(p) for p in sorted((skill / "examples").glob("*.kt")))
    folder = ROOT / "app/src/test/java"
    folder.mkdir(parents=True, exist_ok=True)
    with tempfile.TemporaryDirectory(prefix="examples_", dir=folder) as temp:
        for i, code in enumerate(sources):
            (Path(temp) / f"ExampleSource{i}.kt").write_text(code, encoding="utf-8")
        wrapper = ROOT / ("gradlew.bat" if os.name == "nt" else "gradlew")
        subprocess.run([str(wrapper), ":app:compileDebugUnitTestKotlin"] + (["--offline"] if offline else []),
                       cwd=ROOT, check=True)


if __name__ == "__main__":
    parser = argparse.ArgumentParser()
    parser.add_argument("--write", action="store_true", help="Refresh baseline after reviewing API changes")
    parser.add_argument("--compile", action="store_true", help="Compile snippets as temporary test sources")
    parser.add_argument("--offline", action="store_true")
    parser.add_argument("--skill", type=Path, help="Also compile trusted local skill examples")
    args = parser.parse_args()
    data, snippets = inspect()
    expected = json.dumps(data, ensure_ascii=False, indent=2, sort_keys=True) + "\n"
    if args.write:
        BASELINE.parent.mkdir(exist_ok=True)
        BASELINE.write_text(expected, encoding="utf-8")
    elif expected != read(BASELINE):
        print("".join(difflib.unified_diff(read(BASELINE).splitlines(True), expected.splitlines(True))))
        raise SystemExit("API changed. Review and run python scripts/verify.py --write, then sync the skill.")
    if args.compile:
        compile_examples(snippets, args.skill, args.offline)
    print(f"OK: {len(data['catalog'])} entries, {len(data['functions'])} public Dk functions, three locale pairs.")
