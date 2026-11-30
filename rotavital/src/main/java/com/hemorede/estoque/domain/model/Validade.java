package com.hemorede.estoque.domain.model;

import com.hemorede.domain.regras.RegraValidadeBolsa;

import java.time.LocalDate;
import java.util.Objects;

/** Objeto de valor: data limite de uso da bolsa. Vence no fim do dia da data. */
public record Validade(LocalDate data) {

    public Validade {
        Objects.requireNonNull(data, "a validade é obrigatória");
    }

    public boolean vencidaEm(LocalDate hoje) {
        return RegraValidadeBolsa.vencida(data, hoje);
    }
}
