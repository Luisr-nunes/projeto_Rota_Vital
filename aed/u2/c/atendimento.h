/*
 * atendimento.h — Atendimento integrado de pedidos (AED AV2).
 *
 * Espelha com.hemorede.algoritmos.AtendimentoPedidos: junta os quatro algoritmos num fluxo so.
 *   1. Para cada pedido, tabela_alocar acha a lista do tipo pelo hash, percorre os doadores na ordem
 *      do matching da matriz ABO/Rh e tira a bolsa que vence primeiro da lista FEFO.
 *   2. Os hospitais dos pedidos atendidos viram os destinos do vizinho mais proximo, saindo da origem.
 *
 * dist e a matriz n x n em ordem de linha com as menores distancias entre os nos. No Java ela sai do
 * Dijkstra do GrafoRotas da aplicacao (AtendimentoPedidos.matrizDistancias); aqui chega pronta.
 *
 * Complexidade com p pedidos e n nos: O(p * k) para alocar (k <= 8 doadores do matching) + O(n) do
 * vetor de marcacao + O(d^2) do vizinho mais proximo, d <= p destinos distintos.
 */
#ifndef ATENDIMENTO_H
#define ATENDIMENTO_H

#include "bolsa.h"
#include "matriz_compatibilidade.h"
#include "tabela_hash.h"

typedef struct {
    TipoSanguineo receptor;
    int destino;   /* indice do no na matriz dist */
} Pedido;

/*
 * Atende os p pedidos em ordem. Para cada i: atendido[i] = 1 e bolsas[i] recebe a bolsa alocada, ou
 * atendido[i] = 0 se nao havia compativel e valida. Pedido sem bolsa nao entra na rota; dois pedidos
 * no mesmo hospital viram uma parada so. ordem precisa de espaco para p inteiros e *paradas recebe
 * quantos destinos ela tem. Devolve o custo da rota; -1 se faltar memoria (nesse caso nenhuma bolsa
 * sai do estoque).
 */
double atendimento_atender(TabelaHashEstoque *t, const MatrizCompatibilidade *m, int hoje,
                           const double *dist, int n, int origem, const Pedido *pedidos, int p,
                           Bolsa *bolsas, int *atendido, int *ordem, int *paradas);

#endif
