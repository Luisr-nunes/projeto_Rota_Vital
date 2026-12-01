package com.hemorede.estoque.dados;

import com.hemorede.compartilhado.dominio.HemoComponente;
import com.hemorede.compartilhado.dominio.TipoSanguineo;
import com.hemorede.estoque.negocio.dominio.StatusBolsa;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDate;
import java.util.List;

/**
 * Spring Data da tabela {@code bolsa}. Detalhe de dados: o resto do sistema usa a interface
 * {@code BolsaRepository} do domínio, implementada por {@link BolsaRepositoryJpa}.
 */
public interface BolsaJpaRepository extends JpaRepository<BolsaJpaEntity, Long> {

    List<BolsaJpaEntity> findByStatus(StatusBolsa status);

    List<BolsaJpaEntity> findByHemoComponenteAndTipoSanguineoAndStatusOrderByDataValidadeAsc(
            HemoComponente hemoComponente, TipoSanguineo tipoSanguineo, StatusBolsa status);

    List<BolsaJpaEntity> findByStatusAndDataValidadeBefore(StatusBolsa status, LocalDate data);

    long countByEstoqueIdAndTipoSanguineoAndHemoComponenteAndStatus(
            Long estoqueId, TipoSanguineo tipoSanguineo, HemoComponente hemoComponente, StatusBolsa status);

    List<BolsaJpaEntity> findByHemoComponenteAndStatus(HemoComponente hemoComponente, StatusBolsa status);

    List<BolsaJpaEntity> findByEstoqueIdAndHemoComponenteAndStatus(
            Long estoqueId, HemoComponente hemoComponente, StatusBolsa status);

    long countByDoadorIdAndDataColetaAfter(Long doadorId, LocalDate data);

    List<BolsaJpaEntity> findByDoadorIdOrderByDataColetaDesc(Long doadorId);
}
