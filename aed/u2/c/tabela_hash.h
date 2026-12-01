/*
 * tabela_hash.h — Indice de estoque por hash (AED AV2).
 *
 * Espelha com.hemorede.algoritmos.TabelaHashEstoque: tipo sanguineo -> ListaFEFO, com encadeamento
 * separado. h(tipo) = tipo % CAPACIDADE_HASH. CAPACIDADE_HASH = 7 e primo e menor que os 8 tipos:
 * A+ (0) e O- (7) caem no mesmo balde, entao o encadeamento e exercitado de verdade.
 *
 * Complexidade: tabela_buscar e tabela_adicionar O(1 + alfa) para achar a lista (alfa = 8/7), mais
 * O(n) da insercao ordenada; tabela_alocar O(k) sobre os k <= 8 doadores do matching.
 */
#ifndef TABELA_HASH_H
#define TABELA_HASH_H

#include "bolsa.h"
#include "lista_fefo.h"
#include "matriz_compatibilidade.h"

#define CAPACIDADE_HASH 7

typedef struct NoHash {
    TipoSanguineo chave;
    ListaFEFO fila;
    struct NoHash *proximo;
} NoHash;

typedef struct {
    NoHash *baldes[CAPACIDADE_HASH];
} TabelaHashEstoque;

void tabela_inicializar(TabelaHashEstoque *t);

int tabela_hash(TipoSanguineo tipo);

/* Indexa a bolsa na lista FEFO do tipo dela. Devolve 0 se inseriu; -1 se tipo invalido, sem
 * validade ou sem memoria. */
int tabela_adicionar(TabelaHashEstoque *t, Bolsa b);

/* Lista FEFO do tipo; NULL se nenhuma bolsa desse tipo foi indexada. */
ListaFEFO *tabela_buscar(TabelaHashEstoque *t, TipoSanguineo tipo);

/*
 * Para o receptor, tira do indice a bolsa compativel que vence primeiro, olhando os doadores na
 * ordem do matching (empate de validade fica com o tipo que vem antes: o identico). Vencidas saem
 * da frente das listas. Devolve 1 e copia em *saida se alocou; 0 se nenhuma compativel e valida.
 */
int tabela_alocar(TabelaHashEstoque *t, TipoSanguineo receptor, const MatrizCompatibilidade *m,
                  int hoje, Bolsa *saida);

/* Libera listas e nos de todos os baldes. */
void tabela_liberar(TabelaHashEstoque *t);

#endif
