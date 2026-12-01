package com.hemorede.estoque.dados;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

/** Spring Data da tabela {@code estoque}; o domínio usa {@code EstoqueRepository} ({@link EstoqueRepositoryJpa}). */
public interface EstoqueJpaRepository extends JpaRepository<EstoqueJpaEntity, Long> {

    List<EstoqueJpaEntity> findByHospitalId(Long hospitalId);
}
