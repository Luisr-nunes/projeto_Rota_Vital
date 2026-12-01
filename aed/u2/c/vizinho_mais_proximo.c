/*
 * vizinho_mais_proximo.c — implementacao do vizinho mais proximo (ver vizinho_mais_proximo.h).
 */
#include <stdlib.h>

#include "vizinho_mais_proximo.h"

double vizinho_calcular(const double *dist, int n, int origem, const int *destinos, int k, int *ordem) {
    if (k == 0) {
        return 0.0;
    }
    int *visitado = calloc((size_t)k, sizeof *visitado);
    if (visitado == NULL) {
        return -1.0;
    }
    int atual = origem;
    double custo = 0.0;

    for (int passo = 0; passo < k; passo++) {
        int melhor = -1;
        for (int j = 0; j < k; j++) {
            /* < estrito: no empate fica o destino que aparece antes no vetor */
            if (!visitado[j] && (melhor == -1
                    || dist[atual * n + destinos[j]] < dist[atual * n + destinos[melhor]])) {
                melhor = j;
            }
        }
        visitado[melhor] = 1;
        ordem[passo] = destinos[melhor];
        custo += dist[atual * n + destinos[melhor]];
        atual = destinos[melhor];
    }
    free(visitado);
    return custo;
}
