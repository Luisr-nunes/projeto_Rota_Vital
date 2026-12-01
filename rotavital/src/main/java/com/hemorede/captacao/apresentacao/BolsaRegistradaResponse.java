package com.hemorede.captacao.apresentacao;

import com.hemorede.compartilhado.dominio.HemoComponente;
import com.hemorede.compartilhado.dominio.TipoSanguineo;
import com.hemorede.estoque.negocio.dominio.Bolsa;
import com.hemorede.estoque.negocio.dominio.StatusBolsa;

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
        StatusBolsa status,
        DoadorRef doador) {

    public record DoadorRef(Long id) {
    }

    public static BolsaRegistradaResponse de(Bolsa bolsa) {
        return new BolsaRegistradaResponse(
                bolsa.getId(),
                bolsa.getHemoComponente(),
                bolsa.getTipoSanguineo(),
                bolsa.getDataColeta(),
                bolsa.getDataValidade(),
                bolsa.getStatus(),
                bolsa.getDoadorId() == null ? null : new DoadorRef(bolsa.getDoadorId()));
    }
}
