package com.hemorede.estoque.dados;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.hemorede.compartilhado.dominio.HemoComponente;
import com.hemorede.compartilhado.dominio.TipoSanguineo;
import com.hemorede.estoque.negocio.dominio.StatusBolsa;
import jakarta.persistence.*;

import java.time.LocalDate;

/**
 * Forma de gravar a {@code Bolsa} no banco (ADR 0004). O comportamento fica em
 * {@code estoque.negocio.dominio.Bolsa}; esta classe só descreve a tabela e é convertida por {@link BolsaMapper}.
 * <p>Ainda é serializada em JSON pela requisição ({@code ItemRequisicao.bolsasAlocadas}), por isso mantém os
 * mesmos getters de antes.</p>
 */
// proxies lazy do Hibernate serializados em JSON sem os campos internos
@JsonIgnoreProperties({"hibernateLazyInitializer", "handler"})
@Entity
@Table(name = "bolsa")
public class BolsaJpaEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private HemoComponente hemoComponente;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private TipoSanguineo tipoSanguineo;

    @Column(nullable = false)
    private LocalDate dataColeta;

    @Column(nullable = false)
    private LocalDate dataValidade;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private StatusBolsa status = StatusBolsa.DISPONIVEL;

    /** Doador (contexto Captação) guardado só pelo id: o Estoque não depende da entidade de outro contexto. */
    @Column(name = "doador_id")
    private Long doadorId;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "estoque_id")
    private EstoqueJpaEntity estoque;

    public BolsaJpaEntity() {
    }

    public BolsaJpaEntity(Long id, HemoComponente hemoComponente, TipoSanguineo tipoSanguineo, LocalDate dataColeta,
                 LocalDate dataValidade, StatusBolsa status, Long doadorId, EstoqueJpaEntity estoque) {
        this.id = id;
        this.hemoComponente = hemoComponente;
        this.tipoSanguineo = tipoSanguineo;
        this.dataColeta = dataColeta;
        this.dataValidade = dataValidade;
        this.status = status != null ? status : StatusBolsa.DISPONIVEL;
        this.doadorId = doadorId;
        this.estoque = estoque;
    }

    public boolean isVencida() {
        return dataValidade.isBefore(LocalDate.now());
    }

    public boolean isDisponivelParaAlocacao() {
        return status == StatusBolsa.DISPONIVEL && !isVencida();
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public HemoComponente getHemoComponente() {
        return hemoComponente;
    }

    public void setHemoComponente(HemoComponente hemoComponente) {
        this.hemoComponente = hemoComponente;
    }

    public TipoSanguineo getTipoSanguineo() {
        return tipoSanguineo;
    }

    public void setTipoSanguineo(TipoSanguineo tipoSanguineo) {
        this.tipoSanguineo = tipoSanguineo;
    }

    public LocalDate getDataColeta() {
        return dataColeta;
    }

    public void setDataColeta(LocalDate dataColeta) {
        this.dataColeta = dataColeta;
    }

    public LocalDate getDataValidade() {
        return dataValidade;
    }

    public void setDataValidade(LocalDate dataValidade) {
        this.dataValidade = dataValidade;
    }

    public StatusBolsa getStatus() {
        return status;
    }

    public void setStatus(StatusBolsa status) {
        this.status = status;
    }

    public Long getDoadorId() {
        return doadorId;
    }

    public void setDoadorId(Long doadorId) {
        this.doadorId = doadorId;
    }

    public EstoqueJpaEntity getEstoque() {
        return estoque;
    }

    public void setEstoque(EstoqueJpaEntity estoque) {
        this.estoque = estoque;
    }
}
