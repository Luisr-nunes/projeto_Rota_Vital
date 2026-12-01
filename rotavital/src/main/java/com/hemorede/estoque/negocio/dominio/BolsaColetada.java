package com.hemorede.estoque.negocio.dominio;

import com.hemorede.compartilhado.dominio.HemoComponente;
import com.hemorede.compartilhado.dominio.TipoSanguineo;
import com.hemorede.exception.DadosBolsaInvalidosException;

import java.time.LocalDate;
import java.util.List;

/**
 * Objeto de valor: o que o Estoque recebe da captação quando uma doação gera uma bolsa. O Doador
 * fica fora do agregado, então só o identificador dele viaja junto.
 * <p>
 * As datas seguem a RN-03 ({@link RegraValidadeBolsa}). {@link #validarDatas} existe para a
 * captação poder falhar cedo, antes das regras de elegibilidade; o {@link Estoque#registrar}
 * confere de novo, porque a invariante é do agregado.
 * </p>
 */
public record BolsaColetada(Long doadorId,
                            TipoSanguineo tipoSanguineo,
                            HemoComponente hemoComponente,
                            LocalDate dataColeta,
                            LocalDate validade) {

    /** @throws DadosBolsaInvalidosException se coleta ou validade violam a RN-03 (HTTP 400). */
    public void validarDatas(LocalDate hoje) {
        List<String> problemas = RegraValidadeBolsa.validarDatas(hemoComponente, dataColeta, validade, hoje);
        if (!problemas.isEmpty()) {
            throw new DadosBolsaInvalidosException(String.join("; ", problemas));
        }
    }
}
