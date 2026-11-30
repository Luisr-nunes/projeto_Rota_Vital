package com.hemorede.algoritmos;

/**
 * Roteirização por vizinho mais próximo (AED AV2): saindo da origem, vai sempre ao destino ainda
 * não visitado mais perto, por busca sequencial. Rota aberta (não volta à origem).
 *
 * <p>Heurística gulosa: não garante a menor rota total (o menor caminho entre dois pontos é o
 * Dijkstra de {@code GrafoRotas}), mas é O(k²) para k destinos e se traduz direto para C.</p>
 *
 * <p>Espelho em C: {@code double dist[n][n]}, {@code int destinos[k]}, {@code int visitado[k]} e
 * {@code int ordem[k]}. Sem aresta entre dois nós = {@code Double.POSITIVE_INFINITY} ({@code INFINITY} no C).</p>
 */
public final class VizinhoMaisProximo {

    public record Rota(int[] ordem, double custo) {
    }

    private VizinhoMaisProximo() {
    }

    public static Rota calcular(double[][] dist, int origem, int[] destinos) {
        int k = destinos.length;
        boolean[] visitado = new boolean[k];
        int[] ordem = new int[k];
        int atual = origem;
        double custo = 0;
        for (int passo = 0; passo < k; passo++) {
            int melhor = -1;
            for (int j = 0; j < k; j++) {
                // < estrito: no empate fica o destino que aparece antes no vetor
                if (!visitado[j] && (melhor == -1 || dist[atual][destinos[j]] < dist[atual][destinos[melhor]])) {
                    melhor = j;
                }
            }
            visitado[melhor] = true;
            ordem[passo] = destinos[melhor];
            custo += dist[atual][destinos[melhor]];
            atual = destinos[melhor];
        }
        return new Rota(ordem, custo);
    }
}
