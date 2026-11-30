# Benchmark Y4 — ListaFEFO × FilaFEFO

Harness da análise de complexidade (`doc/aed-y4-complexidade.md`). Fica fora de `src/main/java`, então não
entra no `mvn package` nem no CI (mesma ideia do `BenchmarkAED`).

## Como rodar (a partir de `rotavital/`)

```bash
mvn -q -DskipTests package                       # gera target/classes com as classes reais
mkdir -p /tmp/y4 && javac -cp target/classes -d /tmp/y4 scripts/benchmark-aed/BenchmarkFEFO.java

# 3 JVMs independentes (cada uma leva vários minutos: a inserção da lista é O(n²))
mkdir -p /tmp/y4/raw
for i in 1 2 3; do
  java -Xms1g -Xmx2g -cp /tmp/y4:target/classes BenchmarkFEFO > /tmp/y4/raw/run$i.txt
done

# consolida (mediana das medianas) em CSV + tabela + gráfico (requer python3 + matplotlib)
python3 scripts/benchmark-aed/consolidar_y4.py /tmp/y4/raw ../doc/evidencias/aed-y4 ../doc/graficos/aed-y4
```

Se quiser uma rodada rápida, passe `leve` como argumento: pula as duas inserções quadráticas da lista em
n = 100.000 (cerca de 80 s e 40 s por execução).

## O que é medido

| Estrutura | Operações |
| :--- | :--- |
| `ListaFEFO` (lista encadeada ordenada) | `inserir` em 3 ordens (aleatória, FEFO crescente = pior caso, FEFO inversa = melhor caso), `removerPrimeira` ×n, `primeira` ×n |
| `FilaFEFO` (min-heap) | `inserir` nas mesmas 3 ordens (crescente = melhor, inversa = pior), `alocar` ×n, `peek` ×n |

- n = 1k, 2k, 5k, 10k, 20k, 50k, 100k; dados sintéticos com semente 42 (mesma ordem de validade → coleta → id das duas classes).
- Aquecimento (≥ 2 execuções e ≥ 300 ms, no máximo 3 s) e depois 3 a 31 repetições (as que couberem em ~2 s), com `System.nanoTime()`; mediana, p95 e mínimo.
- Memória: bytes retidos pela estrutura por bolsa (`Runtime.totalMemory − freeMemory` após GC, sem contar as bolsas).
- Anti-otimização: cada execução devolve um acumulador que vai para um campo `volatile`.
- Limites: uma thread, sem JMH, sem banco/Spring/HTTP.
