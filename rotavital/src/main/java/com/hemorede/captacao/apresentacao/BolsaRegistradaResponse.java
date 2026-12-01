package com.hemorede.captacao.apresentacao;

import com.hemorede.compartilhado.dominio.HemoComponente;
import com.hemorede.compartilhado.dominio.TipoSanguineo;
import com.hemorede.estoque.negocio.aplicacao.BolsaResumo;

import java.time.LocalDate;

/**
 * Resposta de {@code POST /api/doacoes}: a bolsa que entrou no estoque. O doador aparece só como
 * {@code {"id": ...}} (antes saía o cadastro inteiro, com CPF).
 */
public record BolsaRegistradaResponse(
        Long id,
        HemoComponente hemoComponente,
        TipoSanguineo tipoSanguineo,
        LocalDate dataColeta,
        LocalDate dataValidade,
        String status,
        DoadorRef doador) {

    public record DoadorRef(Long id) {
    }

    public static BolsaRegistradaResponse de(BolsaResumo bolsa) {
        return new BolsaRegistradaResponse(
                bolsa.id(),
                bolsa.hemoComponente(),
                bolsa.tipoSanguineo(),
                bolsa.dataColeta(),
                bolsa.dataValidade(),
                bolsa.status(),
                bolsa.doadorId() == null ? null : new DoadorRef(bolsa.doadorId()));
    }
}
