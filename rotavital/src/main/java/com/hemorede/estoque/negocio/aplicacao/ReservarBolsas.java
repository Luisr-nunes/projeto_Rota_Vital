package com.hemorede.estoque.negocio.aplicacao;

import com.hemorede.compartilhado.dominio.HemoComponente;
import com.hemorede.compartilhado.dominio.TipoSanguineo;
import com.hemorede.estoque.negocio.dominio.Bolsa;
import com.hemorede.estoque.negocio.dominio.BolsaRepository;
import com.hemorede.estoque.negocio.dominio.Estoque;
import com.hemorede.estoque.negocio.dominio.PedidoDeReserva;
import com.hemorede.estoque.negocio.dominio.StatusBolsa;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;

/**
 * Caso de uso: reservar bolsas compatíveis, não vencidas e na ordem FEFO. Só orquestra: carrega as
 * bolsas disponíveis do hemocomponente, pede a reserva ao {@link Estoque} (onde moram as regras) e
 * grava o resultado na mesma transação.
 */
@Service
public class ReservarBolsas implements ReservaEstoque {

    private final BolsaRepository bolsaRepository;

    public ReservarBolsas(BolsaRepository bolsaRepository) {
        this.bolsaRepository = bolsaRepository;
    }

    @Override
    @Transactional
    public List<BolsaResumo> reservar(HemoComponente componente, TipoSanguineo tipoSolicitado, int quantidade) {
        PedidoDeReserva pedido = PedidoDeReserva.de(componente, tipoSolicitado, quantidade);

        Estoque estoque = Estoque.dasBolsas(
                bolsaRepository.findByHemoComponenteAndStatus(componente, StatusBolsa.DISPONIVEL));

        List<Bolsa> reservadas = estoque.reservar(pedido, LocalDate.now());

        bolsaRepository.saveAll(reservadas);
        return reservadas.stream().map(BolsaResumo::de).toList();
    }
}
