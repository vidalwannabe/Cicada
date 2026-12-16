"""Compare XML trees after expanding Cicada's shared blocks and design values."""
from pathlib import Path
import subprocess
import sys
import xml.etree.ElementTree as ET

ROOT = Path(__file__).resolve().parents[1]
RES = Path("app/src/main/res")


def resource(path, revision):
    if revision:
        return ET.fromstring(subprocess.check_output(
            ["git", "show", f"{revision}:{path}"], cwd=ROOT
        ))
    return ET.parse(ROOT / path).getroot()


def expanded(path, revision, tokens):
    def visit(node):
        if node.tag == "include" and node.get("layout", "").startswith("@layout/player_"):
            include = RES / (node.get("layout")[1:] + ".xml")
            block = resource(include, revision)
            assert block.tag == "merge" and len(node.attrib) == 1, include
            for child in block:
                yield from visit(child)
        else:
            attrs = sorted((k, tokens.get(v, v)) for k, v in node.attrib.items())
            yield node.tag, attrs, (node.text or "").strip()
            for child in node:
                yield from visit(child)
            yield "/" + node.tag

    return list(visit(resource(path, revision)))


def main(revision):
    tokens = {f"@{item.tag}/{item.get('name')}": item.text
              for item in resource(RES / "values/cicada_design.xml", None)}
    paths = subprocess.check_output(
        ["git", "ls-tree", "-r", "--name-only", revision, "--", str(RES)], cwd=ROOT, text=True
    )
    # About was redesigned separately from the player refactor.
    about = {"dialog_about.xml", "fragment_about.xml", "fragment_about_inner.xml"}
    layouts = [
        path for path in map(Path, paths.splitlines())
        if path.parent.name.startswith("layout") and path.suffix == ".xml" and path.name not in about
    ]
    assert layouts
    for path in layouts:
        old = expanded(path, revision, {})
        new = expanded(path, None, tokens)
        if old != new:
            raise SystemExit(f"{path} differs from {revision}")
    print(f"{len(layouts)} layouts match {revision} (view types, hierarchy, text and attributes)")


if __name__ == "__main__":
    main(sys.argv[1] if len(sys.argv) > 1 else "22b64a8e622f")
