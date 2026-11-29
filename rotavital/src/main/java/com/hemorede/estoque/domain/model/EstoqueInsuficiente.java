package com.hemorede.estoque.domain.model;

/** O Estoque não tem bolsas compatíveis e válidas suficientes; nenhuma bolsa foi alterada (I4). */
public class EstoqueInsuficiente extends RuntimeException {

    private final int necessarias;
    private final int disponiveis;

    public EstoqueInsuficiente(int necessarias, int disponiveis) {
        super("são necessárias " + necessarias + " bolsas compatíveis e há " + disponiveis);
        this.necessarias = necessarias;
        this.disponiveis = disponiveis;
    }

    public int necessarias() {
        return necessarias;
    }

    public int disponiveis() {
        return disponiveis;
    }
}
