package com.hemorede.requisicao.negocio.dominio;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.hemorede.compartilhado.dominio.HemoComponente;
import com.hemorede.estoque.negocio.aplicacao.BolsaResumo;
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

    /**
     * Só os ids das bolsas reservadas: a Requisição não guarda referência à entidade do Estoque.
     * Mesma tabela de ligação de antes ({@code item_requisicao_bolsa}), então o banco não muda.
     */
    @JsonIgnore
    @ElementCollection
    @CollectionTable(name = "item_requisicao_bolsa", joinColumns = @JoinColumn(name = "item_requisicao_id"))
    @Column(name = "bolsa_id")
    private List<Long> idsBolsasAlocadas = new ArrayList<>();

    /**
     * Projeção para a resposta da API, preenchida pela aplicação a partir do caso de uso público do
     * Estoque ({@code MovimentacaoBolsas.consultar}). Não é gravada no banco.
     */
    @Transient
    private List<BolsaResumo> bolsasAlocadas;

    public ItemRequisicao() {
    }

    public ItemRequisicao(Long id, Requisicao requisicao, HemoComponente hemoComponente,
                           TipoSanguineo tipoSanguineo, Integer quantidade, List<Long> idsBolsasAlocadas) {
        this.id = id;
        this.requisicao = requisicao;
        this.hemoComponente = hemoComponente;
        this.tipoSanguineo = tipoSanguineo;
        this.quantidade = quantidade;
        this.idsBolsasAlocadas = idsBolsasAlocadas != null ? idsBolsasAlocadas : new ArrayList<>();
    }

    public boolean isTotalmenteAlocado() {
        return idsBolsasAlocadas.size() >= quantidade;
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

    public List<Long> getIdsBolsasAlocadas() {
        return idsBolsasAlocadas;
    }

    public void setIdsBolsasAlocadas(List<Long> idsBolsasAlocadas) {
        this.idsBolsasAlocadas = idsBolsasAlocadas;
    }

    public List<BolsaResumo> getBolsasAlocadas() {
        return bolsasAlocadas;
    }

    public void setBolsasAlocadas(List<BolsaResumo> bolsasAlocadas) {
        this.bolsasAlocadas = bolsasAlocadas;
    }
}
