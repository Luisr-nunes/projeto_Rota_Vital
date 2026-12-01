package com.hemorede.estoque.dados;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonIgnore;
import com.hemorede.requisicao.negocio.dominio.Hospital;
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

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "hospital_id", nullable = false)
    private Hospital hospital;

    @Column(nullable = false)
    private Integer capacidadeMaxima;

    @JsonIgnore
    @OneToMany(mappedBy = "estoque", cascade = CascadeType.ALL)
    private List<BolsaJpaEntity> bolsas = new ArrayList<>();

    public EstoqueJpaEntity() {
    }

    public EstoqueJpaEntity(Long id, Hospital hospital, Integer capacidadeMaxima, List<BolsaJpaEntity> bolsas) {
        this.id = id;
        this.hospital = hospital;
        this.capacidadeMaxima = capacidadeMaxima;
        this.bolsas = bolsas != null ? bolsas : new ArrayList<>();
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Hospital getHospital() {
        return hospital;
    }

    public void setHospital(Hospital hospital) {
        this.hospital = hospital;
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
