package com.hemorede.requisicao.negocio.dominio;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.hemorede.compartilhado.dominio.HemoComponente;
import com.hemorede.estoque.dados.BolsaJpaEntity;
import com.hemorede.compartilhado.dominio.TipoSanguineo;
import jakarta.persistence.*;

import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "item_requisicao")
public class ItemRequisicao {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @JsonIgnore
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "requisicao_id", nullable = false)
    private Requisicao requisicao;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private HemoComponente hemoComponente;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private TipoSanguineo tipoSanguineo;

    @Column(nullable = false)
    private Integer quantidade;

    // Transitório: a requisição ainda aponta direto para a entidade JPA da bolsa; a migração do contexto
    // Requisição troca isto por uma lista de ids (ver ReferenciasDeBolsa).
    @ManyToMany
    @JoinTable(
            name = "item_requisicao_bolsa",
            joinColumns = @JoinColumn(name = "item_requisicao_id"),
            inverseJoinColumns = @JoinColumn(name = "bolsa_id")
    )
    private List<BolsaJpaEntity> bolsasAlocadas = new ArrayList<>();

    public ItemRequisicao() {
    }

    public ItemRequisicao(Long id, Requisicao requisicao, HemoComponente hemoComponente,
                           TipoSanguineo tipoSanguineo, Integer quantidade, List<BolsaJpaEntity> bolsasAlocadas) {
        this.id = id;
        this.requisicao = requisicao;
        this.hemoComponente = hemoComponente;
        this.tipoSanguineo = tipoSanguineo;
        this.quantidade = quantidade;
        this.bolsasAlocadas = bolsasAlocadas != null ? bolsasAlocadas : new ArrayList<>();
    }

    public boolean isTotalmenteAlocado() {
        return bolsasAlocadas.size() >= quantidade;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Requisicao getRequisicao() {
        return requisicao;
    }

    public void setRequisicao(Requisicao requisicao) {
        this.requisicao = requisicao;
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

    public Integer getQuantidade() {
        return quantidade;
    }

    public void setQuantidade(Integer quantidade) {
        this.quantidade = quantidade;
    }

    public List<BolsaJpaEntity> getBolsasAlocadas() {
        return bolsasAlocadas;
    }

    public void setBolsasAlocadas(List<BolsaJpaEntity> bolsasAlocadas) {
        this.bolsasAlocadas = bolsasAlocadas;
    }
}
