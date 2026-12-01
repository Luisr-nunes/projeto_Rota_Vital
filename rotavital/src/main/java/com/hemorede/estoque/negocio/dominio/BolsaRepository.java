package com.hemorede.estoque.negocio.dominio;

import com.hemorede.compartilhado.dominio.HemoComponente;
import com.hemorede.compartilhado.dominio.TipoSanguineo;

import java.time.LocalDate;
import java.util.Collection;
import java.util.List;
import java.util.Optional;

/**
 * Porta de saída do domínio para guardar e buscar bolsas. Quem implementa é a camada de dados
 * ({@code estoque.dados.BolsaRepositoryJpa}); o domínio e a aplicação só conhecem esta interface.
 */
public interface BolsaRepository {

    Bolsa save(Bolsa bolsa);

    List<Bolsa> saveAll(Iterable<Bolsa> bolsas);

    Optional<Bolsa> findById(Long id);

    /** Bolsas com os ids informados, na mesma ordem; ids inexistentes são ignorados. */
    List<Bolsa> findAllById(Collection<Long> ids);

    List<Bolsa> findAll();

    long count();

    /** Usado pelos testes de integração e pela carga sintética para partir de um estoque vazio. */
    void deleteAll();

    List<Bolsa> findByStatus(StatusBolsa status);

    // Ordena por validade crescente (FEFO).
    List<Bolsa> findByHemoComponenteAndTipoSanguineoAndStatusOrderByDataValidadeAsc(
            HemoComponente hemoComponente, TipoSanguineo tipoSanguineo, StatusBolsa status);

    List<Bolsa> findByStatusAndDataValidadeBefore(StatusBolsa status, LocalDate data);

    long countByEstoqueIdAndTipoSanguineoAndHemoComponenteAndStatus(
            Long estoqueId, TipoSanguineo tipoSanguineo, HemoComponente hemoComponente, StatusBolsa status);

    // Base do índice de estoque em memória por hemocomponente.
    List<Bolsa> findByHemoComponenteAndStatus(HemoComponente hemoComponente, StatusBolsa status);

    // Mesma ideia, restrita a um estoque específico.
    List<Bolsa> findByEstoqueIdAndHemoComponenteAndStatus(
            Long estoqueId, HemoComponente hemoComponente, StatusBolsa status);

    // RN-04: frequência anual de doações do doador.
    long countByDoadorIdAndDataColetaAfter(Long doadorId, LocalDate data);

    // Perfil DOADOR: histórico das próprias doações.
    List<Bolsa> findByDoadorIdOrderByDataColetaDesc(Long doadorId);
}
