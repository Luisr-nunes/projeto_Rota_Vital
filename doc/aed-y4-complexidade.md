# Y4 — Análise de complexidade (Big-O) com medição empírica: ListaFEFO × FilaFEFO

Compara as duas implementações da regra FEFO (First-Expired, First-Out) que existem em
`rotavital/src/main/java/com/hemorede/algoritmos/`:

| Versão | Classe | Estrutura | Origem |
| :--- | :--- | :--- | :--- |
| **A** | `ListaFEFO` | lista simplesmente encadeada mantida em ordem de validade (inserção ordenada) | AED AV2, espelho do C (`malloc`/`free`) |
| **B** | `FilaFEFO` | min-heap (`java.util.PriorityQueue`) | usada pelo `IndiceEstoque` (8 filas, uma por tipo sanguíneo, segundo o relatório U2) |

As duas usam o mesmo critério de ordem (validade, depois coleta mais antiga, depois menor id; nulos por último),
então são intercambiáveis. Medição no formato de `doc/evidencias/aed-u2` (CSV + tabela + gráfico).

- Evidências: [`doc/evidencias/aed-y4/benchmark_fefo_y4.csv`](evidencias/aed-y4/benchmark_fefo_y4.csv),
  [`memoria_fefo_y4.csv`](evidencias/aed-y4/memoria_fefo_y4.csv), [`tabela_fefo_y4.md`](evidencias/aed-y4/tabela_fefo_y4.md)
- Gráfico: [`doc/graficos/aed-y4/benchmark_fefo_y4.png`](graficos/aed-y4/benchmark_fefo_y4.png)
- Harness: `rotavital/scripts/benchmark-aed/BenchmarkFEFO.java` (+ `consolidar_y4.py`, `README-y4.md`)

## 1. Análise teórica

Notação: n = bolsas na estrutura.

### Tempo

| Operação | ListaFEFO (A) | FilaFEFO (B) |
| :--- | :--- | :--- |
| inserir — melhor caso | O(1): a bolsa vence antes de todas e entra na frente (chegada em ordem FEFO **inversa**) | O(1): a chave já é ≥ a do pai, o sift-up para (chegada em ordem FEFO **crescente**) |
| inserir — caso médio | O(n): anda ~n/2 nós até achar a posição | O(1) esperado para chaves aleatórias (poucas trocas em média); O(log n) garantido no pior caso |
| inserir — pior caso | O(n): a bolsa vence depois de todas e vai ao fim (chegada em ordem FEFO **crescente**) | O(log n): a bolsa vence antes de todas e sobe até a raiz (chegada em ordem FEFO **inversa**) |
| consultar a que vence primeiro (`primeira` / `peek`) | O(1) | O(1) |
| remover a que vence primeiro (`removerPrimeira` / `alocar`) | O(1): só move o ponteiro `inicio` | O(log n): sift-down da última folha |
| inserir n bolsas | **O(n²)** (pior e médio); O(n) no melhor caso | **O(n log n)** no pior caso; O(n) no melhor |
| inserir n + alocar n | **O(n²)** | **O(n log n)** |

A lista inverte o custo do heap: ela paga na **inserção** (busca sequencial) e ganha na **retirada**; o heap paga
um pouco nas duas e nunca vira quadrático. Os casos "melhor" e "pior" de uma estrutura são os do outro lado:
a entrada em ordem de validade crescente é o pior caso da lista e o melhor do heap.

### Espaço

| | ListaFEFO (A) | FilaFEFO (B) |
| :--- | :--- | :--- |
| Estrutura | 1 nó por bolsa (`bolsa` + `proximo`): 12 B de cabeçalho + 2 referências de 4 B, alinhado a 8 → 24 B | 1 referência de 4 B por bolsa num `Object[]`; a capacidade cresce ~1,5× → entre 4 e 6 B por bolsa |
| Complexidade | **O(n)** | **O(n)** |
| Memória auxiliar de cada operação | O(1) (dois ponteiros) | O(1) (sift-up/down iterativo; realocação do array é amortizada O(1)) |

As bolsas em si (objetos `Bolsa`) existem nas duas e não entram na conta. Ambas são Θ(n); a diferença é só
constante: o nó da lista custa ~4 vezes mais que a posição no array do heap.

## 2. Método de medição

- **Classes medidas:** as de `algoritmos/` (a cópia usada para rodar fora do Maven tem o mesmo código; só o `Bolsa`
  é um stub com `id`, `dataColeta`, `dataValidade` e o mesmo `builder()`). O harness fica fora de `src/main/java`.
- **Entradas:** n = 1k, 2k, 5k, 10k, 20k, 50k, 100k bolsas sintéticas (semente 42, validades em ~5 anos,
  coleta 35–44 dias antes da validade). Três ordens de chegada: aleatória, FEFO crescente e FEFO inversa.
- **Operações:** inserir n bolsas (3 ordens), alocar n (esvaziar), consultar o topo n vezes.
- **Por operação:** aquecimento (≥ 2 execuções e ≥ 300 ms, no máximo 3 s), depois de 3 a 31 execuções cronometradas
  com `System.nanoTime()` (as que cabem em ~2 s); mediana, p95 e mínimo. A criação da estrutura inicial fica fora do
  cronômetro nos casos de alocar e consultar.
- **Repetição:** JVMs independentes; o CSV usa a mediana das medianas e `variacao_entre_execucoes` = maior ÷ menor mediana.
  Todas as linhas têm ≥ 3 JVMs (`execucoes_jvm`).
- **Anti-otimização:** cada execução devolve um acumulador que vai para um campo `volatile`.
- **Ambiente:** VM Linux, 2 vCPU Intel Xeon 2,3 GHz (L2 4 MiB), 7 GB de RAM, OpenJDK 21.0.13, heap 1–2 GB.
- **Memória:** JVMs dedicadas (`BenchmarkFEFO mem`, `-XX:+UseSerialGC`), `Runtime.totalMemory − freeMemory` após GC.

## 3. Resultados

Tabela (ns por operação; ⚠ = variação entre JVMs > 1,5×). O **expoente** é a inclinação do ajuste log-log do tempo
total contra n: ≈ 1 → O(n) total (O(1) por operação), ≈ 1,1–1,3 → O(n log n), ≈ 2 → O(n²).

| Estrutura | Operação | ns/op em n=1k | n=10k | n=100k | Expoente 5k–100k* | 5k–20k | 20k–100k |
| :--- | :--- | ---: | ---: | ---: | ---: | ---: | ---: |
| ListaFEFO (lista encadeada) | inserir n (ordem aleatoria) | 625 | 11.778 | 790.889 | 2.73 | 2.30 | 3.04 |
| ListaFEFO (lista encadeada) | inserir n (ordem FEFO crescente: pior caso da lista) | 863 | 8.700 | 380.496 | 2.58 | 2.63 | 2.40 |
| ListaFEFO (lista encadeada) | inserir n (ordem FEFO inversa: melhor caso da lista) | 25.7 | 24.3 | 40.8 ⚠ | 1.19 | 1.17 | 1.27 |
| ListaFEFO (lista encadeada) | alocar n (esvaziar a lista) | 9.4 ⚠ | 8.6 ⚠ | 20.7 ⚠ | 1.30 | 1.08 | 1.57 |
| ListaFEFO (lista encadeada) | primeira() n chamadas | 3.5 ⚠ | 0.6 ⚠ | 0.4 | 0.71 | 0.58 | 0.84 |
| FilaFEFO (min-heap) | inserir n (ordem aleatoria) | 43.6 | 41.3 | 49.1 | 1.05 | 1.01 | 1.10 |
| FilaFEFO (min-heap) | inserir n (ordem FEFO crescente: melhor caso do heap) | 29.7 | 26.3 | 38.1 ⚠ | 1.15 | 1.33 | 1.02 |
| FilaFEFO (min-heap) | inserir n (ordem FEFO inversa: pior caso do heap) | 125 | 174 ⚠ | 338 | 1.30 | 1.35 | 1.25 |
| FilaFEFO (min-heap) | alocar n (esvaziar a fila) | 241 | 351 | 829 | 1.33 | 1.28 | 1.37 |
| FilaFEFO (min-heap) | peek() n chamadas | 3.1 ⚠ | 0.6 | 0.3 | 0.61 | 0.43 | 0.75 |

\* inclinação do ajuste log-log do tempo total (mediana_ms) contra n, usando n ≥ 5.000. Para n operações: ≈1 → O(n) total (O(1) por operação); ≈1,1 → O(n log n); ≈2 → O(n²). ⚠ = variação entre JVMs acima de 1,5×.

| Estrutura | bytes retidos por bolsa (n=100k) | (n=1M) |
| :--- | ---: | ---: |
| ListaFEFO (lista encadeada) | 20.0 | 20.0 |
| FilaFEFO (min-heap) | 6.0 | 4.5 |

Memória medida em JVMs dedicadas (`BenchmarkFEFO mem`, `-XX:+UseSerialGC`). A contagem por `Runtime` tem resolução limitada (com G1 o nó da lista aparece entre 20 e 24 B e o heap pode sair negativo a 100k); use como ordem de grandeza. Teórico: nó da lista = 12 B de cabeçalho + 2 referências de 4 B, alinhado a 8 = 24 B; heap = 4 B por referência × capacidade do array (1,0–1,5 × n).


![Tempo total por operação, ListaFEFO × FilaFEFO](graficos/aed-y4/benchmark_fefo_y4.png)

### Leitura

1. **Inserção na lista é quadrática, e a medição confirma.** A 1k bolsas uma inserção custa 0,6 µs (aleatória) ou
   0,9 µs (crescente); a 100k custa 791 µs e 380 µs. O custo por inserção cresce com n (≈ 1.265× para 100× mais
   bolsas na aleatória), então o total passa de O(n). O expoente medido (2,6–2,7) fica **acima** de 2. Dividindo pelo
   número esperado de passos (n/4 na aleatória, n/2 na crescente), o custo por nó visitado sobe de 2,5 para 31,6 ns
   (aleatória) e de 1,7 para 7,6 ns (crescente) entre 1k e 100k. Hipótese, que não verifiquei com contadores de
   hardware: com dezenas de milhares de nós o conjunto (nós + `Bolsa` + `LocalDate`) passa dos 4 MiB de L2 da máquina e cada passo vira um acesso à memória; na aleatória os
   nós ficam espalhados (ordem de alocação ≠ ordem da lista), o que explica o salto maior.
2. **Heap na inserção aleatória é praticamente O(1) por operação** (44 → 41 → 49 ns de 1k a 100k, expoente 1,05),
   como previsto para o caso esperado. No pior caso (ordem inversa) o custo cresce de 125 para 338 ns, compatível com
   O(log n) mais efeito de cache; no melhor caso (crescente) fica entre 26 e 38 ns.
3. **Retirada é onde a lista ganha.** `removerPrimeira` custa 9–21 ns (O(1)), contra 241–829 ns do `alocar` do
   heap (O(log n): ×3,4 de 1k a 100k, razoável para log₂ 1.000 → log₂ 100.000 somado ao efeito de cache).
4. **Consultar o topo é O(1) nas duas** (0,3–3 ns, sem relação com n). Valores abaixo de 1 ns indicam que a JIT
   otimizou o laço, então só o formato (independente de n) vale; o número absoluto não deve ser lido.
5. **Carga completa (inserir n + alocar n), ns por bolsa, entrada aleatória:** 1k: lista 634 × heap 285 (2,2×);
   10k: 11.787 × 392 (30×); 100k: 790.909 × 878 (≈ 900×). Com chegada FEFO crescente (a mais parecida com doações
   em ordem cronológica, que é o pior caso da lista) a vantagem do heap é de 3,2× a 1k e 439× a 100k. Dentro da faixa medida
   (n ≥ 1.000) o heap já vence sempre; o ponto de cruzamento fica abaixo de 1k e não foi medido.
6. **Memória:** ambas lineares. A lista retém ~20–24 B por bolsa; o heap ~4,5–6 B (≈ 4× menos). Ver a ressalva
   sobre a resolução da medição abaixo da tabela.
7. **Coerência com o U2:** os números do `FilaFEFO` desta rodada (inserção aleatória 44–49 ns, inversa 125–338 ns,
   alocar 241–829 ns) têm a mesma ordem de grandeza e o mesmo formato que os de `benchmark_aed.csv`
   (57–70, 248–622 e 344–1.387 ns). Foram máquinas diferentes, então só a forma é comparável.

## 4. Conclusão

| | ListaFEFO | FilaFEFO |
| :--- | :--- | :--- |
| Tempo: inserir n + alocar n | O(n²) — confirmado (expoente 2,6–2,7; > 2 por efeito de cache) | O(n log n) — confirmado (expoente 1,05–1,33) |
| Espaço | O(n), ~20–24 B/bolsa | O(n), ~4,5–6 B/bolsa |
| Onde ganha | retirada O(1); inserir em ordem FEFO inversa | inserir em qualquer ordem; escala até 100k+ |

Para o estoque do Rota Vital, onde há inserções contínuas e retiradas ocasionais, a `FilaFEFO` (heap) é a escolha
certa e é a que o `IndiceEstoque` já usa. A `ListaFEFO` serve de versão didática com tradução linha a linha para C, e só
compensa em cargas com poucas bolsas e muitas retiradas.

## 5. Limitações

- VM compartilhada de 2 vCPU, uma thread, sem JMH; dados sintéticos (semente 42); n ≤ 100k (memória até 1M).
- A inserção aleatória e a crescente da lista a 100k têm 3 JVMs; as demais linhas, 3 ou 4.
- A lista é montada em ordem inversa (O(1) por inserção) nos casos de alocar/consultar, para a preparação não custar
  O(n²). A estrutura resultante é idêntica à montada em ordem aleatória.
- Linhas com ⚠ (variação > 1,5×) concentram-se em operações de poucos nanossegundos ou em n pequeno; use-as só para a ordem de grandeza.
- Não foram medidos `IndiceEstoque`/`TabelaHashEstoque` (índice por tipo sanguíneo): só a estrutura FEFO de cada um.
