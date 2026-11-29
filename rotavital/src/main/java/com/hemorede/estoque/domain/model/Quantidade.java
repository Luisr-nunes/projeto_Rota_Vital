package com.hemorede.estoque.domain.model;

/** Objeto de valor: quantidade de bolsas pedida, sempre inteira e maior que zero. */
public record Quantidade(int valor) {

    public Quantidade {
        if (valor <= 0) {
            throw new IllegalArgumentException("a quantidade deve ser maior que zero");
        }
    }
}
