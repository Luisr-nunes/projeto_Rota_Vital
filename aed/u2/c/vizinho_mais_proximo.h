/*
 * vizinho_mais_proximo.h — Roteirizacao por vizinho mais proximo (AED AV2).
 *
 * Espelha com.hemorede.algoritmos.VizinhoMaisProximo: saindo da origem, vai sempre ao destino ainda
 * nao visitado mais perto, por busca sequencial. Rota aberta (nao volta a origem). Heuristica gulosa:
 * nao garante a menor rota total, mas e O(k^2) para k destinos.
 *
 * dist e uma matriz n x n em ordem de linha (dist[i * n + j]); sem aresta = INFINITY.
 */
#ifndef VIZINHO_MAIS_PROXIMO_H
#define VIZINHO_MAIS_PROXIMO_H

/*
 * Grava em ordem[0..k-1] a sequencia de visita e devolve o custo total. ordem precisa ter espaco para
 * k inteiros. Com k = 0 devolve 0 e nao escreve nada. Devolve -1 se faltar memoria.
 */
double vizinho_calcular(const double *dist, int n, int origem, const int *destinos, int k, int *ordem);

#endif
