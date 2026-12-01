/*
 * lista_fefo.c — implementacao da ListaFEFO (ver lista_fefo.h).
 */
#include <stdlib.h>

#include "lista_fefo.h"

/* Comparacao com "sentinela por ultimo": como SEM_DATA e SEM_ID sao os maiores valores do tipo,
 * a ordem crescente ja coloca o equivalente ao null do Java no fim. */
static int comparar_int(int a, int b) {
    return (a > b) - (a < b);
}

static int comparar_long(long a, long b) {
    return (a > b) - (a < b);
}

int lista_comparar(const Bolsa *a, const Bolsa *b) {
    int cmp = comparar_int(a->validade, b->validade);
    if (cmp == 0) {
        cmp = comparar_int(a->coleta, b->coleta);
    }
    if (cmp == 0) {
        cmp = comparar_long(a->id, b->id);
    }
    return cmp;
}

void lista_inicializar(ListaFEFO *l) {
    l->inicio = NULL;
    l->tamanho = 0;
}

int lista_inserir(ListaFEFO *l, Bolsa b) {
    if (b.validade == SEM_DATA) {
        return -1;
    }
    NoFEFO *novo = malloc(sizeof *novo);
    if (novo == NULL) {
        return -1;
    }
    novo->bolsa = b;

    if (l->inicio == NULL || lista_comparar(&b, &l->inicio->bolsa) < 0) {
        novo->proximo = l->inicio;
        l->inicio = novo;
    } else {
        NoFEFO *atual = l->inicio;
        /* anda enquanto o proximo sai antes ou empata: empate fica atras (insercao estavel) */
        while (atual->proximo != NULL && lista_comparar(&b, &atual->proximo->bolsa) >= 0) {
            atual = atual->proximo;
        }
        novo->proximo = atual->proximo;
        atual->proximo = novo;
    }
    l->tamanho++;
    return 0;
}

const Bolsa *lista_primeira(const ListaFEFO *l) {
    return l->inicio == NULL ? NULL : &l->inicio->bolsa;
}

int lista_remover_primeira(ListaFEFO *l, Bolsa *saida) {
    if (l->inicio == NULL) {
        return 0;
    }
    NoFEFO *no = l->inicio;
    if (saida != NULL) {
        *saida = no->bolsa;
    }
    l->inicio = no->proximo;
    free(no);
    l->tamanho--;
    return 1;
}

int lista_descartar_vencidas(ListaFEFO *l, int hoje) {
    int descartadas = 0;
    /* a lista e ordenada por validade, entao as vencidas estao todas no inicio */
    while (l->inicio != NULL && l->inicio->bolsa.validade < hoje) {
        lista_remover_primeira(l, NULL);
        descartadas++;
    }
    return descartadas;
}

int lista_tamanho(const ListaFEFO *l) {
    return l->tamanho;
}

void lista_liberar(ListaFEFO *l) {
    while (lista_remover_primeira(l, NULL)) {
    }
}
