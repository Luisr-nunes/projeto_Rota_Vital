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
