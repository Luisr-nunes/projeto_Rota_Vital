package com.hemorede.estoque.negocio.dominio;

import com.hemorede.compartilhado.dominio.HemoComponente;
import com.hemorede.compartilhado.dominio.TipoSanguineo;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("Bolsa - transições de status e objetos de valor")
class BolsaTest {

    private static final LocalDate HOJE = LocalDate.of(2026, 11, 27);

    private static Bolsa.Builder base() {
        return Bolsa.builder().id(1L).tipoSanguineo(TipoSanguineo.A_POS).hemoComponente(HemoComponente.HEMACIAS)
                .dataColeta(HOJE.minusDays(3)).dataValidade(HOJE.plusDays(10));
    }

    @Test
    void nasceDisponivelPorPadrao() {
        assertTrue(base().build().estaDisponivel());
    }

    @Test
    void reservarSoQuandoDisponivel() {
        Bolsa b = base().build();
        b.reservar();
        assertEquals(StatusBolsa.RESERVADA, b.getStatus());
        assertThrows(IllegalStateException.class, b::reservar);
    }

    @Test
    void descartarSoQuandoDisponivel() {
        Bolsa b = base().status(StatusBolsa.UTILIZADA).build();
        assertThrows(IllegalStateException.class, b::descartar);
    }

    @Test
    void corrigirTipoExigeDisponivelETipo() {
        Bolsa b = base().build();
        assertThrows(IllegalArgumentException.class, () -> b.corrigirTipo(null));
        b.corrigirTipo(TipoSanguineo.B_NEG);
        assertEquals(TipoSanguineo.B_NEG, b.getTipoSanguineo());

        Bolsa emTransito = base().status(StatusBolsa.EM_TRANSITO).build();
        assertThrows(IllegalStateException.class, () -> emTransito.corrigirTipo(TipoSanguineo.A_NEG));
    }

    @Test
    void semValidadeContaComoVencida() {
        assertTrue(base().validade(null).build().vencidaEm(HOJE));
    }

    @Test
    void validadeNoDiaAindaNaoVenceu() {
        assertFalse(base().dataValidade(HOJE).build().vencidaEm(HOJE));
        assertTrue(base().dataValidade(HOJE.minusDays(1)).build().vencidaEm(HOJE));
    }

    @Test
    void quantidadeDevePositiva() {
        assertThrows(IllegalArgumentException.class, () -> new Quantidade(0));
        assertEquals(2, new Quantidade(2).valor());
    }

    @Test
    void pedidoDeReservaValidaCampos() {
        assertThrows(IllegalArgumentException.class,
                () -> PedidoDeReserva.de(null, TipoSanguineo.A_POS, 1));
        assertThrows(IllegalArgumentException.class,
                () -> PedidoDeReserva.de(HemoComponente.HEMACIAS, TipoSanguineo.A_POS, 0));
        assertEquals(3, PedidoDeReserva.de(HemoComponente.HEMACIAS, TipoSanguineo.A_POS, 3).quantidade().valor());
    }
}
