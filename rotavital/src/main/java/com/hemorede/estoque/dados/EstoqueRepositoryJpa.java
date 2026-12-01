package com.hemorede.estoque.dados;

import com.hemorede.requisicao.negocio.dominio.Hospital;
import com.hemorede.estoque.negocio.dominio.Estoque;
import com.hemorede.estoque.negocio.dominio.EstoqueRepository;
import jakarta.persistence.EntityManager;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * Implementa o {@link EstoqueRepository} do domínio. Os estoques voltam sem as bolsas (carga parcial
 * deliberada); as bolsas são carregadas por {@link BolsaRepositoryJpa}.
 */
@Repository
public class EstoqueRepositoryJpa implements EstoqueRepository {

    private final EstoqueJpaRepository jpa;
    private final EntityManager em;

    public EstoqueRepositoryJpa(EstoqueJpaRepository jpa, EntityManager em) {
        this.jpa = jpa;
        this.em = em;
    }

    @Override
    public Estoque save(Estoque estoque) {
        EstoqueJpaEntity entidade = estoque.getId() == null
                ? new EstoqueJpaEntity()
                : jpa.findById(estoque.getId()).orElseGet(EstoqueJpaEntity::new);
        entidade.setHospital(em.getReference(Hospital.class, estoque.getHospitalId()));
        entidade.setCapacidadeMaxima(estoque.getCapacidadeMaxima());
        return paraDominio(jpa.save(entidade));
    }

    @Override
    public Optional<Estoque> findById(Long id) {
        return jpa.findById(id).map(EstoqueRepositoryJpa::paraDominio);
    }

    @Override
    public List<Estoque> findAll() {
        return jpa.findAll().stream().map(EstoqueRepositoryJpa::paraDominio).toList();
    }

    @Override
    public List<Estoque> findByHospitalId(Long hospitalId) {
        return jpa.findByHospitalId(hospitalId).stream().map(EstoqueRepositoryJpa::paraDominio).toList();
    }

    private static Estoque paraDominio(EstoqueJpaEntity e) {
        return Estoque.reconstituir(e.getId(),
                e.getHospital() == null ? null : e.getHospital().getId(),
                e.getCapacidadeMaxima(),
                List.of());
    }
}
