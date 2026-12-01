package com.hemorede.estoque.negocio.aplicacao;

import com.hemorede.compartilhado.dominio.HemoComponente;
import com.hemorede.compartilhado.dominio.TipoSanguineo;
import com.hemorede.estoque.negocio.dominio.Bolsa;

import java.time.LocalDate;

/**
 * O que os outros contextos enxergam de uma bolsa do Estoque (linguagem publicada). Captação,
 * Requisição e Expedição guardam só o {@code id}; nunca recebem a entidade JPA nem o objeto de
 * domínio {@link Bolsa}. O status vai como texto (DISPONIVEL, RESERVADA...) para que ninguém fora
 * do Estoque dependa do enum interno. Os nomes dos campos são os que a API já devolvia.
 */
public record BolsaResumo(Long id, HemoComponente hemoComponente, TipoSanguineo tipoSanguineo,
                          LocalDate dataColeta, LocalDate dataValidade, String status, Long doadorId) {

    static BolsaResumo de(Bolsa bolsa) {
        return new BolsaResumo(bolsa.getId(), bolsa.getHemoComponente(), bolsa.getTipoSanguineo(),
                bolsa.getDataColeta(), bolsa.getDataValidade(),
                bolsa.getStatus() == null ? null : bolsa.getStatus().name(), bolsa.getDoadorId());
    }
}
