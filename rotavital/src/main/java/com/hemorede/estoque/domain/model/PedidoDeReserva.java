package com.hemorede.estoque.domain.model;

import com.hemorede.domain.enums.HemoComponente;
import com.hemorede.domain.enums.TipoSanguineo;

import java.util.Objects;

/** O que a Requisição pede ao Estoque: componente, tipo do receptor e quantidade. */
public record PedidoDeReserva(HemoComponente componente, TipoSanguineo tipoDoReceptor, Quantidade quantidade) {

    public PedidoDeReserva {
        Objects.requireNonNull(componente, "o componente é obrigatório");
        Objects.requireNonNull(tipoDoReceptor, "o tipo do receptor é obrigatório");
        Objects.requireNonNull(quantidade, "a quantidade é obrigatória");
    }
}
