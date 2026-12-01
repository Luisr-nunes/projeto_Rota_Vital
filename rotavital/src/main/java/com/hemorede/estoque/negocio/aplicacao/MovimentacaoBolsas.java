package com.hemorede.estoque.negocio.aplicacao;

import java.util.Collection;
import java.util.List;

/**
 * Caso de uso público do Estoque para as bolsas já reservadas. Requisição e Expedição pedem a
 * mudança pelo id; quem decide se a transição é válida é a {@code Bolsa} do domínio do Estoque.
 */
public interface MovimentacaoBolsas {

    /** Dados das bolsas, na ordem dos ids informados. */
    List<BolsaResumo> consultar(Collection<Long> ids);

    /** Saída da rota: as bolsas RESERVADA passam a EM_TRANSITO; as demais ficam como estão. */
    void despachar(Collection<Long> ids);

    /**
     * Entrega confirmada: todas as bolsas passam a UTILIZADA. Se alguma não puder ser entregue,
     * nenhuma muda e é lançada {@code TransicaoStatusInvalidaException}.
     */
    void confirmarUso(Collection<Long> ids);
}
