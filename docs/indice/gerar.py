"""Gera fichas locais a partir do mapa e da árvore sintática Kotlin. Execute na raiz."""
from collections import defaultdict
from hashlib import sha256
from pathlib import Path
import os
import re
import subprocess

base = Path("docs/indice")
cache = Path(os.getenv("GRADLE_USER_HOME", Path.home() / ".gradle")) / "caches/modules-2/files-2.1"
sources = sorted(Path("app/src").rglob("*.kt"))
jars = []
for artifact in ["kotlin-compiler-embeddable", "kotlin-stdlib", "kotlin-reflect", "kotlin-script-runtime", "kotlinx-coroutines-core-jvm"]:
    group, version = ("org.jetbrains.kotlinx", "1.10.1") if artifact.startswith("kotlinx") else ("org.jetbrains.kotlin", "2.3.0")
    jar = next((cache / group / artifact / version).glob(f"*/{artifact}-{version}.jar"), None)
    if not jar:
        raise SystemExit(f"Ausente no cache local: {artifact} {version}")
    jars.append(str(jar))

descriptions = {}
for line in Path("docs/mapa.md").read_text().splitlines():
    if line.startswith("## "):
        section = line[3:]
    match = re.match(r"^- `(.+?\.kt)` — (.+)", line)
    if match:
        variant = {"Testes": "test", "Galeria": "debug"}.get(section, "main")
        key = Path("app/src") / variant / "java/com/vidalwannabe/cicada" / match[1]
        if key in descriptions:
            raise SystemExit(f"Duplicado no mapa: {key}")
        descriptions[key] = match[2]
missing = set(sources) ^ descriptions.keys()
if missing:
    raise SystemExit(f"Revisar mapa antes de gerar: {missing}")

cmd = ["java", "-cp", os.pathsep.join(jars), base / "Declaracoes.java", *sources]
data = subprocess.check_output(cmd, text=True)
packages, imports, decls = {}, defaultdict(dict), defaultdict(list)
owners = defaultdict(set)
for line in data.splitlines():
    kind, *fields = line.split("\t")
    if kind == "F":
        path = Path(fields[0])
        packages[path] = fields[1]
    elif kind == "I":
        name, alias = fields
        imports[path][name] = alias or name.split(".")[-1]
    else:
        name, label, first, last, refs = fields
        decls[path].append((name, label, first, last, refs.split()))
        if "." not in name:
            owners[packages[path] + "." + name].add(path)

# Só associe nomes de topo sem ambiguidade. Uma referência textual não prova execução.
edges = defaultdict(lambda: defaultdict(set))
reverse = defaultdict(set)
for path in sources:
    scope = defaultdict(set)
    for full, targets in owners.items():
        pkg, short = full.rsplit(".", 1)
        if full in imports[path]:
            scope[imports[path][full]].update(targets)
        elif pkg == packages[path] or pkg + ".*" in imports[path]:
            scope[short].update(targets)
    for _, _, _, _, refs in decls[path]:
        for ref in refs:
            if len(scope[ref]) != 1:
                continue
            target = next(iter(scope[ref]))
            if target != path and (ref[0].isupper() or len(ref) >= 6):
                edges[path][target].add(ref)
                reverse[target].add(path)

def short(path):
    return str(path).split("/cicada/")[-1]

def anchor(path):
    return (path.parts[2] + "-" + short(path)[:-3].replace("/", "-")).lower()

def link(path):
    return f"[{path.stem}](#{anchor(path)})"

out = ["# Fichas Kotlin do Cicada", "",
       "Geradas por `python3 docs/indice/gerar.py` na raiz. [Índice](../mapa.md) · [Fluxos](../fluxos.md).",
       "Cada faixa de linhas cobre uma declaração, incluindo anotações. As referências são pistas sintáticas, sem resolução de tipos. Consulte o código para confirmar a execução.", ""]
for path in sources:
    digest = sha256(path.read_bytes()).hexdigest()[:12]
    out.extend([f'<a id="{anchor(path)}"></a>', f"## {path.parts[2]}/{short(path)}", "",
                descriptions[path], "", f"[Fonte](../../{path}) · `{digest}`", ""])
    for name, label, first, last, refs in decls[path]:
        owner = name.rpartition(".")[0]
        span = first if first == last else first + "–" + last
        out.append(f"- {span} `{owner + '.' if owner else ''}{label}`")
    if edges[path]:
        out.extend(["", "### Referências prováveis", ""])
        for target, names in sorted(edges[path].items()):
            out.append(f"- {link(target)} via `{' · '.join(sorted(names))}`")
    for variant, title in [("main", "Referenciado por"), ("test", "Testes relacionados"), ("debug", "Prévia")]:
        related = [link(p) for p in sorted(reverse[path]) if p.parts[2] == variant]
        if related:
            out.extend(["", f"**{title}** " + ", ".join(related)])
    out.append("")
(base / "fichas.md").write_text("\n".join(out))
print(len(sources), "fichas,", sum(map(len, decls.values())), "declarações")
