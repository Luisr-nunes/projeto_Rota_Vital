/*
 * lista_fefo.h — FEFO por insercao ordenada (AED AV2).
 *
 * Espelha com.hemorede.algoritmos.ListaFEFO: lista simplesmente encadeada mantida em ordem de
 * validade; empate pela coleta mais antiga e depois pelo menor id. Cada no e um malloc; o no tirado
 * em lista_remover_primeira() recebe free (no Java, o coletor de lixo faz esse papel).
 *
 * Complexidade: lista_inserir O(n) (busca sequencial da posicao); lista_primeira e
 * lista_remover_primeira O(1); lista_descartar_vencidas O(v), v = vencidas na frente.
 */
#ifndef LISTA_FEFO_H
#define LISTA_FEFO_H

#include "bolsa.h"

typedef struct NoFEFO {
    Bolsa bolsa;
    struct NoFEFO *proximo;
} NoFEFO;

typedef struct {
    NoFEFO *inicio;
    int tamanho;
} ListaFEFO;

void lista_inicializar(ListaFEFO *l);

/* Insere na posicao FEFO. Devolve 0 se inseriu; -1 se a bolsa nao tem validade (o Java lanca
 * IllegalArgumentException) ou se faltou memoria. Empate fica atras (insercao estavel). */
int lista_inserir(ListaFEFO *l, Bolsa b);

/* Bolsa que vence primeiro, sem tirar; NULL se vazia. O ponteiro vale ate a proxima remocao. */
const Bolsa *lista_primeira(const ListaFEFO *l);

/* Tira a bolsa que vence primeiro e copia em *saida (pode ser NULL). Devolve 1 se tirou, 0 se vazia. */
int lista_remover_primeira(ListaFEFO *l, Bolsa *saida);

/* Tira da frente as bolsas com validade antes de hoje e devolve quantas saíram. */
int lista_descartar_vencidas(ListaFEFO *l, int hoje);

int lista_tamanho(const ListaFEFO *l);

/* Libera todos os nos. A lista fica vazia e pode ser reutilizada. */
void lista_liberar(ListaFEFO *l);

/* <0 se a sai antes de b, 0 se empatam, >0 se b sai antes. Validade, coleta, id; sentinelas por ultimo. */
int lista_comparar(const Bolsa *a, const Bolsa *b);

#endif
