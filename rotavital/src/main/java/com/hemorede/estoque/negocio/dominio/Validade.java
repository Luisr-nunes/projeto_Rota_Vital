package com.hemorede.estoque.negocio.dominio;

import com.hemorede.compartilhado.dominio.HemoComponente;

import java.time.LocalDate;

/**
 * Objeto de valor: data limite de uso de uma bolsa (coleta mais os dias de validade do
 * hemocomponente). Imutável.
 * <p>
 * A bolsa vence no fim do dia da validade: só está vencida se a data limite for anterior a hoje.
 * As contas ficam em {@link RegraValidadeBolsa} (RN-03), para haver uma única implementação.
 * </p>
 */
public record Validade(LocalDate data) implements Comparable<Validade> {

    public Validade {
        if (data == null) {
            throw new IllegalArgumentException("A data de validade é obrigatória");
        }
    }

    public static Validade de(LocalDate data) {
        return new Validade(data);
    }

    /** Validade padrão do hemocomponente: data da coleta mais o prazo máximo do componente. */
    public static Validade padrao(HemoComponente componente, LocalDate dataColeta) {
        return new Validade(RegraValidadeBolsa.validadePadrao(componente, dataColeta));
    }

    public boolean vencidaEm(LocalDate hoje) {
        return RegraValidadeBolsa.vencida(data, hoje);
    }

    /** Dias até vencer: 0 = vence hoje, negativo = já venceu. */
    public long diasParaVencer(LocalDate hoje) {
        return RegraValidadeBolsa.diasParaVencer(data, hoje);
    }

    /** {@code true} se vence até {@code limite}, inclusive. */
    public boolean venceAte(LocalDate limite) {
        return !data.isAfter(limite);
    }

    @Override
    public int compareTo(Validade outra) {
        return data.compareTo(outra.data);
    }
}
