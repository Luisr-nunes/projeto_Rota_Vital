package com.hemorede.estoque.bdd;

import com.hemorede.compartilhado.dominio.HemoComponente;
import com.hemorede.compartilhado.dominio.TipoSanguineo;
import com.hemorede.estoque.negocio.dominio.Bolsa;
import com.hemorede.estoque.negocio.dominio.Estoque;
import com.hemorede.estoque.negocio.dominio.PedidoDeReserva;
import com.hemorede.estoque.negocio.dominio.Quantidade;
import com.hemorede.estoque.negocio.dominio.StatusBolsa;
import com.hemorede.estoque.negocio.dominio.Validade;
import com.hemorede.exception.EstoqueCompativelInsuficienteException;
import com.hemorede.exception.NenhumaBolsaCompativelException;
import io.cucumber.java.pt.*;

import java.time.LocalDate;
import java.util.LinkedHashMap;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

/** Steps do agregado Estoque em Java puro: sem Spring, sem banco, data fixa. */
public class EstoqueSteps {

    private static final LocalDate HOJE = LocalDate.of(2026, 12, 1);

    private final Map<String, Bolsa> bolsas = new LinkedHashMap<>();
    private PedidoDeReserva pedido;
    private Integer necessarias;
    private Integer disponiveis;

    @Dado("um pedido de {int} bolsa(s) para receptor {string}")
    public void umPedido(int quantidade, String receptor) {
        pedido = new PedidoDeReserva(HemoComponente.HEMACIAS, TipoSanguineo.valueOf(receptor), new Quantidade(quantidade));
    }

    @Dado("no estoque uma bolsa {string} do tipo {string} com validade em {int} dias")
    public void umaBolsa(String nome, String tipo, int dias) {
        bolsas.put(nome, Bolsa.builder()
                .id((long) bolsas.size() + 1)
                .tipoSanguineo(TipoSanguineo.valueOf(tipo))
                .hemoComponente(HemoComponente.HEMACIAS)
                .validade(new Validade(HOJE.plusDays(dias)))
                .status(StatusBolsa.DISPONIVEL)
                .build());
    }

    @Quando("o Marcos solicita a reserva")
    public void solicitaReserva() {
        try {
            Estoque.dasBolsas(bolsas.values()).reservar(pedido, HOJE);
        } catch (EstoqueCompativelInsuficienteException e) {
            necessarias = e.getQuantidadeNecessaria();
            disponiveis = e.getQuantidadeDisponivel();
        } catch (NenhumaBolsaCompativelException e) {
            necessarias = pedido.quantidade().valor();
            disponiveis = 0;
        }
    }

    @Entao("a bolsa {string} fica {string}")
    public void bolsaFica(String nome, String status) {
        assertEquals(StatusBolsa.valueOf(status), bolsas.get(nome).getStatus());
    }

    @Entao("o estoque informa que sao necessarias {int} bolsas e ha {int}")
    public void estoqueInforma(int esperadasNecessarias, int esperadasDisponiveis) {
        assertNotNull(necessarias, "a reserva deveria ter sido recusada");
        assertEquals(esperadasNecessarias, necessarias);
        assertEquals(esperadasDisponiveis, disponiveis);
    }
}
