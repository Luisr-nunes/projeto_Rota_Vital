#!/usr/bin/env python3
"""Consolida as N execuções de JVM do BenchmarkFEFO em CSV + tabela Markdown + gráfico.

Uso: python3 consolidar.py <pasta com run*.txt> <pasta de saída das evidências> <pasta do gráfico>
Mesmo formato do doc/evidencias/aed-u2/benchmark_aed.csv (mediana das medianas entre JVMs;
variacao_entre_execucoes = maior mediana / menor mediana).
"""
import csv
import glob
import math
import os
import statistics as st
import sys
from collections import defaultdict

import matplotlib

matplotlib.use("Agg")
import matplotlib.pyplot as plt

raw_dir, ev_dir, gr_dir = sys.argv[1:4]
os.makedirs(ev_dir, exist_ok=True)
os.makedirs(gr_dir, exist_ok=True)

LISTA = "ListaFEFO (lista encadeada)"
HEAP = "FilaFEFO (min-heap)"

tempos = defaultdict(list)  # (grupo, operacao, n, ops) -> [(med, p95, min)]
mems = defaultdict(list)  # (grupo, n) -> [bytes/elem]
ordem_ops = []
for arq in sorted(glob.glob(os.path.join(raw_dir, "run*.txt"))):
    for linha in open(arq, encoding="utf-8"):
        p = linha.strip().split(";")
        if p[0] == "TEMPO":
            _, g, op, n, ops, med, p95, mn, _reps = p
            k = (g, op, int(n), int(ops))
            tempos[k].append((float(med), float(p95), float(mn)))
            if (g, op) not in ordem_ops:
                ordem_ops.append((g, op))
        elif p[0] == "MEM" and "mem" in os.path.basename(arq) and int(p[2]) >= 100000:  # n pequeno fica dentro do ruído do GC/JIT
            mems[(p[1], int(p[2]))].append(float(p[3]))

njvm = max(len(v) for v in tempos.values())
linhas = []
for (g, op, n, ops), v in tempos.items():
    meds = [x[0] for x in v]
    med = st.median(meds)
    linhas.append({
        "grupo": g, "operacao": op, "n": n, "ops_por_execucao": ops,
        "mediana_ms": med,
        "p95_ms": st.median([x[1] for x in v]),
        "minimo_ms": min(x[2] for x in v),
        "ns_por_op": med * 1e6 / ops,
        "variacao_entre_execucoes": max(meds) / min(meds) if min(meds) > 0 else 1.0,
        "execucoes_jvm": len(v),
    })
linhas.sort(key=lambda r: (r["n"], 0 if r["grupo"] == LISTA else 1,
                           ordem_ops.index((r["grupo"], r["operacao"]))))

csv_path = os.path.join(ev_dir, "benchmark_fefo_y4.csv")
with open(csv_path, "w", newline="", encoding="utf-8") as f:
    w = csv.writer(f)
    w.writerow(["grupo", "operacao", "n", "ops_por_execucao", "mediana_ms", "p95_ms",
                "minimo_ms", "ns_por_op", "variacao_entre_execucoes", "execucoes_jvm"])
    for r in linhas:
        w.writerow([r["grupo"], r["operacao"], r["n"], r["ops_por_execucao"],
                    f'{r["mediana_ms"]:.6f}', f'{r["p95_ms"]:.6f}', f'{r["minimo_ms"]:.6f}',
                    f'{r["ns_por_op"]:.2f}', f'{r["variacao_entre_execucoes"]:.2f}', r["execucoes_jvm"]])

mem_path = os.path.join(ev_dir, "memoria_fefo_y4.csv")
with open(mem_path, "w", newline="", encoding="utf-8") as f:
    w = csv.writer(f)
    w.writerow(["grupo", "n", "bytes_por_elemento", "execucoes_jvm"])
    for (g, n), v in sorted(mems.items(), key=lambda kv: (kv[0][1], kv[0][0])):
        w.writerow([g, n, f"{st.median(v):.2f}", len(v)])

# ---- expoente empírico: ajuste log-log de mediana_ms x n (n >= 5000) ----
def serie(g, op):
    return sorted((r["n"], r["mediana_ms"]) for r in linhas if r["grupo"] == g and r["operacao"] == op)


def expoente(pts, nmin=5000, nmax=10**9):
    pts = [(n, t) for n, t in pts if nmin <= n <= nmax and t > 0]
    xs = [math.log(n) for n, _ in pts]
    ys = [math.log(t) for _, t in pts]
    mx, my = sum(xs) / len(xs), sum(ys) / len(ys)
    return sum((x - mx) * (y - my) for x, y in zip(xs, ys)) / sum((x - mx) ** 2 for x in xs)


exps = {(g, op): expoente(serie(g, op)) for g, op in ordem_ops}
exps_a = {(g, op): expoente(serie(g, op), 5000, 20000) for g, op in ordem_ops}
exps_b = {(g, op): expoente(serie(g, op), 20000, 100000) for g, op in ordem_ops}

# ---- tabela Markdown (n = 1k, 10k, 100k em ns/op + expoente) ----
def ns(g, op, n):
    for r in linhas:
        if r["grupo"] == g and r["operacao"] == op and r["n"] == n:
            return r["ns_por_op"], r["variacao_entre_execucoes"]
    return None, None


def fmt(v):
    if v is None:
        return "-"
    return f"{v:,.0f}".replace(",", ".") if v >= 100 else f"{v:.1f}"


md = ["| Estrutura | Operação | ns/op em n=1k | n=10k | n=100k | Expoente 5k–100k* | 5k–20k | 20k–100k |",
      "| :--- | :--- | ---: | ---: | ---: | ---: | ---: | ---: |"]
for g, op in ordem_ops:
    cel = []
    for n in (1000, 10000, 100000):
        v, var = ns(g, op, n)
        cel.append(fmt(v) + (" ⚠" if var and var > 1.5 else ""))
    md.append(f"| {g} | {op} | {cel[0]} | {cel[1]} | {cel[2]} | {exps[(g, op)]:.2f} | "
              f"{exps_a[(g, op)]:.2f} | {exps_b[(g, op)]:.2f} |")
md.append("")
md.append("\\* inclinação do ajuste log-log do tempo total (mediana_ms) contra n, usando n ≥ 5.000. "
          "Para n operações: ≈1 → O(n) total (O(1) por operação); ≈1,1 → O(n log n); ≈2 → O(n²). "
          "⚠ = variação entre JVMs acima de 1,5×.")
md.append("")
md.append("| Estrutura | bytes retidos por bolsa (n=100k) | (n=1M) |")
md.append("| :--- | ---: | ---: |")
for g in (LISTA, HEAP):
    vs = [st.median(mems[(g, n)]) if (g, n) in mems else None for n in (100000, 1000000)]
    md.append(f"| {g} | " + " | ".join("-" if v is None else f"{v:.1f}" for v in vs) + " |")
md.append("")
md.append("Memória medida em JVMs dedicadas (`BenchmarkFEFO mem`, `-XX:+UseSerialGC`). A contagem por `Runtime` tem resolução limitada "
          "(com G1 o nó da lista aparece entre 20 e 24 B e o heap pode sair negativo a 100k); use como ordem de grandeza. "
          "Teórico: nó da lista = 12 B de cabeçalho + 2 referências de 4 B, alinhado a 8 = 24 B; heap = 4 B por referência × capacidade do array (1,0–1,5 × n).")
tab_path = os.path.join(ev_dir, "tabela_fefo_y4.md")
open(tab_path, "w", encoding="utf-8").write("\n".join(md) + "\n")

# ---- gráfico ----
casos = [
    ("inserir n (ordem aleatoria)", "Inserção — ordem aleatória"),
    ("inserir n (ordem FEFO crescente", "Inserção — ordem FEFO crescente\n(pior p/ lista, melhor p/ heap)"),
    ("inserir n (ordem FEFO inversa", "Inserção — ordem FEFO inversa\n(melhor p/ lista, pior p/ heap)"),
    ("alocar n", "Alocar n (esvaziar)"),
]
fig, axs = plt.subplots(2, 2, figsize=(11, 8))
for ax, (chave, titulo) in zip(axs.flat, casos):
    for g, cor, mk in ((LISTA, "#d1495b", "o"), (HEAP, "#00798c", "s")):
        op = next(o for gg, o in ordem_ops if gg == g and o.startswith(chave))
        pts = serie(g, op)
        ax.plot([p[0] for p in pts], [p[1] for p in pts], marker=mk, color=cor,
                label=f"{g.split(' (')[0]} (expoente {exps[(g, op)]:.2f})")
    ns_ref = [1000, 100000]
    ref1 = serie(HEAP, next(o for gg, o in ordem_ops if gg == HEAP and o.startswith(chave)))[0]
    ax.plot(ns_ref, [ref1[1] * (x / ref1[0]) ** 2 for x in ns_ref], ls=":", color="gray", label="referência n²")
    ax.plot(ns_ref, [ref1[1] * (x / ref1[0]) for x in ns_ref], ls="--", color="gray", label="referência n")
    ax.set_xscale("log")
    ax.set_yscale("log")
    ax.set_title(titulo, fontsize=10)
    ax.set_xlabel("n (bolsas)")
    ax.set_ylabel("tempo total (ms)")
    ax.grid(True, which="both", alpha=0.25)
    ax.legend(fontsize=7)
fig.suptitle("Y4 — ListaFEFO (lista encadeada) vs FilaFEFO (min-heap): tempo total para n operações", fontsize=11)
fig.tight_layout()
png = os.path.join(gr_dir, "benchmark_fefo_y4.png")
fig.savefig(png, dpi=140)

print("jvms:", njvm)
print("csv:", csv_path, len(linhas), "linhas")
for (g, op), e in exps.items():
    print(f"{e:5.2f}  {g.split(' (')[0]:10s} {op}")
print(open(tab_path, encoding="utf-8").read())
