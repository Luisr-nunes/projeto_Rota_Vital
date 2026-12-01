package com.hemorede.algoritmos;

import com.hemorede.estoque.negocio.dominio.Bolsa;

import java.time.LocalDate;

/**
 * FEFO por inserção ordenada (AED AV2): lista simplesmente encadeada mantida em ordem de validade.
 *
 * <p>Espelho em C: {@code struct NoFEFO { Bolsa bolsa; struct NoFEFO *proximo; }}. Cada {@code new No}
 * corresponde a um {@code malloc}; o nó tirado em {@link #removerPrimeira()} é o {@code free} do C.
 * Sem coleções do java.util por dentro, para a tradução ser linha a linha.</p>
 *
 * <p>Complexidade: {@link #inserir} O(n) (busca sequencial da posição); {@link #primeira} e
 * {@link #removerPrimeira} O(1).</p>
 */
public class ListaFEFO {

    private static final class No {
        private final Bolsa bolsa;
        private No proximo;

        private No(Bolsa bolsa) {
            this.bolsa = bolsa;
        }
    }

    private No inicio;
    private int tamanho;

    public void inserir(Bolsa bolsa) {
        if (bolsa == null || bolsa.getDataValidade() == null) {
            throw new IllegalArgumentException("a bolsa e a validade são obrigatórias");
        }
        No novo = new No(bolsa);
        if (inicio == null || comparar(bolsa, inicio.bolsa) < 0) {
            novo.proximo = inicio;
            inicio = novo;
        } else {
            No atual = inicio;
            // anda enquanto o próximo sai antes ou empata: empate fica atrás (inserção estável)
            while (atual.proximo != null && comparar(bolsa, atual.proximo.bolsa) >= 0) {
                atual = atual.proximo;
            }
            novo.proximo = atual.proximo;
            atual.proximo = novo;
        }
        tamanho++;
    }

    /** Bolsa que vence primeiro, sem tirar da lista; null se vazia. */
    public Bolsa primeira() {
        return inicio == null ? null : inicio.bolsa;
    }

    /** Tira e devolve a bolsa que vence primeiro; null se vazia. */
    public Bolsa removerPrimeira() {
        if (inicio == null) {
            return null;
        }
        Bolsa bolsa = inicio.bolsa;
        inicio = inicio.proximo;
        tamanho--;
        return bolsa;
    }

    /** Tira da frente as bolsas vencidas (validade antes de hoje). Como a lista é ordenada, estão todas no início. */
    public int descartarVencidas(LocalDate hoje) {
        int descartadas = 0;
        while (inicio != null && inicio.bolsa.getDataValidade().isBefore(hoje)) {
            removerPrimeira();
            descartadas++;
        }
        return descartadas;
    }

    public int tamanho() {
        return tamanho;
    }

    /** Mesma ordem da FilaFEFO: validade, depois coleta mais antiga, depois menor id (nulos por último). */
    static int comparar(Bolsa a, Bolsa b) {
        int cmp = a.getDataValidade().compareTo(b.getDataValidade());
        if (cmp == 0) {
            cmp = compararNulosPorUltimo(a.getDataColeta(), b.getDataColeta());
        }
        if (cmp == 0) {
            cmp = compararNulosPorUltimo(a.getId(), b.getId());
        }
        return cmp;
    }

    private static <T extends Comparable<T>> int compararNulosPorUltimo(T a, T b) {
        if (a == null || b == null) {
            return a == null ? (b == null ? 0 : 1) : -1;
        }
        return a.compareTo(b);
    }
}
