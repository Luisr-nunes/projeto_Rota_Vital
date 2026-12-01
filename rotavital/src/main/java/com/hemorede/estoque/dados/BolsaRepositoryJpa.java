package com.hemorede.estoque.dados;

import com.hemorede.compartilhado.dominio.HemoComponente;
import com.hemorede.compartilhado.dominio.TipoSanguineo;
import com.hemorede.estoque.negocio.dominio.Bolsa;
import com.hemorede.estoque.negocio.dominio.BolsaRepository;
import com.hemorede.estoque.negocio.dominio.StatusBolsa;
import jakarta.persistence.EntityManager;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.stream.StreamSupport;

/** Implementa o {@link BolsaRepository} do domínio com Spring Data JPA, convertendo pelo {@link BolsaMapper}. */
@Repository
public class BolsaRepositoryJpa implements BolsaRepository {

    private final BolsaJpaRepository jpa;
    private final EntityManager em;

    public BolsaRepositoryJpa(BolsaJpaRepository jpa, EntityManager em) {
        this.jpa = jpa;
        this.em = em;
    }

    @Override
    public Bolsa save(Bolsa bolsa) {
        BolsaJpaEntity entidade = bolsa.getId() == null
                ? new BolsaJpaEntity()
                : jpa.findById(bolsa.getId()).orElseGet(BolsaJpaEntity::new);
        copiar(bolsa, entidade);
        return BolsaMapper.paraDominio(jpa.save(entidade));
    }

    @Override
    public List<Bolsa> saveAll(Iterable<Bolsa> bolsas) {
        List<Bolsa> lista = StreamSupport.stream(bolsas.spliterator(), false).toList();
        List<Long> ids = lista.stream().map(Bolsa::getId).filter(id -> id != null).toList();
        Map<Long, BolsaJpaEntity> existentes = new HashMap<>();
        if (!ids.isEmpty()) {
            jpa.findAllById(ids).forEach(e -> existentes.put(e.getId(), e));
        }
        List<BolsaJpaEntity> entidades = new ArrayList<>();
        for (Bolsa bolsa : lista) {
            BolsaJpaEntity entidade = bolsa.getId() == null
                    ? new BolsaJpaEntity()
                    : existentes.getOrDefault(bolsa.getId(), new BolsaJpaEntity());
            copiar(bolsa, entidade);
            entidades.add(entidade);
        }
        return jpa.saveAll(entidades).stream().map(BolsaMapper::paraDominio).toList();
    }

    @Override
    public Optional<Bolsa> findById(Long id) {
        return jpa.findById(id).map(BolsaMapper::paraDominio);
    }

    @Override
    public List<Bolsa> findAllById(Collection<Long> ids) {
        if (ids == null || ids.isEmpty()) {
            return List.of();
        }
        Map<Long, BolsaJpaEntity> porId = new HashMap<>();
        jpa.findAllById(ids).forEach(e -> porId.put(e.getId(), e));
        return ids.stream().map(porId::get).filter(Objects::nonNull).map(BolsaMapper::paraDominio).toList();
    }

    @Override
    public List<Bolsa> findAll() {
        return paraDominio(jpa.findAll());
    }

    @Override
    public long count() {
        return jpa.count();
    }

    @Override
    public void deleteAll() {
        jpa.deleteAll();
    }

    @Override
    public List<Bolsa> findByStatus(StatusBolsa status) {
        return paraDominio(jpa.findByStatus(status));
    }

    @Override
    public List<Bolsa> findByHemoComponenteAndTipoSanguineoAndStatusOrderByDataValidadeAsc(
            HemoComponente hemoComponente, TipoSanguineo tipoSanguineo, StatusBolsa status) {
        return paraDominio(jpa.findByHemoComponenteAndTipoSanguineoAndStatusOrderByDataValidadeAsc(
                hemoComponente, tipoSanguineo, status));
    }

    @Override
    public List<Bolsa> findByStatusAndDataValidadeBefore(StatusBolsa status, LocalDate data) {
        return paraDominio(jpa.findByStatusAndDataValidadeBefore(status, data));
    }

    @Override
    public long countByEstoqueIdAndTipoSanguineoAndHemoComponenteAndStatus(
            Long estoqueId, TipoSanguineo tipoSanguineo, HemoComponente hemoComponente, StatusBolsa status) {
        return jpa.countByEstoqueIdAndTipoSanguineoAndHemoComponenteAndStatus(
                estoqueId, tipoSanguineo, hemoComponente, status);
    }

    @Override
    public List<Bolsa> findByHemoComponenteAndStatus(HemoComponente hemoComponente, StatusBolsa status) {
        return paraDominio(jpa.findByHemoComponenteAndStatus(hemoComponente, status));
    }

    @Override
    public List<Bolsa> findByEstoqueIdAndHemoComponenteAndStatus(
            Long estoqueId, HemoComponente hemoComponente, StatusBolsa status) {
        return paraDominio(jpa.findByEstoqueIdAndHemoComponenteAndStatus(estoqueId, hemoComponente, status));
    }

    @Override
    public long countByDoadorIdAndDataColetaAfter(Long doadorId, LocalDate data) {
        return jpa.countByDoadorIdAndDataColetaAfter(doadorId, data);
    }

    @Override
    public List<Bolsa> findByDoadorIdOrderByDataColetaDesc(Long doadorId) {
        return paraDominio(jpa.findByDoadorIdOrderByDataColetaDesc(doadorId));
    }

    private void copiar(Bolsa bolsa, BolsaJpaEntity entidade) {
        BolsaMapper.copiarParaEntidade(bolsa, entidade,
                estoqueId -> em.getReference(EstoqueJpaEntity.class, estoqueId));
    }

    private static List<Bolsa> paraDominio(List<BolsaJpaEntity> entidades) {
        return entidades.stream().map(BolsaMapper::paraDominio).toList();
    }
}
