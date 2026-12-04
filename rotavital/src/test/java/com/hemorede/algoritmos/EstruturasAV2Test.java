package com.hemorede.algoritmos;

import com.hemorede.compartilhado.dominio.HemoComponente;
import com.hemorede.compartilhado.dominio.TipoSanguineo;
import com.hemorede.estoque.negocio.dominio.Bolsa;
import com.hemorede.estoque.negocio.dominio.MatrizCompatibilidade;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;

import static com.hemorede.compartilhado.dominio.TipoSanguineo.*;
import static org.junit.jupiter.api.Assertions.*;

/**
 * Casos da AV2 de AED (Y2). A versão em C (Y1) deve repetir exatamente estes casos no main.c,
 * com os mesmos dados de entrada e as mesmas saídas esperadas.
 */
class EstruturasAV2Test {

    private static final LocalDate HOJE = LocalDate.of(2026, 12, 1);

    private static Bolsa bolsa(long id, TipoSanguineo tipo, int diasParaVencer, int diasDesdeColeta) {
        return Bolsa.builder().id(id).tipoSanguineo(tipo).hemoComponente(HemoComponente.HEMACIAS)
                .dataColeta(HOJE.minusDays(diasDesdeColeta)).dataValidade(HOJE.plusDays(diasParaVencer)).build();
    }

    // ---------- FEFO por inserção ordenada ----------

    @Test
    void fefo_insercaoForaDeOrdemSaiPorValidade() {
        ListaFEFO lista = new ListaFEFO();
        lista.inserir(bolsa(1, A_POS, 10, 1));
        lista.inserir(bolsa(2, A_POS, 2, 1));
        lista.inserir(bolsa(3, A_POS, 5, 1));

        assertEquals(3, lista.tamanho());
        assertEquals(2L, lista.removerPrimeira().getId());
        assertEquals(3L, lista.removerPrimeira().getId());
        assertEquals(1L, lista.removerPrimeira().getId());
        assertNull(lista.removerPrimeira());
        assertEquals(0, lista.tamanho());
    }

    @Test
    void fefo_mesmaValidadeDesempataPelaColetaMaisAntigaEDepoisPeloId() {
        ListaFEFO lista = new ListaFEFO();
        lista.inserir(bolsa(7, A_POS, 5, 1));
        lista.inserir(bolsa(9, A_POS, 5, 3));
        lista.inserir(bolsa(4, A_POS, 5, 1));

        assertEquals(9L, lista.removerPrimeira().getId());
        assertEquals(4L, lista.removerPrimeira().getId());
        assertEquals(7L, lista.removerPrimeira().getId());
    }

    @Test
    void fefo_descartaSoAsVencidasDaFrente() {
        ListaFEFO lista = new ListaFEFO();
        lista.inserir(bolsa(1, A_POS, -2, 40));
        lista.inserir(bolsa(2, A_POS, 0, 40));
        lista.inserir(bolsa(3, A_POS, -1, 40));

        assertEquals(2, lista.descartarVencidas(HOJE));
        assertEquals(2L, lista.primeira().getId());
        assertEquals(1, lista.tamanho());
    }

    @Test
    void fefo_rejeitaBolsaSemValidade() {
        Bolsa semValidade = Bolsa.builder().id(1L).tipoSanguineo(A_POS).build();

        assertThrows(IllegalArgumentException.class, () -> new ListaFEFO().inserir(semValidade));
    }

    // ---------- Índice por hash ----------

    @Test
    void hash_colisaoDeAPosEONegFicaEmListasSeparadas() {
        assertEquals(TabelaHashEstoque.hash(A_POS), TabelaHashEstoque.hash(O_NEG));

        TabelaHashEstoque indice = new TabelaHashEstoque();
        indice.adicionar(bolsa(1, A_POS, 5, 1));
        indice.adicionar(bolsa(2, O_NEG, 5, 1));
        indice.adicionar(bolsa(3, O_NEG, 9, 1));

        assertEquals(1, indice.buscar(A_POS).tamanho());
        assertEquals(2, indice.buscar(O_NEG).tamanho());
        assertNull(indice.buscar(B_POS));
    }

    @Test
    void alocar_escolheACompativelQueVencePrimeiro() {
        TabelaHashEstoque indice = new TabelaHashEstoque();
        indice.adicionar(bolsa(1, A_POS, 10, 1));
        indice.adicionar(bolsa(2, O_NEG, 2, 1));

        assertEquals(2L, indice.alocar(A_POS, new MatrizCompatibilidade(), HOJE).getId());
        assertEquals(1, indice.buscar(A_POS).tamanho());
        assertEquals(0, indice.buscar(O_NEG).tamanho());
    }

    @Test
    void alocar_mesmaValidadePreservaOTipoUniversal() {
        TabelaHashEstoque indice = new TabelaHashEstoque();
        indice.adicionar(bolsa(1, O_NEG, 5, 1));
        indice.adicionar(bolsa(2, A_POS, 5, 1));

        assertEquals(2L, indice.alocar(A_POS, new MatrizCompatibilidade(), HOJE).getId());
    }

    @Test
    void alocar_ignoraVencidaEIncompativel() {
        TabelaHashEstoque indice = new TabelaHashEstoque();
        indice.adicionar(bolsa(1, O_NEG, -1, 40));
        indice.adicionar(bolsa(2, AB_POS, 10, 1));
        indice.adicionar(bolsa(3, A_POS, 5, 1));

        assertEquals(3L, indice.alocar(A_POS, new MatrizCompatibilidade(), HOJE).getId());
        assertNull(indice.alocar(O_NEG, new MatrizCompatibilidade(), HOJE));
        assertEquals(1, indice.buscar(AB_POS).tamanho());
    }

    // ---------- Vizinho mais próximo ----------

    private static final double[][] DIST = {
            {0, 4, 1, 7},
            {4, 0, 2, 3},
            {1, 2, 0, 6},
            {7, 3, 6, 0},
    };

    @Test
    void vizinho_vaiSempreAoDestinoMaisPerto() {
        VizinhoMaisProximo.Rota rota = VizinhoMaisProximo.calcular(DIST, 0, new int[]{1, 2, 3});

        assertArrayEquals(new int[]{2, 1, 3}, rota.ordem());
        assertEquals(6.0, rota.custo());
    }

    @Test
    void vizinho_empateFicaComODestinoQueVemAntes() {
        double[][] dist = {
                {0, 5, 5},
                {5, 0, 1},
                {5, 1, 0},
        };

        assertArrayEquals(new int[]{2, 1}, VizinhoMaisProximo.calcular(dist, 0, new int[]{2, 1}).ordem());
    }

    @Test
    void vizinho_semDestinosCustoZero() {
        VizinhoMaisProximo.Rota rota = VizinhoMaisProximo.calcular(DIST, 0, new int[0]);

        assertEquals(0, rota.ordem().length);
        assertEquals(0.0, rota.custo());
    }

    // ---------- Atendimento integrado: hash + matriz ABO/Rh + FEFO + vizinho mais próximo ----------

    /** Menores distâncias do grafo da aplicação (N0 hemocentro, N1..N5 hospitais), pelo Dijkstra. */
    private static final double[][] DIST_GRAFO = {
            {0, 18, 15, 20, 17, 10},
            {18, 0, 28, 25, 22, 20},
            {15, 28, 0, 22, 12, 8},
            {20, 25, 22, 0, 33, 14},
            {17, 22, 12, 33, 0, 19},
            {10, 20, 8, 14, 19, 0},
    };

    @Test
    void atendimento_matrizVemDoGrafoDaAplicacao() {
        String[] nos = {DadosSinteticos.N0_HEMOCENTRO, DadosSinteticos.N1_HOSPITAL_NORTE,
                DadosSinteticos.N2_HOSPITAL_SUL, DadosSinteticos.N3_HOSPITAL_LESTE,
                DadosSinteticos.N4_HOSPITAL_OESTE, DadosSinteticos.N5_HOSPITAL_CENTRAL_II};

        double[][] dist = AtendimentoPedidos.matrizDistancias(DadosSinteticos.criarGrafoRotaVital(), nos);

        for (int i = 0; i < nos.length; i++) {
            assertArrayEquals(DIST_GRAFO[i], dist[i], "linha " + i);
        }
    }

    @Test
    void atendimento_alocaCompativelPorValidadeERoteiaSoOsAtendidos() {
        TabelaHashEstoque estoque = new TabelaHashEstoque();
        estoque.adicionar(bolsa(1, A_POS, 10, 1));
        estoque.adicionar(bolsa(2, O_NEG, 2, 1));
        estoque.adicionar(bolsa(3, B_POS, 4, 1));
        AtendimentoPedidos.Pedido[] pedidos = {
                new AtendimentoPedidos.Pedido(A_POS, 1),
                new AtendimentoPedidos.Pedido(O_NEG, 3),
                new AtendimentoPedidos.Pedido(AB_POS, 2),
        };

        AtendimentoPedidos.Resultado r = AtendimentoPedidos.atender(
                estoque, new MatrizCompatibilidade(), HOJE, DIST_GRAFO, 0, pedidos);

        assertEquals(2L, r.bolsas()[0].getId());   // A+ leva a O- que vence em 2 dias
        assertNull(r.bolsas()[1]);                 // O- só recebe O-, que já saiu
        assertEquals(3L, r.bolsas()[2].getId());   // AB+ leva a B+ (4 dias) antes da A+ (10 dias)
        assertArrayEquals(new int[]{2, 1}, r.rota().ordem());  // Leste fica fora: pedido sem bolsa
        assertEquals(43.0, r.rota().custo());      // N0->N2 15 + N2->N1 28 (via N5)
        assertEquals(1, estoque.buscar(A_POS).tamanho());
    }

    @Test
    void atendimento_doisPedidosNoMesmoHospitalUmaParada() {
        TabelaHashEstoque estoque = new TabelaHashEstoque();
        estoque.adicionar(bolsa(1, O_NEG, 3, 1));
        estoque.adicionar(bolsa(2, A_POS, 5, 1));
        AtendimentoPedidos.Pedido[] pedidos = {
                new AtendimentoPedidos.Pedido(O_NEG, 4),
                new AtendimentoPedidos.Pedido(A_POS, 4),
        };

        AtendimentoPedidos.Resultado r = AtendimentoPedidos.atender(
                estoque, new MatrizCompatibilidade(), HOJE, DIST_GRAFO, 0, pedidos);

        assertEquals(1L, r.bolsas()[0].getId());
        assertEquals(2L, r.bolsas()[1].getId());
        assertArrayEquals(new int[]{4}, r.rota().ordem());
        assertEquals(17.0, r.rota().custo());
    }

    @Test
    void atendimento_semCompativelNaoSaiRota() {
        TabelaHashEstoque estoque = new TabelaHashEstoque();
        estoque.adicionar(bolsa(1, AB_POS, 10, 1));
        AtendimentoPedidos.Pedido[] pedidos = {
                new AtendimentoPedidos.Pedido(O_NEG, 1),
                new AtendimentoPedidos.Pedido(A_NEG, 2),
        };

        AtendimentoPedidos.Resultado r = AtendimentoPedidos.atender(
                estoque, new MatrizCompatibilidade(), HOJE, DIST_GRAFO, 0, pedidos);

        assertNull(r.bolsas()[0]);
        assertNull(r.bolsas()[1]);
        assertEquals(0, r.rota().ordem().length);
        assertEquals(0.0, r.rota().custo());
        assertEquals(1, estoque.buscar(AB_POS).tamanho());   // AB+ não serve O- nem A-
    }
}
