package com.hemorede.estoque.dados;

import com.hemorede.estoque.negocio.dominio.Bolsa;

import java.util.function.Function;

/**
 * Converte {@link Bolsa} (domínio) e {@link BolsaJpaEntity} (banco) nos dois sentidos (ADR 0004).
 * Um campo novo na bolsa precisa ser lembrado aqui; o {@code BolsaMapperTest} cobre a ida e volta.
 */
final class BolsaMapper {

    private BolsaMapper() {
    }

    static Bolsa paraDominio(BolsaJpaEntity e) {
        return Bolsa.builder()
                .id(e.getId())
                .hemoComponente(e.getHemoComponente())
                .tipoSanguineo(e.getTipoSanguineo())
                .dataColeta(e.getDataColeta())
                .dataValidade(e.getDataValidade())
                .status(e.getStatus())
                .doadorId(e.getDoadorId())
                .estoqueId(e.getEstoque() == null ? null : e.getEstoque().getId())
                .build();
    }

    /**
     * Copia o estado do domínio para a entidade (nova ou já carregada pelo banco). O id não é
     * copiado: quem decide a identidade é o banco. O doador entra só pelo id; o estoque entra como
     * referência, sem carregar a linha.
     */
    static void copiarParaEntidade(Bolsa b, BolsaJpaEntity e,
                                   Function<Long, EstoqueJpaEntity> estoquePorId) {
        e.setHemoComponente(b.getHemoComponente());
        e.setTipoSanguineo(b.getTipoSanguineo());
        e.setDataColeta(b.getDataColeta());
        e.setDataValidade(b.getDataValidade());
        e.setStatus(b.getStatus());
        e.setDoadorId(b.getDoadorId());
        e.setEstoque(b.getEstoqueId() == null ? null : estoquePorId.apply(b.getEstoqueId()));
    }
}
