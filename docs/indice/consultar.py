"""Retorna uma ficha ou um símbolo, sem carregar o código no contexto do agente."""
import argparse
import hashlib
from pathlib import Path
import re
import sys

parser = argparse.ArgumentParser(description=__doc__)
parser.add_argument("arquivo", help="Nome sem extensão ou sufixo do caminho")
parser.add_argument("simbolo", nargs="?", help="Parte do nome de uma declaração")
parser.add_argument("--resumo", action="store_true")
args = parser.parse_args()
root = Path(__file__).resolve().parents[2]
doc = Path(__file__).with_name("fichas.md").read_text()
entries = re.split(r'^<a id="[^"]+"></a>\n## ', doc, flags=re.M)[1:]
query = args.arquivo.removesuffix(".kt").strip("/") + ".kt"
matches = [entry for entry in entries if ("/" + entry.splitlines()[0]).endswith("/" + query)]
if len(matches) != 1:
    choices = "\n".join(entry.splitlines()[0] for entry in matches)
    sys.exit("Especifique o caminho completo entre as opções\n" + choices if matches else "Arquivo ausente nas fichas.")
entry = matches[0]
name, _, description, _, source, *body = entry.splitlines()
path, stamp = re.fullmatch(r"\[Fonte\]\(\.\./\.\./(.*?)\) · `([a-f0-9]+)`", source).groups()
file = root / path
if not file.is_file() or hashlib.sha256(file.read_bytes()).hexdigest()[:12] != stamp:
    sys.exit(f"Ficha desatualizada para {name}. Confira a fonte e regenere o índice.")
print(path, description, sep="\n")
if args.simbolo:
    lines = [line for line in body if re.match(r"^- \d", line) and args.simbolo.lower() in line.split("(")[0].lower()]
    if not lines:
        sys.exit("Símbolo ausente na ficha. Verifique funções locais na fonte.")
    print(*lines, sep="\n")
elif not args.resumo:
    print(re.sub(r"\[([^\]]+)\]\(#[^)]+\)", r"\1", "\n".join(body)).rstrip())
