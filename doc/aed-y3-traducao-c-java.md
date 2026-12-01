# Y3 — Tradução comentada C ↔ Java: matriz de compatibilidade ABO/Rh 8×8 (AED U2)

Comparação trecho a trecho das duas implementações da matriz de compatibilidade doador × receptor que
estão no repositório, com foco no que muda entre as linguagens: **memória**, **ponteiros × referências** e
**structs × classes**. As duas seguem a mesma regra e passam pelos mesmos casos de teste.

| Versão | Arquivos | Testes |
| :--- | :--- | :--- |
| **C (Y1)** | [`aed/u2/c/matriz_compatibilidade.h`](../aed/u2/c/matriz_compatibilidade.h), [`matriz_compatibilidade.c`](../aed/u2/c/matriz_compatibilidade.c) | [`main.c`](../aed/u2/c/main.c): `make test` (AddressSanitizer + UBSan), `make valgrind` |
| **Java (Y2)** | [`MatrizCompatibilidade.java`](../rotavital/src/main/java/com/hemorede/estoque/negocio/dominio/MatrizCompatibilidade.java) (`estoque.negocio.dominio`) | [`MatrizCompatibilidadeTest`](../rotavital/src/test/java/com/hemorede/estoque/negocio/dominio/MatrizCompatibilidadeTest.java): `mvn test -Dtest=MatrizCompatibilidadeTest` |

Regras ABO/Rh, fontes e Big-O: [`aed-u2-compatibilidade.md`](aed-u2-compatibilidade.md). As estruturas do AV2
(`ListaFEFO`, `TabelaHashEstoque` e `VizinhoMaisProximo`, PI2-248) por enquanto só existem em Java. A seção 7
mostra como elas ficam em C, a partir dos comentários "Espelho em C" que já estão nas próprias classes.

**Conferido em 01/12/2026:** C com `gcc 15.2 -std=c99 -Wall -Wextra -pedantic`, sem warnings, **145 verificações e
0 falhas**; Java com **111 casos** do `MatrizCompatibilidadeTest` (84 da matriz e 27 do matching), todos verdes.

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
por isso usam `malloc`/`free`. A seção 7 volta a esse ponto nas estruturas do AV2.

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

## 7. As estruturas do AV2 em C (esboço)

As três classes do PI2-248 foram escritas em Java sem coleções do `java.util` por dentro, para que a tradução
fosse linha a linha, e cada uma documenta o seu "Espelho em C". O esboço abaixo segue esses comentários e as
convenções da U1. **Ele não está no repositório e não foi compilado:** serve para mostrar onde as diferenças das
seções 3 e 4 aparecem quando a estrutura cresce com os dados.

### 7.1 `ListaFEFO` → lista encadeada com `malloc`/`free`

```c
typedef struct NoFEFO {
    Bolsa bolsa;                 /* cópia por valor; no Java o nó guarda uma referência */
    struct NoFEFO *proximo;      /* auto-referência exige o nome da struct, não só o typedef */
} NoFEFO;

typedef struct { NoFEFO *inicio; int tamanho; } ListaFEFO;

int lista_inserir(ListaFEFO *l, Bolsa b) {
    NoFEFO *novo = malloc(sizeof *novo);       /* Java: new No(bolsa) */
    if (novo == NULL) return 0;                /* Java: OutOfMemoryError, não precisa testar */
    novo->bolsa = b;
    NoFEFO **p = &l->inicio;                   /* ponteiro para o ponteiro: dispensa o caso "inserir no início" */
    while (*p != NULL && comparar(&b, &(*p)->bolsa) >= 0) p = &(*p)->proximo;
    novo->proximo = *p;
    *p = novo;
    l->tamanho++;
    return 1;
}

int lista_remover_primeira(ListaFEFO *l, Bolsa *saida) {   /* parâmetro de saída, como em matriz_matching */
    if (l->inicio == NULL) return 0;
    NoFEFO *velho = l->inicio;
    *saida = velho->bolsa;
    l->inicio = velho->proximo;
    free(velho);                               /* Java: o nó perde a última referência e o GC recolhe */
    l->tamanho--;
    return 1;
}

void lista_liberar(ListaFEFO *l);              /* obrigatória no C; não existe no Java */
```

O `NoFEFO **p` é um idioma que não tem tradução direta em Java, porque não existe referência para referência. A
versão Java precisa de dois ramos (`if (inicio == null || ...)` e o `else` com `atual.proximo`).

### 7.2 `TabelaHashEstoque` → vetor de baldes com encadeamento separado

```c
#define CAPACIDADE 7
typedef struct NoHash { TipoSanguineo chave; ListaFEFO fila; struct NoHash *proximo; } NoHash;
typedef struct { NoHash *baldes[CAPACIDADE]; } TabelaHashEstoque;  /* Java: new NoHash[CAPACIDADE] */

static int hash(TipoSanguineo t) { return (int)t % CAPACIDADE; }    /* Java: tipo.ordinal() % CAPACIDADE */
```

Liberar a tabela em C significa percorrer os 7 baldes, liberar cada lista FEFO (todos os nós) e depois cada
`NoHash`, nessa ordem, porque liberar o `NoHash` antes perderia o ponteiro para a lista. No Java, basta a tabela
deixar de ser referenciada. O `alocar` usa o `matriz_matching` da seção 2.7, recebendo o ponteiro e o `qtd`.

### 7.3 `VizinhoMaisProximo` → vetores locais

```c
double vizinho_mais_proximo(int n, const double dist[n][n], int origem,
                            const int destinos[], int k, int ordem[]);  /* custo no retorno, ordem por saída */
```

O `record Rota(int[] ordem, double custo)` do Java vira **retorno + parâmetro de saída**, de novo pelo limite de
um retorno só. `boolean[] visitado = new boolean[k]` vira `int visitado[k]` (VLA do C99, na pilha) ou `calloc`
quando k é grande. `Double.POSITIVE_INFINITY` vira `INFINITY` de `<math.h>`.

---

## 8. Revisão

Combinado no ticket: os autores do Y1 (versão C) e do Y2 (versão Java) conferem se a comparação descreve o código
deles corretamente.

| Revisor | Parte | Situação |
| :--- | :--- | :--- |
| Autor(a) do Y1 (C) | seções 2, 3, 4 e 7 | ⏳ pendente (comentário no PR) |
| Autor(a) do Y2 (Java) | seções 2, 5, 6 e 7 | ⏳ pendente (comentário no PR) |
