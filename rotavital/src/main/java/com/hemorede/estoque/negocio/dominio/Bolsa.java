package com.hemorede.estoque.negocio.dominio;

import com.hemorede.compartilhado.dominio.HemoComponente;
import com.hemorede.compartilhado.dominio.TipoSanguineo;

import java.time.LocalDate;

/**
 * Entidade interna do agregado {@link Estoque}: uma bolsa de hemocomponente, com identidade
 * própria. Quem quer reservar ou descartar pede ao {@link Estoque}; a bolsa só garante que a
 * própria transição de status é válida.
 * <p>
 * Java puro: sem Spring, sem JPA. A persistência fica em {@code estoque.dados.BolsaJpaEntity}.
 * O Doador e o Estoque aparecem só como identificador, porque ficam fora do agregado (Seção B).
 * </p>
 */
public final class Bolsa {

    // As mudanças de status e de tipo não são públicas: só a raiz Estoque (mesmo pacote) as chama.

    private final Long id;
    private final HemoComponente hemoComponente;
    private TipoSanguineo tipoSanguineo;
    private final LocalDate dataColeta;
    private final Validade validade;
    private StatusBolsa status;
    private final Long doadorId;
    private final Long estoqueId;

    private Bolsa(Builder b) {
        this.id = b.id;
        this.hemoComponente = b.hemoComponente;
        this.tipoSanguineo = b.tipoSanguineo;
        this.dataColeta = b.dataColeta;
        this.validade = b.validade;
        this.status = b.status != null ? b.status : StatusBolsa.DISPONIVEL;
        this.doadorId = b.doadorId;
        this.estoqueId = b.estoqueId;
    }

    // ---------------------------------------------------------------- comportamento

    public boolean estaDisponivel() {
        return status == StatusBolsa.DISPONIVEL;
    }

    /** Sem validade conhecida, a bolsa é tratada como vencida: nunca pode ser usada. */
    public boolean vencidaEm(LocalDate hoje) {
        return validade == null || validade.vencidaEm(hoje);
    }

    /** I5: só bolsa DISPONIVEL pode ser reservada. */
    void reservar() {
        exigirDisponivel("reservada");
        status = StatusBolsa.RESERVADA;
    }

    /** Saída para transporte: só bolsa RESERVADA entra em trânsito. */
    void despachar() {
        if (status != StatusBolsa.RESERVADA) {
            throw new IllegalStateException("Bolsa " + id + " está " + status + " e não pode ser despachada");
        }
        status = StatusBolsa.EM_TRANSITO;
    }

    /** Uma bolsa só pode ser entregue ao hospital se estiver RESERVADA ou EM_TRANSITO. */
    public boolean podeSerEntregue() {
        return status == StatusBolsa.RESERVADA || status == StatusBolsa.EM_TRANSITO;
    }

    /** Entrega confirmada: a bolsa reservada ou em trânsito passa a UTILIZADA. */
    void utilizar() {
        if (!podeSerEntregue()) {
            throw new IllegalStateException("Bolsa " + id + " está " + status + " e não pode ser entregue");
        }
        status = StatusBolsa.UTILIZADA;
    }

    /** Descarte (por exemplo, por vencimento): só bolsa DISPONIVEL é descartada pelo estoque. */
    void descartar() {
        exigirDisponivel("descartada");
        status = StatusBolsa.DESCARTADA;
    }

    /** Correção do tipo sanguíneo confirmado na coleta; só enquanto a bolsa está DISPONIVEL. */
    void corrigirTipo(TipoSanguineo novoTipo) {
        if (novoTipo == null) {
            throw new IllegalArgumentException("O tipo sanguíneo corrigido é obrigatório");
        }
        exigirDisponivel("corrigida");
        this.tipoSanguineo = novoTipo;
    }

    private void exigirDisponivel(String acao) {
        if (!estaDisponivel()) {
            throw new IllegalStateException("Bolsa " + id + " está " + status + " e não pode ser " + acao);
        }
    }

    // ---------------------------------------------------------------- consulta

    public Long getId() {
        return id;
    }

    public HemoComponente getHemoComponente() {
        return hemoComponente;
    }

    public TipoSanguineo getTipoSanguineo() {
        return tipoSanguineo;
    }

    public LocalDate getDataColeta() {
        return dataColeta;
    }

    /** Objeto de valor da validade; {@code null} só em bolsa reconstituída sem a data. */
    public Validade validade() {
        return validade;
    }

    public LocalDate getDataValidade() {
        return validade == null ? null : validade.data();
    }

    public StatusBolsa getStatus() {
        return status;
    }

    public Long getDoadorId() {
        return doadorId;
    }

    public Long getEstoqueId() {
        return estoqueId;
    }

    @Override
    public String toString() {
        return "Bolsa{id=" + id + ", " + hemoComponente + ", " + tipoSanguineo
                + ", validade=" + getDataValidade() + ", " + status + "}";
    }

    // ---------------------------------------------------------------- construção

    public static Builder builder() {
        return new Builder();
    }

    /**
     * Monta uma bolsa a partir de dados já conhecidos (reconstituição vinda do banco e dados de
     * teste). Não valida as regras de entrada: elas são conferidas por {@link Estoque#registrar}.
     */
    public static final class Builder {
        private Long id;
        private HemoComponente hemoComponente;
        private TipoSanguineo tipoSanguineo;
        private LocalDate dataColeta;
        private Validade validade;
        private StatusBolsa status = StatusBolsa.DISPONIVEL;
        private Long doadorId;
        private Long estoqueId;

        public Builder id(Long id) {
            this.id = id;
            return this;
        }

        public Builder hemoComponente(HemoComponente hemoComponente) {
            this.hemoComponente = hemoComponente;
            return this;
        }

        public Builder tipoSanguineo(TipoSanguineo tipoSanguineo) {
            this.tipoSanguineo = tipoSanguineo;
            return this;
        }

        public Builder dataColeta(LocalDate dataColeta) {
            this.dataColeta = dataColeta;
            return this;
        }

        public Builder dataValidade(LocalDate dataValidade) {
            this.validade = dataValidade == null ? null : new Validade(dataValidade);
            return this;
        }

        public Builder validade(Validade validade) {
            this.validade = validade;
            return this;
        }

        public Builder status(StatusBolsa status) {
            this.status = status;
            return this;
        }

        public Builder doadorId(Long doadorId) {
            this.doadorId = doadorId;
            return this;
        }

        public Builder estoqueId(Long estoqueId) {
            this.estoqueId = estoqueId;
            return this;
        }

        public Bolsa build() {
            return new Bolsa(this);
        }
    }
}
