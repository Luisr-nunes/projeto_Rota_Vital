/*
 * atendimento.c — implementacao do atendimento integrado (ver atendimento.h).
 */
#include <stdlib.h>

#include "atendimento.h"
#include "vizinho_mais_proximo.h"

double atendimento_atender(TabelaHashEstoque *t, const MatrizCompatibilidade *m, int hoje,
                           const double *dist, int n, int origem, const Pedido *pedidos, int p,
                           Bolsa *bolsas, int *atendido, int *ordem, int *paradas) {
    /* aloca a memoria antes de mexer no estoque: se faltar, nenhuma bolsa e tirada */
    int *marcado = calloc((size_t)n, sizeof *marcado);
    int *destinos = malloc((size_t)(p > 0 ? p : 1) * sizeof *destinos);
    if (marcado == NULL || destinos == NULL) {
        free(marcado);
        free(destinos);
        return -1.0;
    }
    int d = 0;
    for (int i = 0; i < p; i++) {
        atendido[i] = tabela_alocar(t, pedidos[i].receptor, m, hoje, &bolsas[i]);
        int destino = pedidos[i].destino;
        if (atendido[i] && !marcado[destino]) {
            marcado[destino] = 1;
            destinos[d++] = destino;
        }
    }
    double custo = vizinho_calcular(dist, n, origem, destinos, d, ordem);
    *paradas = d;
    free(marcado);
    free(destinos);
    return custo;
}
