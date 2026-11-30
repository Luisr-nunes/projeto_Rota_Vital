package com.hemorede.estoque.domain.model;

import com.hemorede.domain.enums.TipoSanguineo;
import com.hemorede.domain.regras.RegraFEFO;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/**
 * Raiz do agregado Estoque (Seção B), em Java puro, sem Spring nem JPA.
 * Protege as invariantes I1 a I5 sobre o conjunto de bolsas numa única operação.
 */
public class Estoque {

    private final List<Bolsa> bolsas;

    public Estoque(List<Bolsa> bolsas) {
        this.bolsas = new ArrayList<>(bolsas);
    }

    public List<Bolsa> reservar(PedidoDeReserva pedido, LocalDate hoje) {
        TipoSanguineo receptor = pedido.tipoDoReceptor();
        int quantidade = pedido.quantidade().valor();
        List<Bolsa> candidatas = bolsas.stream()
                .filter(Bolsa::estaDisponivel)                                      // I5
                .filter(b -> b.componente() == pedido.componente())
                .filter(b -> !b.validade().vencidaEm(hoje))                         // I1
                .filter(b -> TipoSanguineo.compativel(b.tipo(), receptor))          // I2
                .sorted((a, b) -> RegraFEFO.comparar(                               // I3
                        a.validade().data(), a.tipo(), null,
                        b.validade().data(), b.tipo(), null, receptor))
                .limit(quantidade)
                .toList();
        if (candidatas.size() < quantidade) {                                       // I4: verifica antes de mudar
            throw new EstoqueInsuficiente(quantidade, candidatas.size());
        }
        candidatas.forEach(Bolsa::reservar);
        return candidatas;
    }

    public List<Bolsa> bolsas() {
        return List.copyOf(bolsas);
    }
}
