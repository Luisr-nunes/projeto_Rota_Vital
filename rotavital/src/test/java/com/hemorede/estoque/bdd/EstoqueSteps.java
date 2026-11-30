package com.hemorede.estoque.bdd;

import com.hemorede.domain.enums.HemoComponente;
import com.hemorede.domain.enums.StatusBolsa;
import com.hemorede.domain.enums.TipoSanguineo;
import com.hemorede.estoque.domain.model.*;
import io.cucumber.java.pt.*;

import java.time.LocalDate;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

/** Steps do agregado Estoque em Java puro: sem Spring, sem banco, data fixa. */
public class EstoqueSteps {

    private static final LocalDate HOJE = LocalDate.of(2026, 12, 1);

    private final Map<String, Bolsa> bolsas = new LinkedHashMap<>();
    private PedidoDeReserva pedido;
    private EstoqueInsuficiente recusa;

    @Dado("um pedido de {int} bolsa(s) para receptor {string}")
    public void umPedido(int quantidade, String receptor) {
        pedido = new PedidoDeReserva(HemoComponente.HEMACIAS, TipoSanguineo.valueOf(receptor), new Quantidade(quantidade));
    }

    @Dado("no estoque uma bolsa {string} do tipo {string} com validade em {int} dias")
    public void umaBolsa(String nome, String tipo, int dias) {
        bolsas.put(nome, new Bolsa((long) bolsas.size() + 1, TipoSanguineo.valueOf(tipo), HemoComponente.HEMACIAS,
                new Validade(HOJE.plusDays(dias)), StatusBolsa.DISPONIVEL));
    }

    @Quando("o Marcos solicita a reserva")
    public void solicitaReserva() {
        try {
            new Estoque(List.copyOf(bolsas.values())).reservar(pedido, HOJE);
        } catch (EstoqueInsuficiente e) {
            recusa = e;
        }
    }

    @Entao("a bolsa {string} fica {string}")
    public void bolsaFica(String nome, String status) {
        assertEquals(StatusBolsa.valueOf(status), bolsas.get(nome).status());
    }

    @Entao("o estoque informa que sao necessarias {int} bolsas e ha {int}")
    public void estoqueInforma(int necessarias, int disponiveis) {
        assertNotNull(recusa, "a reserva deveria ter sido recusada");
        assertEquals(necessarias, recusa.necessarias());
        assertEquals(disponiveis, recusa.disponiveis());
    }
}
