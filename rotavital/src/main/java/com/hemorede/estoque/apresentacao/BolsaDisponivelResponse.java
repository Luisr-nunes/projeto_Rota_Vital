package com.hemorede.estoque.apresentacao;

import java.time.LocalDate;

import com.hemorede.compartilhado.dominio.HemoComponente;
import com.hemorede.compartilhado.dominio.TipoSanguineo;
import com.hemorede.estoque.negocio.dominio.Bolsa;

/**
 * Representação enxuta de uma bolsa disponível, usada na resposta de
 * {@code GET /api/v1/estoques/bolsas} (HU02). Expõe só os campos que interessam a esta
 * consulta, sem doador nem estoque da {@link Bolsa}.
 *
 * @param id             Identificador da bolsa.
 * @param tipoSanguineo  Tipo sanguíneo da bolsa.
 * @param hemoComponente Hemocomponente da bolsa.
 * @param dataColeta     Data em que a bolsa foi coletada.
 * @param dataValidade   Data de validade da bolsa (critério de ordenação FEFO).
 */
public record BolsaDisponivelResponse(
        Long id,
        TipoSanguineo tipoSanguineo,
        HemoComponente hemoComponente,
        LocalDate dataColeta,
        LocalDate dataValidade) {

    public static BolsaDisponivelResponse fromEntidade(Bolsa bolsa) {
        return new BolsaDisponivelResponse(
                bolsa.getId(),
                bolsa.getTipoSanguineo(),
                bolsa.getHemoComponente(),
                bolsa.getDataColeta(),
                bolsa.getDataValidade());
    }
}
