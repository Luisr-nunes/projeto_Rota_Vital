package com.hemorede.estoque.negocio.dominio;

import com.hemorede.compartilhado.dominio.HemoComponente;
import com.hemorede.compartilhado.dominio.TipoSanguineo;

/**
 * Objeto de valor: o que o Estoque recebe quando alguém quer reservar bolsas. Não conhece a
 * Requisição de onde o pedido veio (o Estoque só vê componente, tipo do receptor e quantidade).
 */
public record PedidoDeReserva(HemoComponente componente, TipoSanguineo tipoDoReceptor, Quantidade quantidade) {

    private static final String MENSAGEM_INVALIDO = "Componente, tipo sanguíneo e quantidade válida são obrigatórios";

    public PedidoDeReserva {
        if (componente == null || tipoDoReceptor == null || quantidade == null) {
            throw new IllegalArgumentException(MENSAGEM_INVALIDO);
        }
    }

    /** Monta o pedido a partir de uma quantidade crua; quantidade menor ou igual a zero é inválida. */
    public static PedidoDeReserva de(HemoComponente componente, TipoSanguineo tipoDoReceptor, int quantidade) {
        if (quantidade <= 0) {
            throw new IllegalArgumentException(MENSAGEM_INVALIDO);
        }
        return new PedidoDeReserva(componente, tipoDoReceptor, new Quantidade(quantidade));
    }
}
