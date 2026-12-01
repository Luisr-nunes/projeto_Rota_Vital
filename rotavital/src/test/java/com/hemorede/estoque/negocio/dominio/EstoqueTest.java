package com.hemorede.estoque.negocio.dominio;

import com.hemorede.compartilhado.dominio.HemoComponente;
import com.hemorede.compartilhado.dominio.TipoSanguineo;
import com.hemorede.exception.DadosBolsaInvalidosException;
import com.hemorede.exception.EstoqueCompativelInsuficienteException;
import com.hemorede.exception.NenhumaBolsaCompativelException;
import com.hemorede.exception.TransicaoStatusInvalidaException;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.List;

import static com.hemorede.compartilhado.dominio.TipoSanguineo.*;
import static org.junit.jupiter.api.Assertions.*;

/** Invariantes do agregado Estoque (Seção B), testadas em Java puro: sem Spring, sem banco. */
@DisplayName("Estoque (agregado) - invariantes I1 a I5")
class EstoqueTest {

    private static final LocalDate HOJE = LocalDate.of(2026, 11, 27);

    private static Bolsa bolsa(long id, TipoSanguineo tipo, int diasParaVencer) {
        return Bolsa.builder().id(id).tipoSanguineo(tipo).hemoComponente(HemoComponente.HEMACIAS)
                .dataColeta(HOJE.minusDays(10)).dataValidade(HOJE.plusDays(diasParaVencer))
                .status(StatusBolsa.DISPONIVEL).build();
    }

    private static PedidoDeReserva pedido(TipoSanguineo receptor, int quantidade) {
        return PedidoDeReserva.de(HemoComponente.HEMACIAS, receptor, quantidade);
    }

    @Nested
    @DisplayName("Reserva")
    class Reserva {

        @Test
        @DisplayName("I1: bolsa vencida nunca é reservada")
        void vencidaNaoSai() {
            Bolsa vencida = bolsa(1, A_POS, -1);
            Estoque estoque = Estoque.dasBolsas(List.of(vencida));

            assertThrows(NenhumaBolsaCompativelException.class, () -> estoque.reservar(pedido(A_POS, 1), HOJE));
            assertEquals(StatusBolsa.DISPONIVEL, vencida.getStatus());
        }

        @Test
        @DisplayName("I1: bolsa que vence hoje ainda pode sair; a de ontem não")
        void venceHojeAindaServe() {
            Bolsa venceHoje = bolsa(1, A_POS, 0);
            Bolsa ontem = bolsa(2, A_POS, -1);

            List<Bolsa> reservadas = Estoque.dasBolsas(List.of(ontem, venceHoje)).reservar(pedido(A_POS, 1), HOJE);

            assertEquals(List.of(venceHoje), reservadas);
        }

        @Test
        @DisplayName("I2: só bolsa compatível ABO/Rh atende o receptor")
        void soCompativel() {
            Bolsa abNeg = bolsa(1, AB_NEG, 10);
            Estoque estoque = Estoque.dasBolsas(List.of(abNeg));

            assertThrows(NenhumaBolsaCompativelException.class, () -> estoque.reservar(pedido(O_NEG, 1), HOJE));
            assertEquals(StatusBolsa.DISPONIVEL, abNeg.getStatus());
        }

        @Test
        @DisplayName("I2: O- doa para qualquer receptor")
        void oNegativoDoaParaTodos() {
            for (TipoSanguineo receptor : TipoSanguineo.values()) {
                Bolsa oNeg = bolsa(1, O_NEG, 5);
                assertEquals(List.of(oNeg), Estoque.dasBolsas(List.of(oNeg)).reservar(pedido(receptor, 1), HOJE));
            }
        }

        @Test
        @DisplayName("I3: sai primeiro a bolsa que vence antes, independentemente da ordem de entrada")
        void fefo() {
            Bolsa tarde = bolsa(1, O_POS, 20);
            Bolsa cedo = bolsa(2, O_POS, 3);
            Bolsa meio = bolsa(3, O_POS, 9);

            List<Bolsa> reservadas = Estoque.dasBolsas(List.of(tarde, cedo, meio)).reservar(pedido(O_POS, 2), HOJE);

            assertEquals(List.of(cedo, meio), reservadas);
            assertEquals(StatusBolsa.DISPONIVEL, tarde.getStatus());
        }

        @Test
        @DisplayName("I3: na mesma validade, sai o tipo idêntico e o O- fica no estoque")
        void empatePreservaUniversal() {
            Bolsa oNeg = bolsa(1, O_NEG, 5);
            Bolsa aPos = bolsa(2, A_POS, 5);

            List<Bolsa> reservadas = Estoque.dasBolsas(List.of(oNeg, aPos)).reservar(pedido(A_POS, 1), HOJE);

            assertEquals(List.of(aPos), reservadas);
            assertEquals(StatusBolsa.DISPONIVEL, oNeg.getStatus());
        }

        @Test
        @DisplayName("I4: sem bolsas suficientes, nenhuma muda de status")
        void tudoOuNada() {
            Bolsa a = bolsa(1, O_POS, 3);
            Bolsa b = bolsa(2, O_POS, 4);
            Estoque estoque = Estoque.dasBolsas(List.of(a, b));

            var ex = assertThrows(EstoqueCompativelInsuficienteException.class,
                    () -> estoque.reservar(pedido(O_POS, 3), HOJE));

            assertNotNull(ex.getMessage());
            assertEquals(StatusBolsa.DISPONIVEL, a.getStatus());
            assertEquals(StatusBolsa.DISPONIVEL, b.getStatus());
        }

        @Test
        @DisplayName("I5: bolsa que não está DISPONIVEL não é reservada")
        void soDisponivel() {
            Bolsa jaReservada = Bolsa.builder().id(1L).tipoSanguineo(O_POS).hemoComponente(HemoComponente.HEMACIAS)
                    .dataColeta(HOJE.minusDays(5)).dataValidade(HOJE.plusDays(5)).status(StatusBolsa.RESERVADA).build();
            Estoque estoque = Estoque.dasBolsas(List.of(jaReservada));

            assertThrows(NenhumaBolsaCompativelException.class, () -> estoque.reservar(pedido(O_POS, 1), HOJE));
            assertEquals(StatusBolsa.RESERVADA, jaReservada.getStatus());
        }

        @Test
        @DisplayName("Só considera bolsas do hemocomponente pedido")
        void filtraPorComponente() {
            Bolsa plasma = Bolsa.builder().id(1L).tipoSanguineo(O_POS).hemoComponente(HemoComponente.PLASMA)
                    .dataColeta(HOJE.minusDays(5)).dataValidade(HOJE.plusDays(5)).build();

            assertThrows(NenhumaBolsaCompativelException.class,
                    () -> Estoque.dasBolsas(List.of(plasma)).reservar(pedido(O_POS, 1), HOJE));
        }

        @Test
        @DisplayName("As bolsas reservadas passam a RESERVADA")
        void marcaComoReservada() {
            Bolsa a = bolsa(1, A_POS, 3);

            Estoque.dasBolsas(List.of(a)).reservar(pedido(A_POS, 1), HOJE);

            assertEquals(StatusBolsa.RESERVADA, a.getStatus());
        }
    }

    @Nested
    @DisplayName("Registro e expurgo")
    class RegistroEExpurgo {

        @Test
        @DisplayName("registrar cria a bolsa DISPONIVEL com o doador pelo identificador")
        void registra() {
            var coleta = new BolsaColetada(9L, O_POS, HemoComponente.HEMACIAS, HOJE, HOJE.plusDays(35));
            Estoque estoque = Estoque.dasBolsas(List.of());

            Bolsa nova = estoque.registrar(coleta, HOJE);

            assertEquals(StatusBolsa.DISPONIVEL, nova.getStatus());
            assertEquals(9L, nova.getDoadorId());
            assertEquals(HOJE.plusDays(35), nova.getDataValidade());
            assertEquals(1, estoque.getBolsas().size());
        }

        @Test
        @DisplayName("registrar recusa validade acima do prazo do componente (RN-03)")
        void registraRecusaValidadeInvalida() {
            var coleta = new BolsaColetada(9L, O_POS, HemoComponente.PLAQUETAS, HOJE, HOJE.plusDays(10));
            Estoque estoque = Estoque.dasBolsas(List.of());

            assertThrows(DadosBolsaInvalidosException.class, () -> estoque.registrar(coleta, HOJE));
            assertTrue(estoque.getBolsas().isEmpty());
        }

        @Test
        @DisplayName("expurgo descarta só as DISPONIVEL vencidas")
        void expurga() {
            Bolsa vencida = bolsa(1, A_POS, -2);
            Bolsa valida = bolsa(2, A_POS, 4);
            Bolsa reservadaVencida = Bolsa.builder().id(3L).tipoSanguineo(A_POS).hemoComponente(HemoComponente.HEMACIAS)
                    .dataColeta(HOJE.minusDays(40)).dataValidade(HOJE.minusDays(1)).status(StatusBolsa.RESERVADA).build();

            List<Bolsa> descartadas = Estoque.dasBolsas(List.of(vencida, valida, reservadaVencida)).expurgarVencidas(HOJE);

            assertEquals(List.of(vencida), descartadas);
            assertEquals(StatusBolsa.DESCARTADA, vencida.getStatus());
            assertEquals(StatusBolsa.DISPONIVEL, valida.getStatus());
            assertEquals(StatusBolsa.RESERVADA, reservadaVencida.getStatus());
        }
    }

    @Nested
    @DisplayName("Movimentação das bolsas pela raiz")
    class Movimentacao {

        private Bolsa comStatus(long id, StatusBolsa status) {
            return Bolsa.builder().id(id).tipoSanguineo(O_POS).hemoComponente(HemoComponente.HEMACIAS)
                    .dataColeta(HOJE.minusDays(10)).dataValidade(HOJE.plusDays(20)).status(status).build();
        }

        private Bolsa doDoador(long id, long doadorId, StatusBolsa status) {
            return Bolsa.builder().id(id).doadorId(doadorId).tipoSanguineo(O_POS).hemoComponente(HemoComponente.HEMACIAS)
                    .dataColeta(HOJE.minusDays(10)).dataValidade(HOJE.plusDays(20)).status(status).build();
        }

        @Test
        @DisplayName("despachar leva para EM_TRANSITO só as RESERVADA dos ids pedidos")
        void despacharSoReservadasDosIds() {
            Bolsa reservada = comStatus(1, StatusBolsa.RESERVADA);
            Bolsa outraReservada = comStatus(2, StatusBolsa.RESERVADA);
            Bolsa disponivel = comStatus(3, StatusBolsa.DISPONIVEL);
            Estoque estoque = Estoque.dasBolsas(List.of(reservada, outraReservada, disponivel));

            List<Bolsa> despachadas = estoque.despachar(List.of(1L, 3L));

            assertEquals(List.of(reservada), despachadas);
            assertEquals(StatusBolsa.EM_TRANSITO, reservada.getStatus());
            assertEquals(StatusBolsa.RESERVADA, outraReservada.getStatus());
            assertEquals(StatusBolsa.DISPONIVEL, disponivel.getStatus());
        }

        @Test
        @DisplayName("confirmar a entrega passa RESERVADA e EM_TRANSITO para UTILIZADA")
        void confirmarEntrega() {
            Bolsa reservada = comStatus(1, StatusBolsa.RESERVADA);
            Bolsa emTransito = comStatus(2, StatusBolsa.EM_TRANSITO);

            Estoque.dasBolsas(List.of(reservada, emTransito)).confirmarEntrega(List.of(1L, 2L));

            assertEquals(StatusBolsa.UTILIZADA, reservada.getStatus());
            assertEquals(StatusBolsa.UTILIZADA, emTransito.getStatus());
        }

        @Test
        @DisplayName("confirmar a entrega é tudo ou nada: com uma bolsa DISPONIVEL, nenhuma muda")
        void confirmarEntregaTudoOuNada() {
            Bolsa reservada = comStatus(1, StatusBolsa.RESERVADA);
            Bolsa disponivel = comStatus(2, StatusBolsa.DISPONIVEL);
            Estoque estoque = Estoque.dasBolsas(List.of(reservada, disponivel));

            assertThrows(TransicaoStatusInvalidaException.class, () -> estoque.confirmarEntrega(List.of(1L, 2L)));
            assertEquals(StatusBolsa.RESERVADA, reservada.getStatus());
            assertEquals(StatusBolsa.DISPONIVEL, disponivel.getStatus());
        }

        @Test
        @DisplayName("corrigir o tipo do doador muda só as bolsas DISPONIVEL dele")
        void corrigirTipoDoDoador() {
            Bolsa disponivel = doDoador(1, 9, StatusBolsa.DISPONIVEL);
            Bolsa utilizada = doDoador(2, 9, StatusBolsa.UTILIZADA);
            Bolsa deOutroDoador = doDoador(3, 8, StatusBolsa.DISPONIVEL);

            Estoque.dasBolsas(List.of(disponivel, utilizada, deOutroDoador)).corrigirTipoDoDoador(9L, A_NEG);

            assertEquals(A_NEG, disponivel.getTipoSanguineo());
            assertEquals(O_POS, utilizada.getTipoSanguineo());
            assertEquals(O_POS, deOutroDoador.getTipoSanguineo());
        }

        @Test
        @DisplayName("corrigir o tipo é recusado se o doador tem bolsa reservada ou em trânsito")
        void corrigirTipoComBolsaEmUso() {
            Bolsa disponivel = doDoador(1, 9, StatusBolsa.DISPONIVEL);
            Bolsa emTransito = doDoador(2, 9, StatusBolsa.EM_TRANSITO);
            Estoque estoque = Estoque.dasBolsas(List.of(disponivel, emTransito));

            assertThrows(TransicaoStatusInvalidaException.class, () -> estoque.corrigirTipoDoDoador(9L, A_NEG));
            assertEquals(O_POS, disponivel.getTipoSanguineo());
        }
    }

    @Test
    @DisplayName("novo exige hospital e capacidade positiva")
    void fabricaValida() {
        assertThrows(IllegalArgumentException.class, () -> Estoque.novo(null, 10));
        assertThrows(IllegalArgumentException.class, () -> Estoque.novo(1L, 0));
        assertEquals(1000, Estoque.novo(1L, 1000).getCapacidadeMaxima());
    }

    @Test
    @DisplayName("getBolsas é somente leitura")
    void bolsasSomenteLeitura() {
        Estoque estoque = Estoque.dasBolsas(List.of(bolsa(1, A_POS, 3)));
        assertThrows(UnsupportedOperationException.class, () -> estoque.getBolsas().clear());
    }
}
