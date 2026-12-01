package com.hemorede.requisicao.negocio.aplicacao;

import com.hemorede.compartilhado.dominio.HemoComponente;
import com.hemorede.requisicao.negocio.dominio.StatusRequisicao;
import com.hemorede.compartilhado.dominio.TipoSanguineo;

import java.time.LocalDate;
import java.util.List;

/** Resposta consolidada da alocacao: bolsas reservadas e menor rota calculada. */
public record AlocacaoResponse(
        Long requisicaoId,
        StatusRequisicao status,
        List<BolsaAlocada> bolsas,
        List<String> rota,
        double custoTotal
) {
    public record BolsaAlocada(
            Long id,
            TipoSanguineo tipoSanguineo,
            HemoComponente hemoComponente,
            LocalDate dataValidade
    ) {
    }
}
