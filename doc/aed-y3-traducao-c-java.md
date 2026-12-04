# Y3 — Tradução comentada C ↔ Java das estruturas da AV2 (AED U2)

Comparação trecho a trecho das versões em C e em Java das estruturas da AV2: a matriz de compatibilidade ABO/Rh
8×8 (seções 2 a 6) e a lista FEFO, o índice por hash e o vizinho mais próximo (seção 7). O foco é o que muda
entre as linguagens: **memória**, **ponteiros × referências** e **structs × classes**. Cada par segue a mesma regra
e passa pelos mesmos casos de teste.

| Estrutura | C (Y1, PI2-247) | Java (Y2, PI2-248) | Testes C × Java |
| :--- | :--- | :--- | :--- |
| Matriz ABO/Rh | [`matriz_compatibilidade.h`](../aed/u2/c/matriz_compatibilidade.h)/[`.c`](../aed/u2/c/matriz_compatibilidade.c) | [`MatrizCompatibilidade`](../rotavital/src/main/java/com/hemorede/estoque/negocio/dominio/MatrizCompatibilidade.java) | [`main.c`](../aed/u2/c/main.c) × [`MatrizCompatibilidadeTest`](../rotavital/src/test/java/com/hemorede/estoque/negocio/dominio/MatrizCompatibilidadeTest.java) |
| Bolsa | [`bolsa.h`](../aed/u2/c/bolsa.h) | `Bolsa` (`estoque.negocio.dominio`) | — |
| FEFO | [`lista_fefo.h`](../aed/u2/c/lista_fefo.h)/[`.c`](../aed/u2/c/lista_fefo.c) | [`ListaFEFO`](../rotavital/src/main/java/com/hemorede/algoritmos/ListaFEFO.java) | [`teste_av2.c`](../aed/u2/c/teste_av2.c) × [`EstruturasAV2Test`](../rotavital/src/test/java/com/hemorede/algoritmos/EstruturasAV2Test.java) |
| Índice por hash | [`tabela_hash.h`](../aed/u2/c/tabela_hash.h)/[`.c`](../aed/u2/c/tabela_hash.c) | [`TabelaHashEstoque`](../rotavital/src/main/java/com/hemorede/algoritmos/TabelaHashEstoque.java) | idem |
| Vizinho mais próximo | [`vizinho_mais_proximo.h`](../aed/u2/c/vizinho_mais_proximo.h)/[`.c`](../aed/u2/c/vizinho_mais_proximo.c) | [`VizinhoMaisProximo`](../rotavital/src/main/java/com/hemorede/algoritmos/VizinhoMaisProximo.java) | idem |

Regras ABO/Rh, fontes e Big-O: [`aed-u2-compatibilidade.md`](aed-u2-compatibilidade.md). Como rodar:
`make test` em `aed/u2/c` (AddressSanitizer + UBSan) e `mvn test -Dtest='MatrizCompatibilidadeTest,EstruturasAV2Test'`
em `rotavital`.

**Conferido em 01/12/2026** com `gcc 15.2 -std=c99 -Wall -Wextra -pedantic`, sem warnings:
- **Matriz:** o C passou nas **145 verificações**, sem falhas. O `MatrizCompatibilidadeTest` passou nos **111 casos** (84 da matriz e 27 do matching).
- **AV2:** o C passou nos **11 casos** (29 verificações), sem falhas. O `EstruturasAV2Test` passou nos **11 casos**.

---

## 1. Mapa entre os arquivos

| Conceito | C | Java |
| :--- | :--- | :--- |
| Tipo sanguíneo | `typedef enum {...} TipoSanguineo` no `.h` (linha 16) | `enum TipoSanguineo` em `compartilhado.dominio` |
| Quantidade de tipos | `#define TOTAL_TIPOS 8` | `TipoSanguineo.values().length` |
| Antígenos | `#define ANTIGENO_A 1`, `_B 2`, `_RH 4` | `private static final int ANTIGENO_A = 1`, ... |
| Estado da matriz | `typedef struct {...} MatrizCompatibilidade` | `public final class MatrizCompatibilidade` |
| Montagem | `void matriz_inicializar(MatrizCompatibilidade *m)` | construtor `MatrizCompatibilidade()` |
| Consulta pontual | `int matriz_compativel(const MatrizCompatibilidade *m, d, r)` | `boolean compativel(d, r)` |
| Matching ordenado | `const TipoSanguineo *matriz_matching(m, r, int *qtd)` | `List<TipoSanguineo> matching(r)` |
| Ordem de preferência | `static int vem_antes(...)` + inserção ordenada | `Comparator.comparing(...).thenComparingInt(...)` + `List.sort` |
| Nome legível | `const char *tipo_nome(t)` (vetor `static`) | `toString()`/`name()` do enum |
| Testes | macro `CHECK(cond, ...)`, contador de falhas, `return 1` | JUnit 5 `@ParameterizedTest`, `@Nested` |

---

## 2. Trecho a trecho

### 2.1 O tipo sanguíneo: `enum` do C × `enum` do Java

```c
typedef enum { A_POS, A_NEG, B_POS, B_NEG, AB_POS, AB_NEG, O_POS, O_NEG } TipoSanguineo;
```
```java
public enum TipoSanguineo { A_POS, A_NEG, B_POS, B_NEG, AB_POS, AB_NEG, O_POS, O_NEG; ... }
```

A ordem é a mesma de propósito: o índice `t` do C é o `tipo.ordinal()` do Java, então a matriz `[8][8]` tem o
mesmo layout nos dois lados.

- **C:** o `enum` é só um nome para um `int` (aqui, `sizeof(TipoSanguineo) == 4`). O compilador aceita
  `(TipoSanguineo)-1` ou `(TipoSanguineo)8`, e é por isso que existe `tipo_valido()` (linha 23), chamado antes de
  qualquer acesso ao vetor. Sem ele, `m->compativel[8][0]` lê fora da matriz e o comportamento fica indefinido.
  O `main.c` testa exatamente esse caso (`doador invalido e incompativel`).
- **Java:** o `enum` é uma classe com 8 instâncias fixas. Não existe "tipo 8", e o único valor inválido possível é
  `null`. Por isso o Java troca `tipo_valido` por `if (doador == null || receptor == null) return false;`. Se um índice
  passasse do limite, a JVM lançaria `ArrayIndexOutOfBoundsException` em vez de ler lixo.

### 2.2 Antígenos: `switch` com `return` × `switch` expressão

```c
static int antigenos(TipoSanguineo t) {
    switch (t) {
        case A_POS:  return ANTIGENO_A | ANTIGENO_RH;
        ...
    }
    return 0;          /* o compilador exige um retorno fora do switch */
}
```
```java
private static int antigenos(TipoSanguineo tipo) {
    return switch (tipo) {
        case A_POS -> ANTIGENO_A | ANTIGENO_RH;
        ...
    };                 /* exaustivo: faltar um case é erro de compilação */
}
```

A lógica é idêntica: um bitmask com A = 1, B = 2 e Rh = 4. A diferença é a garantia. O `switch` expressão do
Java precisa cobrir todos os valores do enum, então um tipo novo sem `case` não compila. No C, um `case`
esquecido cai no `return 0`, que é o O-, ou seja, doador universal. O `-Wall` do `makefile` ativa `-Wswitch` e
avisa, mas o código ainda compila.

`static` também muda de sentido. No C, `static` numa função quer dizer **visível só neste arquivo `.c`**
(*linkage* interno, o equivalente a `private` no nível do módulo). No Java, `static` quer dizer **do tipo, e não da
instância**, e quem esconde o método é o `private`.

### 2.3 Estado: `struct` × `class`

```c
typedef struct {
    int compativel[TOTAL_TIPOS][TOTAL_TIPOS];          /* [doador][receptor] */
    int receptores_atendidos[TOTAL_TIPOS];
    TipoSanguineo matching[TOTAL_TIPOS][TOTAL_TIPOS];  /* [receptor] -> doadores em ordem */
    int qtd_matching[TOTAL_TIPOS];
} MatrizCompatibilidade;
```
```java
public final class MatrizCompatibilidade {
    private final boolean[][] matriz = new boolean[TOTAL_TIPOS][TOTAL_TIPOS];
    private final int[] receptoresAtendidos = new int[TOTAL_TIPOS];
    private final List<List<TipoSanguineo>> matchingPorReceptor = new ArrayList<>(TOTAL_TIPOS);
    ...
}
```

| Aspecto | C (`struct`) | Java (`class`) |
| :--- | :--- | :--- |
| Encapsulamento | todos os campos são públicos: quem inclui o `.h` pode escrever `m.compativel[0][7] = 0` | campos `private final`, e só os métodos da classe mexem neles |
| Comportamento | fica fora da `struct`, em funções que recebem `MatrizCompatibilidade *m` como 1º parâmetro | fica dentro da classe (`this` é o "1º parâmetro" implícito) |
| Booleano | `int` (0/1): C99 tem `_Bool`, mas o código segue a convenção da U1 | `boolean` |
| Matching | matriz fixa `[8][8]` + `qtd_matching[r]`, porque o C não guarda o tamanho junto do vetor | `List` por receptor, que guarda o próprio tamanho (`size()`) |
| Herança | não existe; `final` não faz sentido | `final`: ninguém estende a classe e muda a regra |
| Imutabilidade | só por convenção: as consultas recebem `const MatrizCompatibilidade *` | por construção: campos `final`, `List.copyOf` imutável, sem *setters* |

O `typedef struct {...} Nome;` é o que permite escrever `MatrizCompatibilidade m;` em vez de
`struct MatrizCompatibilidade m;`. É só um apelido de tipo, não cria uma classe.

### 2.4 Montagem: `matriz_inicializar(&m)` × `new MatrizCompatibilidade()`

```c
MatrizCompatibilidade m;        /* main.c: na pilha, conteúdo indefinido */
matriz_inicializar(&m);         /* passa o endereço para a função preencher */
```
```java
MatrizCompatibilidade m = new MatrizCompatibilidade();   /* no heap, já pronta */
```

- **C:** declarar a variável só reserva os 576 bytes. Os campos ficam com lixo até a chamada de `matriz_inicializar`,
  e esquecer essa chamada compila normalmente. A função recebe um **ponteiro** (`&m`), porque o C passa tudo por
  valor: se recebesse a `struct`, preencheria uma cópia e a do `main` continuaria vazia.
- **Java:** o construtor roda sempre no `new`, então não existe objeto "meio montado". Arrays e campos começam
  zerados (`false`, `0`, `null`) por regra da linguagem.

O laço que monta a matriz é o mesmo nas duas versões, com a regra `antígenos(doador) ⊆ antígenos(receptor)`
escrita como `(antigenos(d) & ~antigenos(r)) == 0`. No C, o resultado da comparação já é um `int` 0/1 e entra
direto na soma `receptores_atendidos[d] += m->compativel[d][r]`. No Java, `boolean` não vira número, então
a soma precisa de um `if (matriz[d][r]) receptoresAtendidos[d]++`.

### 2.5 Ordenação do matching: inserção à mão × `Comparator`

```c
/* matriz_inicializar, para cada receptor r: insercao ordenada (n <= 8) */
int i = n++;
while (i > 0 && vem_antes(m, r, d, m->matching[r][i - 1])) {
    m->matching[r][i] = m->matching[r][i - 1];
    i--;
}
m->matching[r][i] = d;
```
```java
doadores.sort(Comparator
        .comparing((TipoSanguineo doador) -> doador != receptor)              // 1) idêntico primeiro
        .thenComparingInt(doador -> receptoresAtendidos[doador.ordinal()])   // 2) mais específico primeiro
        .thenComparingInt(TipoSanguineo::ordinal));                          // 3) desempate pelo enum
return List.copyOf(doadores);
```

O critério é o mesmo, e só muda a forma de escrever:

- **C:** sem biblioteca genérica de ordenação com contexto (o `qsort` não recebe o `receptor` nem a matriz sem
  variável global), o código usa **inserção ordenada** no próprio vetor, com o predicado `vem_antes(a, b)` ("a vem
  antes de b?"). Com n ≤ 8, ela é O(n²) = no máximo 28 comparações por receptor, feitas uma única vez.
- **Java:** o `Comparator` é montado com *lambdas* que **capturam** `receptor` e `receptoresAtendidos`, que é
  justamente o contexto que falta ao `qsort`. O `List.sort` usa TimSort, O(n log n) e estável. O `false < true` do
  `comparing(doador != receptor)` coloca o tipo idêntico na frente.

O resultado é o mesmo nos dois lados, e os dois testes verificam a mesma ordem posição por posição, receptor por
receptor (`ORDEM[][]` no `main.c` e o caso "ordem exata" no `MatrizCompatibilidadeTest`). O O- sempre fica em
último porque atende os 8 receptores.

### 2.6 Consulta pontual: `matriz_compativel` × `compativel`

```c
int matriz_compativel(const MatrizCompatibilidade *m, TipoSanguineo doador, TipoSanguineo receptor) {
    if (!tipo_valido(doador) || !tipo_valido(receptor)) return 0;
    return m->compativel[doador][receptor];
}
```
```java
public boolean compativel(TipoSanguineo doador, TipoSanguineo receptor) {
    if (doador == null || receptor == null) return false;
    return matriz[doador.ordinal()][receptor.ordinal()];
}
```

Nas duas versões é O(1), um acesso direto a `[d][r]`. O `const` do C promete que a função não altera a matriz,
e o compilador recusa `m->compativel[...] = ...` ali dentro. No Java, essa promessa vem dos campos `final` e da
falta de métodos que alterem a matriz. A seta `m->campo` é açúcar para `(*m).campo` e quer dizer "siga o ponteiro e
leia o campo". O equivalente em Java é o `this.matriz` implícito.

### 2.7 Matching: ponteiro + parâmetro de saída × lista imutável

```c
const TipoSanguineo *matriz_matching(const MatrizCompatibilidade *m, TipoSanguineo receptor, int *qtd) {
    if (!tipo_valido(receptor)) { if (qtd) *qtd = 0; return NULL; }
    if (qtd) *qtd = m->qtd_matching[receptor];
    return m->matching[receptor];
}
```
```java
public List<TipoSanguineo> matching(TipoSanguineo receptor) {
    if (receptor == null) return List.of();
    return matchingPorReceptor.get(receptor.ordinal());
}
```

Este é o trecho em que a diferença entre ponteiro e referência mais aparece:

- **Dois retornos em C.** A função precisa devolver a lista **e** o tamanho dela. Como o C só tem um retorno, o
  tamanho sai por um **parâmetro de saída** (`int *qtd`): quem chama passa o endereço de uma variável, e a função
  escreve nela (`*qtd = ...`). O `if (qtd)` aceita `NULL` para quem não quer o tamanho. No Java, a `List` já
  carrega o tamanho e um retorno basta.
- **Ponteiro para dentro da `struct`.** `m->matching[receptor]` vira um ponteiro para a linha interna da matriz,
  sem cópia, e isso só funciona enquanto `m` existir. Como `m` está na pilha do `main`, devolver esse ponteiro
  para fora do escopo de `m` deixaria o ponteiro solto (*dangling pointer*). No Java, a lista é um objeto no heap,
  e o coletor de lixo a mantém viva enquanto alguém tiver uma referência para ela.
- **"Somente leitura".** O `const TipoSanguineo *` impede que quem chama escreva pelo ponteiro, mas um *cast*
  (`(TipoSanguineo *)lista`) contorna a proibição sem erro de compilação. O `List.copyOf` do Java é imutável de
  verdade: um `add`/`set` lança `UnsupportedOperationException` em tempo de execução.
- **Receptor inválido.** No C, a função devolve `NULL` e `*qtd = 0`, e quem chama precisa testar o `NULL` antes de
  indexar. No Java, devolve `List.of()`, uma lista vazia que pode ser percorrida sem teste (padrão *null object*).

### 2.8 Nome legível: vetor `static` local × `toString()`

```c
const char *tipo_nome(TipoSanguineo t) {
    static const char *nomes[TOTAL_TIPOS] = {"A+", "A-", "B+", "B-", "AB+", "AB-", "O+", "O-"};
    return tipo_valido(t) ? nomes[t] : "?";
}
```

Aqui o `static` dentro da função significa outra coisa: o vetor é criado **uma vez** e vive até o fim do programa
(como uma variável global, mas visível só ali). Por isso é seguro devolver um ponteiro para ele. As strings
literais ficam numa área só de leitura, daí o `const char *`. No Java, cada constante do enum já é um objeto com
`name()`, e as strings são imutáveis por definição.

---

## 3. Memória

| | C | Java |
| :--- | :--- | :--- |
| Onde mora a matriz | **na pilha** do `main` (`MatrizCompatibilidade m;`): um bloco contíguo de **576 bytes** (`sizeof`, conferido com gcc 15.2): 64 + 8 + 64 + 8 inteiros de 4 bytes | **no heap**: o objeto, o `boolean[][]` (1 array de 8 referências + 8 arrays de 8 `boolean`), o `int[8]`, a `ArrayList` externa e 8 listas imutáveis |
| Alocação dinâmica | **nenhuma**: tamanho fixo (k = 8), sem `malloc` | toda instância nasce com `new` |
| Liberação | automática ao sair do `main` (a pilha desce); nada para dar `free` | coletor de lixo, quando não houver mais referência |
| Contiguidade | `compativel[d][r]` é um bloco só (`d*8 + r`) | `boolean[][]` é um **array de arrays**: cada linha é um objeto separado no heap |
| Verificação | `make test` (AddressSanitizer + UBSan) e `make valgrind --leak-check=full`: sem acesso fora do limite e sem vazamento | a JVM confere os limites a cada acesso e lança exceção |
| Ordem de grandeza | 576 B | alguns KB (cabeçalho de 12–16 B por objeto, referências, `ArrayList`), o que continua O(k²) = O(1) para k = 8 |

Como o tamanho é fixo e pequeno, a versão C não precisou de memória dinâmica. Essa é a principal diferença em
relação às estruturas da U1 (lista, fila, pilha e ABB em [`aed/u1/c`](../aed/u1/c)), que crescem com os dados e
por isso usam `malloc`/`free`. A seção 7 mostra o que muda quando a estrutura da AV2 passa a usar memória dinâmica.

---

## 4. Ponteiros × referências: resumo

| Situação | C | Java |
| :--- | :--- | :--- |
| Passar a matriz para uma função | `&m` → `MatrizCompatibilidade *m`; sem o `&`, a função receberia uma cópia de 576 B | a variável já guarda uma referência; só a referência é copiada |
| Alterar o objeto dentro da função | pelo ponteiro (`m->campo = ...`) | pela referência (`this.campo = ...`) |
| Promessa de não alterar | `const T *`, que o compilador confere (mas um *cast* derruba) | `final` + ausência de *setters* + coleção imutável |
| "Nenhum objeto" | `NULL`: indexar dá comportamento indefinido (crash ou lixo) | `null`: lança `NullPointerException`; aqui é tratado antes |
| Aritmética | `lista[i]` é `*(lista + i)`: o ponteiro anda pela memória | não existe; `get(i)` confere o limite |
| Tempo de vida | quem chama cuida: o ponteiro devolvido por `matriz_matching` vale enquanto `m` existir | o GC cuida: o objeto vive enquanto houver referência |

---

## 5. Testes espelhados

| Caso | `main.c` (C) | `MatrizCompatibilidadeTest` (Java) |
| :--- | :--- | :--- |
| 64 pares contra a tabela de referência | laço duplo sobre `ESPERADO[r][d]` | `@ParameterizedTest` com 64 linhas |
| 27 compatíveis / 37 incompatíveis | `CHECK(compativeis == 27, ...)` | `totalDePares` |
| Diagonal, O- doa para todos, AB+ recebe de todos | laço sobre os 8 tipos | `diagonal`, `universais` |
| Rh+ não doa para Rh-, AB+ não doa para O+ | dois `CHECK` | `incompativeisClassicos` |
| Tipo inválido | `(TipoSanguineo)-1` e `(TipoSanguineo)8` → 0 e `NULL` | `null` → `false` e lista vazia |
| Ordem exata do matching | `ORDEM[][]` terminado em `-1` | `ordemExata` |
| Matching não expõe o estado interno | não testável: o `const` pode ser derrubado por *cast* | `imutavel` (`add` lança exceção) |
| Consistência com a regra antiga | não se aplica (o C só tem a matriz) | `consistenteComTipoSanguineo` (compara com o `Map` do enum) |
| Como falha | macro `CHECK` conta falhas e o `main` devolve 1 (o `make test` quebra) | `assert*` do JUnit; o `mvn test` da esteira quebra |

A macro `CHECK` usa o idioma `do { ... } while (0)` para se comportar como um único comando dentro de um `if` sem
chaves, e `__VA_ARGS__` para repassar a mensagem ao `printf`. É o "JUnit de bolso" da versão C.

---

## 6. O que cada versão garante a mais

| A versão C garante... | A versão Java garante... |
| :--- | :--- |
| layout e tamanho exatos na memória (576 B contíguos, sem cabeçalho de objeto) | que não existe matriz sem inicializar (o construtor sempre roda) |
| zero alocação dinâmica e, por isso, nada para vazar | que índice inválido nunca lê lixo (limite conferido pela JVM) |
| custo previsível, sem pausa de coletor de lixo | `switch` exaustivo: tipo novo sem antígeno não compila |
| | imutabilidade real do matching (`List.copyOf`) e uso seguro entre *threads* |

---

## 7. As estruturas da AV2: lista FEFO, índice por hash e vizinho mais próximo

As classes Java do PI2-248 foram escritas sem coleções do `java.util` por dentro, e a versão C do PI2-247 segue a
mesma estrutura linha a linha: os mesmos nomes, os mesmos laços e o mesmo comentário em cada desempate. Por isso, as
diferenças abaixo são só de linguagem. Diferente da matriz, aqui as estruturas crescem com os dados, e o C passa
a usar `malloc`/`free`.

### 7.1 A bolsa: objeto com `null` × `struct` por valor com sentinelas

```c
#define SEM_DATA INT_MAX   /* equivale a data null no Java */
#define SEM_ID   LONG_MAX  /* equivale a id null no Java */

typedef struct {
    long id;
    TipoSanguineo tipo;
    int validade;   /* dia limite de uso; SEM_DATA = sem validade */
    int coleta;     /* dia da coleta; SEM_DATA = desconhecida */
} Bolsa;
```

- **Java:** `Bolsa` é uma entidade do domínio com `Long id`, `LocalDate dataColeta`, `Validade validade`, status e
  regras (`reservar`, `despachar`, ...). A `ListaFEFO` só lê três campos dela, pelos *getters*.
- **C:** `bolsa.h` copia **só esses três campos** (mais o tipo, que a tabela usa). As datas viram `int` (número do
  dia), já que o C não tem `LocalDate`, e comparar dois dias vira comparar dois inteiros (`a < b` no lugar de
  `isBefore`).
- **`null` → sentinela.** `int` e `long` não podem ser "nulos". O C usa o **maior valor do tipo** (`INT_MAX`,
  `LONG_MAX`) para representar "sem valor". Como a ordem é crescente, a sentinela cai sozinha no fim e reproduz a
  regra "nulos por último" do Java **sem nenhum `if`**. No Java, essa regra precisa de um método genérico à parte
  (`compararNulosPorUltimo`).
- **Valor × referência.** Uma `Bolsa` em C é **copiada** a cada atribuição ou chamada (`lista_inserir(l, b)`
  recebe uma cópia, e o nó guarda outra). No Java, a variável guarda uma referência, e todas as estruturas apontam
  para o mesmo objeto.

### 7.2 `ListaFEFO`: `new No` × `malloc`, coletor de lixo × `free`

```c
typedef struct NoFEFO {
    Bolsa bolsa;                 /* a bolsa mora DENTRO do nó (cópia) */
    struct NoFEFO *proximo;      /* auto-referência: usa o nome da struct, o typedef ainda não existe aqui */
} NoFEFO;

typedef struct { NoFEFO *inicio; int tamanho; } ListaFEFO;
```
```java
private static final class No {
    private final Bolsa bolsa;   // referência para a bolsa, que mora fora do nó
    private No proximo;
}
private No inicio;
private int tamanho;
```

| Trecho | C (`lista_fefo.c`) | Java (`ListaFEFO`) | O que muda |
| :--- | :--- | :--- | :--- |
| Criar a lista | `ListaFEFO l; lista_inicializar(&l);` | `new ListaFEFO()` | o C precisa zerar `inicio`/`tamanho` à mão; no Java, os campos começam `null`/`0` |
| Criar um nó | `NoFEFO *novo = malloc(sizeof *novo); if (novo == NULL) return -1;` | `No novo = new No(bolsa);` | `malloc` pode devolver `NULL`, e o C testa; no Java, falta de memória vira `OutOfMemoryError` |
| Bolsa sem validade | `if (b.validade == SEM_DATA) return -1;` | `throw new IllegalArgumentException(...)` | em C, o erro é um **código de retorno** (0 ok, -1 erro); em Java, é uma **exceção** |
| Inserir na posição | `while (atual->proximo != NULL && lista_comparar(&b, &atual->proximo->bolsa) >= 0)` | `while (atual.proximo != null && comparar(bolsa, atual.proximo.bolsa) >= 0)` | o laço é o mesmo; `->` segue o ponteiro, e `&` passa o endereço da bolsa para não copiá-la a cada comparação |
| Ver a primeira | `const Bolsa *lista_primeira(const ListaFEFO *l)` → `&l->inicio->bolsa` | `Bolsa primeira()` → `inicio.bolsa` | o C devolve um ponteiro **para dentro do nó**, que só vale até a próxima remoção (o `.h` avisa); a referência Java continua válida |
| Tirar a primeira | `int lista_remover_primeira(ListaFEFO *l, Bolsa *saida)`: copia em `*saida`, faz `free(no)` e devolve 1/0 | `Bolsa removerPrimeira()`: devolve a bolsa ou `null` | o C copia a bolsa **antes** do `free`, porque depois o nó não existe mais; "vazio" vira retorno 0 em vez de `null` |
| Comparar | `(a > b) - (a < b)` | `a.compareTo(b)` | o idioma do C devolve -1/0/1 sem *overflow* (`a - b` estouraria com `INT_MAX`) |
| Liberar | `lista_liberar(l)`: `while (lista_remover_primeira(l, NULL)) {}` | não existe | sem ela, todo nó vira vazamento, e o `make valgrind` falha |

O `lista_descartar_vencidas` é igual nos dois lados: como a lista é ordenada, as vencidas estão todas no início. A
diferença é que, em C, cada descarte é um `free`.

### 7.3 `TabelaHashEstoque`: baldes de ponteiros e uma `struct` dentro da outra

```c
typedef struct NoHash {
    TipoSanguineo chave;
    ListaFEFO fila;              /* a lista FEFO inteira mora DENTRO do nó do balde */
    struct NoHash *proximo;
} NoHash;

typedef struct { NoHash *baldes[CAPACIDADE_HASH]; } TabelaHashEstoque;   /* 7 ponteiros */
```
```java
private static final class NoHash {
    private final TipoSanguineo chave;
    private final ListaFEFO fila = new ListaFEFO();   // outro objeto no heap
    private NoHash proximo;
}
private final NoHash[] baldes = new NoHash[CAPACIDADE];
```

- **Composição por valor × por referência.** Em C, `ListaFEFO fila` é um campo embutido: um único `malloc` do
  `NoHash` já traz a lista junto. Em Java, são dois objetos (o `NoHash` e a `ListaFEFO`) ligados por referência.
- **A função de hash é idêntica:** `(int)tipo % CAPACIDADE_HASH` × `tipo.ordinal() % CAPACIDADE`. Com 7 baldes, A+ (0)
  e O- (7) colidem nos dois lados, e o teste "colisão de A+ e O-" existe nas duas versões.
- **Devolver a lista.** A função `fila()` do C devolve `&no->fila`, um ponteiro para o campo dentro do nó.
  `tabela_buscar` e `tabela_alocar` trabalham na lista por esse ponteiro. Em Java, `no.fila` já é uma referência.
- **Tipo inválido, de novo.** Como na matriz (seção 2.1), o C precisa do `tipo_valido()` antes de calcular o balde,
  porque `(TipoSanguineo)9 % 7` dá um balde válido para um tipo que não existe. Em Java, o único caso é `null`.
- **`alocar` usa a matriz da seção 2.7.** O C faz `const TipoSanguineo *doadores = matriz_matching(m, receptor, &qtd)`
  e `for (i = 0; i < qtd; i++)`; o Java faz `for (TipoSanguineo doador : matriz.matching(receptor))`. O par ponteiro +
  tamanho do C vira um `for-each` sobre a lista no Java. O desempate (`<` estrito, para o tipo idêntico ficar com a
  bolsa) é o mesmo. A bolsa alocada sai pelo parâmetro de saída `Bolsa *saida`, com retorno 1/0, em vez de
  `Bolsa`/`null`.
- **Na liberação, a ordem importa:**

  ```c
  NoHash *proximo = no->proximo;   /* guarda ANTES do free */
  lista_liberar(&no->fila);        /* primeiro os nós da lista, que estão em outro lugar do heap */
  free(no);                        /* depois o nó do balde */
  no = proximo;
  ```

  Ler `no->proximo` depois do `free(no)` é *use-after-free* (o AddressSanitizer do `make test` acusa). Liberar o
  `NoHash` antes da lista perderia o único caminho até os nós dela, e isso vazaria memória. Em Java, basta a tabela
  deixar de ser referenciada.

### 7.4 `VizinhoMaisProximo`: matriz achatada e retorno duplo

```c
double vizinho_calcular(const double *dist, int n, int origem, const int *destinos, int k, int *ordem);
```
```java
public record Rota(int[] ordem, double custo) {}
public static Rota calcular(double[][] dist, int origem, int[] destinos)
```

- **Matriz.** O Java recebe `double[][]`, um array de arrays em que cada linha é um objeto e sabe o próprio
  tamanho. O C recebe `const double *dist` com `n` à parte e calcula a posição à mão: `dist[atual * n + j]`
  ("ordem de linha"). É a mesma conta que o compilador faz para `int compativel[8][8]` (seção 3), só que escrita
  explicitamente, porque o `n` só é conhecido em tempo de execução.
- **Dois resultados.** O `record Rota` junta a ordem de visita e o custo num objeto. O C devolve o **custo** no
  retorno e escreve a **ordem** num vetor que **quem chama** aloca (`int *ordem`, com espaço para `k`). É o mesmo
  padrão do `int *qtd` da seção 2.7. Um custo `-1` sinaliza falta de memória, o que só funciona porque um custo
  real nunca é negativo.
- **Vetor auxiliar.** `boolean[] visitado = new boolean[k]` vira `int *visitado = calloc(k, sizeof *visitado)` (o
  `calloc` já zera a memória, como o `new` do Java) mais um `free(visitado)` antes do `return`.
- **O laço guloso é idêntico**, inclusive o `<` estrito, que deixa o empate com o destino que aparece antes. Para
  "sem aresta", o Java usa `Double.POSITIVE_INFINITY` e o C usa `INFINITY` de `<math.h>` (daí o `-lm` no `makefile`).

### 7.5 `AtendimentoPedidos`: o fluxo que junta os quatro algoritmos

```c
typedef struct { TipoSanguineo receptor; int destino; } Pedido;
double atendimento_atender(TabelaHashEstoque *t, const MatrizCompatibilidade *m, int hoje,
                           const double *dist, int n, int origem, const Pedido *pedidos, int p,
                           Bolsa *bolsas, int *atendido, int *ordem, int *paradas);
```
```java
public record Pedido(TipoSanguineo receptor, int destino) {}
public record Resultado(Bolsa[] bolsas, VizinhoMaisProximo.Rota rota) {}
public static Resultado atender(TabelaHashEstoque estoque, MatrizCompatibilidade matriz, LocalDate hoje,
                                double[][] dist, int origem, Pedido[] pedidos)
```

O laço é o mesmo nas duas versões: para cada pedido, `alocar` no hash (que usa o `matching` da matriz e a
frente da lista FEFO); se saiu bolsa e o hospital ainda não está marcado, ele entra como parada; no fim, o
vizinho mais próximo ordena as paradas.

- **Quatro saídas.** O Java devolve um `record Resultado` com o vetor de bolsas (posição `null` = pedido não
  atendido) e a `Rota`. O C não tem `null` para uma `struct` por valor, então usa um vetor paralelo
  `int *atendido` (1 ou 0) ao lado de `Bolsa *bolsas`, e escreve a rota em `int *ordem` com o tamanho em
  `int *paradas`. Todos os vetores são de **quem chama**, como em 7.4; o retorno fica só com o custo.
- **Vetores auxiliares.** `new boolean[dist.length]` e `new int[pedidos.length]` viram `calloc(n, ...)` e
  `malloc(p, ...)`. O C pede essa memória **antes** do primeiro `tabela_alocar`: se faltar, devolve `-1` sem ter
  tirado nenhuma bolsa do estoque. No Java a falta de memória é um `OutOfMemoryError`, que não precisa de
  tratamento manual.
- **Recorte do vetor.** O Java copia as `d` paradas para um vetor do tamanho certo com `System.arraycopy`,
  porque o `calcular` usa `destinos.length`. O C não precisa: passa o mesmo vetor com `k = d`.
- **De onde vem a matriz.** No Java, `AtendimentoPedidos.matrizDistancias` roda o Dijkstra do `GrafoRotas` da
  aplicação para cada par de nós, então a rota segue as ruas do grafo do `GrafoRotasConfig`. O C recebe a mesma
  matriz já pronta (`DIST_GRAFO` no `teste_av2.c`); o teste Java `atendimento_matrizVemDoGrafoDaAplicacao` garante
  que as duas são iguais.

### 7.6 Testes da AV2

Os 14 casos do `teste_av2.c` repetem os cenários dos 14 equivalentes do `EstruturasAV2Test`:
- 4 de FEFO: ordem por validade, desempate por coleta e id, descarte das vencidas e bolsa sem validade;
- 1 de colisão no hash;
- 3 de alocação: a que vence primeiro, empate que preserva o tipo universal, e bolsa vencida ou incompatível ignorada;
- 3 do vizinho mais próximo: o destino mais perto, empate e lista sem destinos;
- 3 do atendimento integrado: compatível por validade com rota só dos atendidos, dois pedidos no mesmo hospital
  (uma parada) e pedidos sem compatível (rota vazia).

O Java tem um 15º caso, sem par em C: confere que a matriz de distâncias gerada pelo Dijkstra do grafo da
aplicação é a `DIST_GRAFO` usada nos dois lados.

O C também roda com AddressSanitizer/UBSan e no Valgrind, que pegam erros de memória que **não existem** em Java:
vazamento, *use-after-free* e leitura fora do vetor.

---

## 8. Revisão

Combinado no ticket: os autores do Y1 (versão C, PI2-247) e do Y2 (versão Java, PI2-248) conferem se a comparação
descreve o código deles corretamente.

| Revisor | Parte | Situação |
| :--- | :--- | :--- |
| João Pedro (Y1, C) | seções 2, 3, 4 e 7 | Pendente (comentário no PR) |
| Micaella (Y2, Java) | seções 2, 5, 6 e 7 | Pendente (comentário no PR) |
