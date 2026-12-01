package com.hemorede.algoritmos;

import com.hemorede.compartilhado.dominio.TipoSanguineo;
import com.hemorede.estoque.negocio.dominio.Bolsa;
import com.hemorede.estoque.negocio.dominio.MatrizCompatibilidade;

import java.time.LocalDate;

/**
 * Índice de estoque por hash (AED AV2): tipo sanguíneo -> {@link ListaFEFO}, com encadeamento separado.
 *
 * <p>Espelho em C: {@code NoHash *baldes[CAPACIDADE]} e {@code h(tipo) = tipo % CAPACIDADE}.
 * CAPACIDADE = 7, primo e menor que os 8 tipos: A+ (0) e O- (7) caem no mesmo balde, então o
 * encadeamento é exercitado de verdade.</p>
 *
 * <p>Complexidade: {@link #buscar} e {@link #adicionar} O(1 + α) para achar a lista (α = 8/7),
 * mais O(n) da inserção ordenada; {@link #alocar} O(k) sobre os k ≤ 8 doadores do matching.</p>
 */
public class TabelaHashEstoque {

    static final int CAPACIDADE = 7;

    private static final class NoHash {
        private final TipoSanguineo chave;
        private final ListaFEFO fila = new ListaFEFO();
        private NoHash proximo;

        private NoHash(TipoSanguineo chave) {
            this.chave = chave;
        }
    }

    private final NoHash[] baldes = new NoHash[CAPACIDADE];

    static int hash(TipoSanguineo tipo) {
        return tipo.ordinal() % CAPACIDADE;
    }

    public void adicionar(Bolsa bolsa) {
        if (bolsa == null || bolsa.getTipoSanguineo() == null) {
            throw new IllegalArgumentException("a bolsa e o tipo sanguíneo são obrigatórios");
        }
        fila(bolsa.getTipoSanguineo(), true).inserir(bolsa);
    }

    /** Lista FEFO do tipo; null se nenhuma bolsa desse tipo foi indexada. */
    public ListaFEFO buscar(TipoSanguineo tipo) {
        return fila(tipo, false);
    }

    /**
     * Dado um pedido para o receptor, tira do índice a bolsa compatível que vence primeiro,
     * olhando os doadores na ordem do matching (empate de validade fica com o tipo idêntico).
     * Vencidas saem da frente das listas. Devolve null se nenhuma compatível e válida.
     */
    public Bolsa alocar(TipoSanguineo receptor, MatrizCompatibilidade matriz, LocalDate hoje) {
        ListaFEFO origem = null;
        for (TipoSanguineo doador : matriz.matching(receptor)) {
            ListaFEFO lista = buscar(doador);
            if (lista == null) {
                continue;
            }
            lista.descartarVencidas(hoje);
            Bolsa candidata = lista.primeira();
            if (candidata != null && (origem == null
                    || candidata.getDataValidade().isBefore(origem.primeira().getDataValidade()))) {
                origem = lista;
            }
        }
        return origem == null ? null : origem.removerPrimeira();
    }

    private ListaFEFO fila(TipoSanguineo tipo, boolean criar) {
        int i = hash(tipo);
        for (NoHash no = baldes[i]; no != null; no = no.proximo) {
            if (no.chave == tipo) {
                return no.fila;
            }
        }
        if (!criar) {
            return null;
        }
        NoHash novo = new NoHash(tipo);
        novo.proximo = baldes[i];
        baldes[i] = novo;
        return novo.fila;
    }
}
