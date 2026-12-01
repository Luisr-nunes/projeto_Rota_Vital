/*
 * tabela_hash.c — implementacao da TabelaHashEstoque (ver tabela_hash.h).
 */
#include <stdlib.h>

#include "tabela_hash.h"

void tabela_inicializar(TabelaHashEstoque *t) {
    for (int i = 0; i < CAPACIDADE_HASH; i++) {
        t->baldes[i] = NULL;
    }
}

int tabela_hash(TipoSanguineo tipo) {
    return (int)tipo % CAPACIDADE_HASH;
}

static int tipo_valido(TipoSanguineo tipo) {
    return (int)tipo >= 0 && (int)tipo < TOTAL_TIPOS;
}

/* Acha a lista do tipo no balde; se criar != 0 e nao existir, cria o no no inicio do balde. */
static ListaFEFO *fila(TabelaHashEstoque *t, TipoSanguineo tipo, int criar) {
    int i = tabela_hash(tipo);
    for (NoHash *no = t->baldes[i]; no != NULL; no = no->proximo) {
        if (no->chave == tipo) {
            return &no->fila;
        }
    }
    if (!criar) {
        return NULL;
    }
    NoHash *novo = malloc(sizeof *novo);
    if (novo == NULL) {
        return NULL;
    }
    novo->chave = tipo;
    lista_inicializar(&novo->fila);
    novo->proximo = t->baldes[i];
    t->baldes[i] = novo;
    return &novo->fila;
}

int tabela_adicionar(TabelaHashEstoque *t, Bolsa b) {
    if (!tipo_valido(b.tipo) || b.validade == SEM_DATA) {
        return -1;
    }
    ListaFEFO *l = fila(t, b.tipo, 1);
    if (l == NULL) {
        return -1;
    }
    return lista_inserir(l, b);
}

ListaFEFO *tabela_buscar(TabelaHashEstoque *t, TipoSanguineo tipo) {
    if (!tipo_valido(tipo)) {
        return NULL;
    }
    return fila(t, tipo, 0);
}

int tabela_alocar(TabelaHashEstoque *t, TipoSanguineo receptor, const MatrizCompatibilidade *m,
                  int hoje, Bolsa *saida) {
    int qtd = 0;
    const TipoSanguineo *doadores = matriz_matching(m, receptor, &qtd);
    ListaFEFO *origem = NULL;

    for (int i = 0; i < qtd; i++) {
        ListaFEFO *l = tabela_buscar(t, doadores[i]);
        if (l == NULL) {
            continue;
        }
        lista_descartar_vencidas(l, hoje);
        const Bolsa *candidata = lista_primeira(l);
        /* < estrito: no empate fica o doador que vem antes no matching (o tipo identico) */
        if (candidata != NULL && (origem == NULL || candidata->validade < lista_primeira(origem)->validade)) {
            origem = l;
        }
    }
    return origem == NULL ? 0 : lista_remover_primeira(origem, saida);
}

void tabela_liberar(TabelaHashEstoque *t) {
    for (int i = 0; i < CAPACIDADE_HASH; i++) {
        NoHash *no = t->baldes[i];
        while (no != NULL) {
            NoHash *proximo = no->proximo;
            lista_liberar(&no->fila);
            free(no);
            no = proximo;
        }
        t->baldes[i] = NULL;
    }
}
