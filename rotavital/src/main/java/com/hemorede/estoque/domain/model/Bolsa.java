package com.hemorede.estoque.domain.model;

import com.hemorede.domain.enums.HemoComponente;
import com.hemorede.domain.enums.StatusBolsa;
import com.hemorede.domain.enums.TipoSanguineo;

import java.util.Objects;

/**
 * Entidade interna do agregado Estoque (Seção B.1), em Java puro.
 * Só muda de status pela raiz: quem quer reservar pede ao Estoque.
 */
public class Bolsa {

    private final Long id;
    private final TipoSanguineo tipo;
    private final HemoComponente componente;
    private final Validade validade;
    private StatusBolsa status;

    public Bolsa(Long id, TipoSanguineo tipo, HemoComponente componente, Validade validade, StatusBolsa status) {
        this.id = id;
        this.tipo = Objects.requireNonNull(tipo, "o tipo sanguíneo é obrigatório");
        this.componente = Objects.requireNonNull(componente, "o componente é obrigatório");
        this.validade = Objects.requireNonNull(validade, "a validade é obrigatória");
        this.status = Objects.requireNonNull(status, "o status é obrigatório");
    }

    public boolean estaDisponivel() {
        return status == StatusBolsa.DISPONIVEL;
    }

    /** I5: só bolsa DISPONIVEL pode ser reservada. Pacote-privado: só a raiz chama. */
    void reservar() {
        if (!estaDisponivel()) {
            throw new IllegalStateException("bolsa " + id + " está " + status + " e não pode ser reservada");
        }
        status = StatusBolsa.RESERVADA;
    }

    public Long id() {
        return id;
    }

    public TipoSanguineo tipo() {
        return tipo;
    }

    public HemoComponente componente() {
        return componente;
    }

    public Validade validade() {
        return validade;
    }

    public StatusBolsa status() {
        return status;
    }
}
