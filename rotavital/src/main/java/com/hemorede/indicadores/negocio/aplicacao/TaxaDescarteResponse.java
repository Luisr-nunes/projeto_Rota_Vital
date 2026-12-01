package com.hemorede.indicadores.negocio.aplicacao;

import com.hemorede.compartilhado.dominio.HemoComponente;
import com.hemorede.compartilhado.dominio.TipoSanguineo;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

/** Resultado da taxa de descarte no período analisado. */
public record TaxaDescarteResponse(
        int diasAnalisados,
        LocalDate inicioPeriodo,
        LocalDate fimPeriodo,
        LocalDateTime calculadoEm,
        List<TaxaPorTipoEComponente> taxas) {

    /** A taxa só é emitida para grupos que tiveram bolsas com validade no período. */
    public record TaxaPorTipoEComponente(
            TipoSanguineo tipoSanguineo,
            HemoComponente hemoComponente,
            long bolsasVencidasNoPeriodo,
            long bolsasDescartadas,
            double taxaPercentual) {
    }
}
