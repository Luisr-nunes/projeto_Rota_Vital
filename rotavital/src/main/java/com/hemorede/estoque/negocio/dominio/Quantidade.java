package com.hemorede.estoque.negocio.dominio;

/** Objeto de valor: quantidade inteira de bolsas, sempre maior que zero. Imutável. */
public record Quantidade(int valor) {

    public Quantidade {
        if (valor <= 0) {
            throw new IllegalArgumentException("A quantidade deve ser maior que zero: " + valor);
        }
    }

    public static Quantidade de(int valor) {
        return new Quantidade(valor);
    }
}
