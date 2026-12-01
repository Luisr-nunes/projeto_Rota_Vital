package com.hemorede.estoque.negocio.aplicacao;

import com.hemorede.compartilhado.dominio.HemoComponente;
import com.hemorede.estoque.negocio.dominio.StatusBolsa;
import com.hemorede.compartilhado.dominio.TipoSanguineo;
import com.hemorede.estoque.negocio.dominio.Bolsa;
import com.hemorede.exception.NenhumaBolsaCompativelException;
import com.hemorede.estoque.negocio.dominio.BolsaRepository;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class ReservarBolsasTest {

    private final BolsaRepository bolsaRepository = mock(BolsaRepository.class);
    private final ReservarBolsas service = new ReservarBolsas(bolsaRepository);

    @Test
    void reservaBolsasCompativeisPelaValidadeMaisProxima() {
        Bolsa venceDepois = bolsa(TipoSanguineo.A_POS, LocalDate.now().plusDays(8));
        Bolsa venceAntes = bolsa(TipoSanguineo.O_NEG, LocalDate.now().plusDays(3));
        Bolsa incompativel = bolsa(TipoSanguineo.B_POS, LocalDate.now().plusDays(1));
        when(bolsaRepository.findByHemoComponenteAndStatus(HemoComponente.HEMACIAS, StatusBolsa.DISPONIVEL))
                .thenReturn(List.of(venceDepois, incompativel, venceAntes));

        List<BolsaResumo> reservadas = service.reservar(HemoComponente.HEMACIAS, TipoSanguineo.A_POS, 2);

        assertEquals(List.of(venceAntes.getId(), venceDepois.getId()), reservadas.stream().map(BolsaResumo::id).toList());
        assertEquals(StatusBolsa.RESERVADA, venceAntes.getStatus());
        assertEquals(StatusBolsa.RESERVADA, venceDepois.getStatus());
        assertEquals(StatusBolsa.DISPONIVEL, incompativel.getStatus());
        verify(bolsaRepository).saveAll(List.of(venceAntes, venceDepois));
    }

    @Test
    void rejeitaReservaSemBolsaCompativel() {
        when(bolsaRepository.findByHemoComponenteAndStatus(HemoComponente.HEMACIAS, StatusBolsa.DISPONIVEL))
                .thenReturn(List.of(bolsa(TipoSanguineo.B_POS, LocalDate.now().plusDays(2))));

        assertThrows(NenhumaBolsaCompativelException.class,
                () -> service.reservar(HemoComponente.HEMACIAS, TipoSanguineo.A_POS, 1));
        verify(bolsaRepository, never()).saveAll(anyList());
    }

    private long proximoId;

    private Bolsa bolsa(TipoSanguineo tipo, LocalDate validade) {
        return Bolsa.builder()
                .id(++proximoId)
                .hemoComponente(HemoComponente.HEMACIAS)
                .tipoSanguineo(tipo)
                .dataColeta(LocalDate.now())
                .dataValidade(validade)
                .status(StatusBolsa.DISPONIVEL)
                .build();
    }
}
