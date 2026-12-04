package com.hemorede.algoritmos;

import com.hemorede.compartilhado.dominio.TipoSanguineo;
import com.hemorede.estoque.negocio.dominio.Bolsa;
import com.hemorede.estoque.negocio.dominio.MatrizCompatibilidade;
import com.hemorede.expedicao.negocio.dominio.GrafoRotas;

import java.time.LocalDate;

/**
 * Atendimento integrado de pedidos (AED AV2): junta os quatro algoritmos num fluxo só.
 *
 * <ol>
 *   <li>Para cada pedido, {@link TabelaHashEstoque#alocar} acha a lista do tipo pelo hash, percorre
 *       os doadores na ordem da {@link MatrizCompatibilidade} e tira a bolsa que vence primeiro da
 *       {@link ListaFEFO} (inserção ordenada).</li>
 *   <li>Os hospitais dos pedidos atendidos viram os destinos de {@link VizinhoMaisProximo}, que
 *       monta a ordem de entrega saindo do hemocentro.</li>
 * </ol>
 *
 * <p>As distâncias vêm do {@link GrafoRotas} da aplicação (o mesmo bean do {@code GrafoRotasConfig}):
 * {@link #matrizDistancias} roda o Dijkstra par a par e entrega a matriz n x n que o vizinho mais
 * próximo usa. Assim a rota respeita as ruas do grafo, não uma linha reta.</p>
 *
 * <p>Espelho em C: {@code aed/u2/c/atendimento.c}. O C recebe a matriz já calculada, porque o
 * Dijkstra é da parte de POO (Java) e não da AV2.</p>
 *
 * <p>Complexidade de {@link #atender} com p pedidos e n nós na matriz: O(p · k) para alocar (k ≤ 8
 * doadores do matching, cada um O(1 + α) no hash e O(1) na frente da lista, mais as vencidas
 * descartadas) + O(n) para o vetor de marcação + O(d²) do vizinho mais próximo, d ≤ p destinos
 * distintos. Total O(p · k + n + d²).</p>
 */
public final class AtendimentoPedidos {

    /** Pedido de uma bolsa para um receptor, a ser entregue no nó {@code destino} da matriz. */
    public record Pedido(TipoSanguineo receptor, int destino) {
    }

    /** {@code bolsas[i]} é a bolsa do pedido i, ou null se não havia compatível e válida. */
    public record Resultado(Bolsa[] bolsas, VizinhoMaisProximo.Rota rota) {
    }

    private AtendimentoPedidos() {
    }

    public static Resultado atender(TabelaHashEstoque estoque, MatrizCompatibilidade matriz, LocalDate hoje,
                                    double[][] dist, int origem, Pedido[] pedidos) {
        Bolsa[] bolsas = new Bolsa[pedidos.length];
        boolean[] marcado = new boolean[dist.length];
        int[] destinos = new int[pedidos.length];
        int d = 0;
        for (int i = 0; i < pedidos.length; i++) {
            bolsas[i] = estoque.alocar(pedidos[i].receptor(), matriz, hoje);
            int destino = pedidos[i].destino();
            // pedido sem bolsa não entra na rota; dois pedidos no mesmo hospital = uma parada só
            if (bolsas[i] != null && !marcado[destino]) {
                marcado[destino] = true;
                destinos[d++] = destino;
            }
        }
        int[] paradas = new int[d];
        System.arraycopy(destinos, 0, paradas, 0, d);
        return new Resultado(bolsas, VizinhoMaisProximo.calcular(dist, origem, paradas));
    }

    /**
     * Matriz de menores distâncias entre os nós, na ordem do vetor, pelo Dijkstra do grafo.
     * O(n² · (V + E) log V): n² chamadas ao Dijkstra; com os 6 nós do grafo da aplicação, 36 chamadas.
     */
    public static double[][] matrizDistancias(GrafoRotas grafo, String[] nos) {
        double[][] dist = new double[nos.length][nos.length];
        for (int i = 0; i < nos.length; i++) {
            for (int j = 0; j < nos.length; j++) {
                dist[i][j] = grafo.calcularMenorRota(nos[i], nos[j]).custoTotal();
            }
        }
        return dist;
    }
}
