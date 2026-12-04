# AED — Unidade 2 (matriz de compatibilidade ABO/Rh 8×8)

Matriz doador × receptor com consulta O(1) e *matching* ordenado (tipo idêntico primeiro, do mais
específico ao mais universal, O- por último), em C e em Java.

- Código C: [`c/`](c) — `make test` (AddressSanitizer), `make run`, `make valgrind`
- Código Java: [`MatrizCompatibilidade`](../../rotavital/src/main/java/com/hemorede/estoque/negocio/dominio/MatrizCompatibilidade.java) — `mvn test -Dtest=MatrizCompatibilidadeTest`
- Usada na alocação pela raiz [`Estoque`](../../rotavital/src/main/java/com/hemorede/estoque/negocio/dominio/Estoque.java)
- Regras, fontes e análise de complexidade: [`doc/aed-u2-compatibilidade.md`](../../doc/aed-u2-compatibilidade.md)
- Tradução comentada C ↔ Java da matriz e das estruturas da AV2, trecho a trecho (memória, ponteiros × referências, structs × classes): [`doc/aed-y3-traducao-c-java.md`](../../doc/aed-y3-traducao-c-java.md)

AV2 — FEFO por inserção ordenada, índice por hash e vizinho mais próximo, em Java sem coleções por
dentro (a versão C espelha estas classes e os mesmos casos de teste):

- [`ListaFEFO`](../../rotavital/src/main/java/com/hemorede/algoritmos/ListaFEFO.java): lista encadeada ordenada por validade; inserir O(n), tirar a primeira O(1)
- [`TabelaHashEstoque`](../../rotavital/src/main/java/com/hemorede/algoritmos/TabelaHashEstoque.java): tipo -> `ListaFEFO`, encadeamento separado, `h = tipo % 7`; `alocar` escolhe a compatível que vence primeiro
- [`VizinhoMaisProximo`](../../rotavital/src/main/java/com/hemorede/algoritmos/VizinhoMaisProximo.java): rota gulosa O(k²) sobre matriz de distâncias
- [`AtendimentoPedidos`](../../rotavital/src/main/java/com/hemorede/algoritmos/AtendimentoPedidos.java): o fluxo integrado. Dado um lote de pedidos, aloca no hash a bolsa compatível (matriz ABO/Rh) que vence primeiro (FEFO) e ordena as entregas pelo vizinho mais próximo, com distâncias tiradas do Dijkstra do `GrafoRotas` da aplicação
- Casos: [`EstruturasAV2Test`](../../rotavital/src/test/java/com/hemorede/algoritmos/EstruturasAV2Test.java) — `mvn test -Dtest=EstruturasAV2Test`
- Complexidade dos quatro algoritmos e do fluxo integrado, justificada pelo código: [`doc/aed-av2-complexidade.md`](../../doc/aed-av2-complexidade.md)

Versão em C da AV2, em [`c/`](c), com os mesmos 14 casos do teste Java (o Java tem um 15º, que confere a matriz gerada pelo grafo):

- [`lista_fefo.c`](c/lista_fefo.c): `NoFEFO` com `malloc`/`free`; mesma ordem (validade, coleta, id) e inserção estável
- [`tabela_hash.c`](c/tabela_hash.c): `NoHash *baldes[7]`, `h = tipo % 7`; `tabela_alocar` usa o `matriz_matching` da U2
- [`vizinho_mais_proximo.c`](c/vizinho_mais_proximo.c): matriz `n × n` em ordem de linha, `<` estrito no empate
- [`atendimento.c`](c/atendimento.c): o fluxo integrado; `int *atendido` paralelo a `Bolsa *bolsas` no lugar do `null`, memória pedida antes de mexer no estoque
- [`bolsa.h`](c/bolsa.h): datas como número de dia; `SEM_DATA`/`SEM_ID` fazem o papel do `null` do Java (ficam por último)
- Casos: [`teste_av2.c`](c/teste_av2.c) — `make test-av2` (AddressSanitizer/UBSan), `make run-av2`, `make valgrind` (sem vazamentos)

Regra: cada tipo é o conjunto de antígenos {A, B, Rh}; o doador é compatível quando seus antígenos
estão contidos nos do receptor. A tabela é montada uma vez (O(k²), k = 8) e depois `compativel` e
`matching` são O(1). Ordem do matching: (1) tipo idêntico; (2) menos receptores atendidos primeiro;
(3) desempate pela ordem do enum.
