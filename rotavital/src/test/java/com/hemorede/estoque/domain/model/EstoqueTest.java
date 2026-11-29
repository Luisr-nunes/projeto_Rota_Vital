package com.hemorede.estoque.domain.model;

import com.hemorede.domain.enums.HemoComponente;
import com.hemorede.domain.enums.StatusBolsa;
import com.hemorede.domain.enums.TipoSanguineo;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.List;

import static com.hemorede.domain.enums.TipoSanguineo.*;
import static org.junit.jupiter.api.Assertions.*;

/** Invariantes I1 a I5 do agregado Estoque (Seção B.2), só JUnit, sem Spring. */
class EstoqueTest {

    private static final LocalDate HOJE = LocalDate.of(2026, 12, 1);
    private long ids;

    private Bolsa bolsa(TipoSanguineo tipo, int diasParaVencer) {
        return bolsa(tipo, diasParaVencer, HemoComponente.HEMACIAS, StatusBolsa.DISPONIVEL);
    }

    private Bolsa bolsa(TipoSanguineo tipo, int diasParaVencer, HemoComponente componente, StatusBolsa status) {
        return new Bolsa(++ids, tipo, componente, new Validade(HOJE.plusDays(diasParaVencer)), status);
    }

    private static PedidoDeReserva pedido(TipoSanguineo receptor, int quantidade) {
        return new PedidoDeReserva(HemoComponente.HEMACIAS, receptor, new Quantidade(quantidade));
    }

    @Test
    void i1_bolsaVencidaNuncaEReservada() {
        Bolsa vencida = bolsa(O_NEG, -1);
        Bolsa valida = bolsa(A_POS, 5);

        List<Bolsa> reservadas = new Estoque(List.of(vencida, valida)).reservar(pedido(A_POS, 1), HOJE);

        assertEquals(List.of(valida), reservadas);
        assertEquals(StatusBolsa.DISPONIVEL, vencida.status());
    }

    @Test
    void i1_bolsaQueVenceHojeAindaServe() {
        Bolsa venceHoje = bolsa(A_POS, 0);

        assertEquals(List.of(venceHoje), new Estoque(List.of(venceHoje)).reservar(pedido(A_POS, 1), HOJE));
    }

    @Test
    void i2_bolsaIncompativelNaoAtendeOReceptor() {
        Bolsa abPos = bolsa(AB_POS, 10);

        EstoqueInsuficiente e = assertThrows(EstoqueInsuficiente.class,
                () -> new Estoque(List.of(abPos)).reservar(pedido(O_NEG, 1), HOJE));

        assertEquals(0, e.disponiveis());
        assertEquals(StatusBolsa.DISPONIVEL, abPos.status());
    }

    @Test
    void i2_componenteDiferenteNaoAtendeOPedido() {
        Bolsa plasma = bolsa(A_POS, 10, HemoComponente.PLASMA, StatusBolsa.DISPONIVEL);

        assertThrows(EstoqueInsuficiente.class,
                () -> new Estoque(List.of(plasma)).reservar(pedido(A_POS, 1), HOJE));
    }

    @Test
    void i3_fefoReservaACompativelQueVencePrimeiro() {
        Bolsa maisNova = bolsa(A_POS, 10);
        Bolsa vencePrimeiro = bolsa(O_NEG, 2);

        List<Bolsa> reservadas = new Estoque(List.of(maisNova, vencePrimeiro)).reservar(pedido(A_POS, 1), HOJE);

        assertEquals(List.of(vencePrimeiro), reservadas);
        assertEquals(StatusBolsa.DISPONIVEL, maisNova.status());
    }

    @Test
    void i3_naMesmaValidadePreservaOTipoUniversal() {
        Bolsa oNeg = bolsa(O_NEG, 5);
        Bolsa aPos = bolsa(A_POS, 5);

        assertEquals(List.of(aPos), new Estoque(List.of(oNeg, aPos)).reservar(pedido(A_POS, 1), HOJE));
    }

    @Test
    void i4_semBolsasSuficientesNenhumaMudaDeStatus() {
        Bolsa unica = bolsa(O_NEG, 5);

        EstoqueInsuficiente e = assertThrows(EstoqueInsuficiente.class,
                () -> new Estoque(List.of(unica)).reservar(pedido(A_POS, 2), HOJE));

        assertEquals(2, e.necessarias());
        assertEquals(1, e.disponiveis());
        assertEquals(StatusBolsa.DISPONIVEL, unica.status());
    }

    @Test
    void i5_soBolsaDisponivelPodeSerReservada() {
        Bolsa jaReservada = bolsa(A_POS, 5, HemoComponente.HEMACIAS, StatusBolsa.RESERVADA);

        assertThrows(EstoqueInsuficiente.class,
                () -> new Estoque(List.of(jaReservada)).reservar(pedido(A_POS, 1), HOJE));
        assertThrows(IllegalStateException.class, jaReservada::reservar);
        assertEquals(StatusBolsa.RESERVADA, jaReservada.status());
    }

    @Test
    void quantidadePrecisaSerMaiorQueZero() {
        assertThrows(IllegalArgumentException.class, () -> new Quantidade(0));
    }
}
