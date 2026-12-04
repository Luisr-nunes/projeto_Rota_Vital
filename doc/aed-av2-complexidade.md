# AED AV2: complexidade dos quatro algoritmos e do atendimento integrado

Análise feita lendo o código que está na `main`, linha a linha, nas duas versões:

| Algoritmo | Java | C |
| :--- | :--- | :--- |
| Matriz de compatibilidade ABO/Rh | [`MatrizCompatibilidade`](../rotavital/src/main/java/com/hemorede/estoque/negocio/dominio/MatrizCompatibilidade.java) | [`matriz_compatibilidade.c`](../aed/u2/c/matriz_compatibilidade.c) |
| FEFO por inserção ordenada | [`ListaFEFO`](../rotavital/src/main/java/com/hemorede/algoritmos/ListaFEFO.java) | [`lista_fefo.c`](../aed/u2/c/lista_fefo.c) |
| Índice de estoque por hash | [`TabelaHashEstoque`](../rotavital/src/main/java/com/hemorede/algoritmos/TabelaHashEstoque.java) | [`tabela_hash.c`](../aed/u2/c/tabela_hash.c) |
| Roteirização por vizinho mais próximo | [`VizinhoMaisProximo`](../rotavital/src/main/java/com/hemorede/algoritmos/VizinhoMaisProximo.java) | [`vizinho_mais_proximo.c`](../aed/u2/c/vizinho_mais_proximo.c) |
| Atendimento integrado (os quatro juntos) | [`AtendimentoPedidos`](../rotavital/src/main/java/com/hemorede/algoritmos/AtendimentoPedidos.java) | [`atendimento.c`](../aed/u2/c/atendimento.c) |

Variáveis usadas no texto:

- **k**: número de tipos sanguíneos (k = 8, fixo pelo enum `TipoSanguineo`).
- **n**: número de bolsas numa lista FEFO (as bolsas de um tipo).
- **v**: número de bolsas vencidas na frente de uma lista.
- **p**: número de pedidos atendidos de uma vez.
- **d**: número de hospitais distintos com pedido atendido (d ≤ p).
- **N**: número de nós da matriz de distâncias (6 no grafo da aplicação: hemocentro + 5 hospitais).

A medição empírica da lista FEFO contra o heap está no [Y4](aed-y4-complexidade.md). Este documento cobre o que
faltava lá: o hash, o vizinho mais próximo e o fluxo que junta tudo.

---

## 1. Matriz de compatibilidade ABO/Rh

**Montagem (uma vez, no construtor).** Dois laços aninhados sobre os k tipos (`for doador` / `for receptor`)
calculam `(antigenos(doador) & ~antigenos(receptor)) == 0`. Cada passo é uma operação de bits e uma escrita no
vetor `boolean[8][8]`: **O(k²)**, 64 passos.

Depois, para cada um dos k receptores, o matching é montado e ordenado:

- **Java:** filtra os compatíveis (O(k)) e ordena com `List.sort` (TimSort, O(k log k)). Total **O(k² log k)**.
- **C:** insere cada doador compatível já na posição certa (inserção ordenada no laço `while (i > 0 && vem_antes(...))`),
  O(k²) por receptor no pior caso. Total **O(k³)**, no máximo 512 comparações.

As duas são diferentes no papel, mas com k = 8 fixo as duas são constantes na prática: a montagem acontece uma vez
por execução e não depende do tamanho do estoque.

**Consultas.**

| Operação | Complexidade | Por quê, no código |
| :--- | :--- | :--- |
| `compativel(doador, receptor)` | O(1) | Um acesso `matriz[doador.ordinal()][receptor.ordinal()]` |
| `matching(receptor)` | O(1) | Devolve a lista já ordenada no construtor (`matchingPorReceptor.get(...)`), sem copiar. No C, devolve o ponteiro `m->matching[receptor]` |

**Espaço:** O(k²) para a matriz e o matching, fixo em 64 + 64 posições.

---

## 2. FEFO por inserção ordenada (`ListaFEFO`)

Lista simplesmente encadeada mantida em ordem de validade (desempate por coleta e depois id).

| Operação | Melhor caso | Pior caso | Por quê, no código |
| :--- | :--- | :--- | :--- |
| `inserir` | O(1) | O(n) | Melhor: a nova vence antes do `inicio` e entra na frente. Pior: o `while (atual.proximo != null && comparar(...) >= 0)` anda a lista toda, quando a nova vence por último ou empata com todas (empate fica atrás, para a inserção ser estável) |
| `primeira` | O(1) | O(1) | Lê `inicio.bolsa` |
| `removerPrimeira` | O(1) | O(1) | Troca `inicio` por `inicio.proximo`; no C, mais um `free` |
| `descartarVencidas(hoje)` | O(1) | O(v) | Como a lista é ordenada, as vencidas estão todas no começo: o laço para na primeira válida |

Inserir n bolsas fora de ordem custa O(n²) no total. O Y4 mediu isso: expoente 2,6 a 2,7 contra 1,05 a 1,33 do
heap (`FilaFEFO`). Por isso a aplicação usa o heap no `IndiceEstoque`, e a lista fica como a versão da AV2, que
retira em O(1) e se traduz linha a linha para C.

**Espaço:** O(n), um nó por bolsa (`new No` no Java, `malloc` no C).

---

## 3. Índice de estoque por hash (`TabelaHashEstoque`)

Vetor de 7 baldes; cada balde é uma lista encadeada de `NoHash` (tipo sanguíneo + a `ListaFEFO` daquele tipo).
`hash(tipo) = tipo.ordinal() % 7`.

**Carga.** São k = 8 chaves em 7 baldes, α = 8/7. Com os ordinais 0 a 7, só o balde 0 tem colisão: A+ (ordinal 0)
e O- (ordinal 7). Todos os outros baldes têm uma chave. A maior cadeia tem 2 nós, então achar a lista de um tipo
custa no máximo 2 comparações.

| Operação | Complexidade | Por quê, no código |
| :--- | :--- | :--- |
| `hash(tipo)` | O(1) | Um resto de divisão |
| `buscar(tipo)` | O(1 + α) | `fila(tipo, false)`: calcula o balde e anda a cadeia `for (NoHash no = baldes[i]; ...)`, no máximo 2 nós |
| `adicionar(bolsa)` | O(1 + α) + O(n) | Acha (ou cria na frente da cadeia) a lista do tipo e chama `ListaFEFO.inserir`, que domina com O(n) no pior caso |
| `alocar(receptor, matriz, hoje)` | O(k + v) | Ver abaixo |

**`alocar` passo a passo.** O laço `for (TipoSanguineo doador : matriz.matching(receptor))` roda no máximo k = 8
vezes (O+ e O- têm 2 e 1 doadores; AB+ tem os 8). Em cada volta:

1. `buscar(doador)`: O(1 + α).
2. `descartarVencidas(hoje)`: O(v) para as vencidas daquela lista.
3. `primeira()` e a comparação de validade com a melhor até agora: O(1).

No fim, um `removerPrimeira()` O(1) na lista vencedora. Total **O(k + v)**, com v = vencidas descartadas nessa
chamada. Cada bolsa vencida só é descartada uma vez em toda a vida da tabela, então, somando várias alocações, o
custo das vencidas se paga uma vez só (amortizado). Com k fixo, **alocar é O(1) amortizado**, sem depender de
quantas bolsas há no estoque. Isso só funciona porque a lista já está ordenada: a candidata de cada tipo está
sempre na frente.

**Espaço:** O(7) baldes + O(k) nós de hash + O(total de bolsas) nas listas.

---

## 4. Roteirização por vizinho mais próximo (`VizinhoMaisProximo`)

Saindo da origem, vai sempre ao destino ainda não visitado mais perto (busca sequencial), até visitar todos. Rota
aberta: não volta à origem.

**Tempo: Θ(k²) para k destinos.** O laço externo `for (int passo = 0; passo < k; passo++)` roda k vezes, e o
interno `for (int j = 0; j < k; j++)` percorre os k destinos em toda passada, inclusive os já visitados (o teste
`!visitado[j]` só pula a comparação, não a iteração). São exatamente k² iterações de corpo O(1) (um acesso à
matriz `dist[atual][destinos[j]]`), em qualquer entrada, por isso **Θ(k²)** e não só O(k²).

**Espaço:** O(k) para `visitado` e `ordem` (no C, `calloc` e `free` do `visitado`; `ordem` vem de quem chama).

**Qualidade da rota.** É uma heurística gulosa: não garante a menor rota total (o problema exato é o do caixeiro
viajante, exponencial). Para um par origem-destino, o menor caminho exato é o Dijkstra do `GrafoRotas`, O((V + E)
log V). O vizinho mais próximo resolve outro problema: em que ordem visitar vários hospitais numa viagem.

---

## 5. Atendimento integrado (`AtendimentoPedidos.atender`)

Dado um lote de p pedidos (tipo do receptor + hospital de destino), o fluxo:

1. Para cada pedido, `TabelaHashEstoque.alocar`: hash para achar a lista, matriz para a ordem dos doadores, FEFO
   para a bolsa que vence primeiro. **O(p · k + V)**, V = vencidas descartadas.
2. Se saiu bolsa e o hospital ainda não está marcado em `marcado[destino]`, ele vira parada. Marcar e testar são
   O(1); criar o vetor de marcação é **O(N)**.
3. `VizinhoMaisProximo.calcular` sobre as d paradas distintas: **Θ(d²)**.

**Total: O(p · k + V + N + d²).** Com k = 8 fixo, fica O(p + V + N + d²). No pior caso, todo pedido vai para um
hospital diferente (d = p) e a rota domina: **O(p² + V + N)**. **Espaço:** O(p + N).

**Matriz de distâncias.** `AtendimentoPedidos.matrizDistancias` monta a matriz N × N a partir do `GrafoRotas` da
aplicação, chamando o Dijkstra (`calcularMenorRota`) para cada par: **O(N² · (V + E) log V)**. No grafo da
aplicação, N = V = 6 e E = 15: 36 chamadas. A matriz não muda entre pedidos, então pode ser calculada uma vez e
reaproveitada. A versão em C recebe essa matriz já pronta; o teste Java
`atendimento_matrizVemDoGrafoDaAplicacao` confere que o Dijkstra gera exatamente a `DIST_GRAFO` usada nos dois lados.

---

## 6. Quadro-resumo

| Algoritmo | Operação | Tempo | Espaço |
| :--- | :--- | :--- | :--- |
| Matriz ABO/Rh | montagem | Java O(k² log k), C O(k³), k = 8 | O(k²) |
| Matriz ABO/Rh | `compativel`, `matching` | O(1) | — |
| FEFO (inserção ordenada) | `inserir` | O(1) melhor, O(n) pior | O(n) |
| FEFO (inserção ordenada) | `removerPrimeira` | O(1) | — |
| Hash | `buscar` | O(1 + α), α = 8/7, cadeia máx. 2 | O(k) |
| Hash | `alocar` | O(k + v); O(1) amortizado com k fixo | — |
| Vizinho mais próximo | `calcular` | Θ(k²) para k destinos | O(k) |
| Atendimento integrado | `atender` | O(p · k + V + N + d²) | O(p + N) |
| Atendimento integrado | `matrizDistancias` | O(N² · (V + E) log V) | O(N²) |

## 7. Como conferir

- Java: `mvn test -Dtest=EstruturasAV2Test` (15 casos: os 14 espelhados em C mais o da matriz do grafo).
- C: em `aed/u2/c`, `make test` (AddressSanitizer/UBSan) e `make valgrind` (sem vazamentos).
