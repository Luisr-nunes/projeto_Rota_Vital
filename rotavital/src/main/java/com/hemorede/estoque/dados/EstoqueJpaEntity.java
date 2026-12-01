package com.hemorede.estoque.dados;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;

import java.util.ArrayList;
import java.util.List;

/** Forma de gravar o {@code Estoque} no banco (ADR 0004); o comportamento fica em {@code estoque.negocio.dominio.Estoque}. */
// proxies lazy do Hibernate serializados em JSON sem os campos internos
@JsonIgnoreProperties({"hibernateLazyInitializer", "handler"})
@Entity
@Table(name = "estoque")
public class EstoqueJpaEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /** Hospital (contexto Requisição) guardado só pelo id: o Estoque não depende da entidade de outro contexto. */
    @Column(name = "hospital_id", nullable = false)
    private Long hospitalId;

    @Column(nullable = false)
    private Integer capacidadeMaxima;

    @JsonIgnore
    @OneToMany(mappedBy = "estoque", cascade = CascadeType.ALL)
    private List<BolsaJpaEntity> bolsas = new ArrayList<>();

    public EstoqueJpaEntity() {
    }

    public EstoqueJpaEntity(Long id, Long hospitalId, Integer capacidadeMaxima, List<BolsaJpaEntity> bolsas) {
        this.id = id;
        this.hospitalId = hospitalId;
        this.capacidadeMaxima = capacidadeMaxima;
        this.bolsas = bolsas != null ? bolsas : new ArrayList<>();
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Long getHospitalId() {
        return hospitalId;
    }

    public void setHospitalId(Long hospitalId) {
        this.hospitalId = hospitalId;
    }

    public Integer getCapacidadeMaxima() {
        return capacidadeMaxima;
    }

    public void setCapacidadeMaxima(Integer capacidadeMaxima) {
        this.capacidadeMaxima = capacidadeMaxima;
    }

    public List<BolsaJpaEntity> getBolsas() {
        return bolsas;
    }

    public void setBolsas(List<BolsaJpaEntity> bolsas) {
        this.bolsas = bolsas;
    }
}
