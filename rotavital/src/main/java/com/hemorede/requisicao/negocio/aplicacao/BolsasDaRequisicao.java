package com.hemorede.requisicao.negocio.aplicacao;

import com.hemorede.estoque.negocio.aplicacao.BolsaResumo;
import com.hemorede.estoque.negocio.aplicacao.MovimentacaoBolsas;
import com.hemorede.requisicao.negocio.dominio.ItemRequisicao;
import com.hemorede.requisicao.negocio.dominio.Requisicao;
import org.springframework.stereotype.Component;

import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * Ponte da Requisição com o Estoque, só pelo caso de uso público {@link MovimentacaoBolsas}.
 * A requisição guarda os ids das bolsas; aqui eles viram o resumo que a API devolve.
 */
@Component
public class BolsasDaRequisicao {

    private final MovimentacaoBolsas movimentacaoBolsas;

    public BolsasDaRequisicao(MovimentacaoBolsas movimentacaoBolsas) {
        this.movimentacaoBolsas = movimentacaoBolsas;
    }

    /** Ids de todas as bolsas reservadas para a requisição. */
    public static List<Long> ids(Requisicao requisicao) {
        if (requisicao.getItens() == null) {
            return List.of();
        }
        return requisicao.getItens().stream()
                .filter(item -> item.getIdsBolsasAlocadas() != null)
                .flatMap(item -> item.getIdsBolsasAlocadas().stream())
                .toList();
    }

    /** Saída da rota: as bolsas reservadas da requisição passam a EM_TRANSITO no Estoque. */
    public void despachar(Requisicao requisicao) {
        movimentacaoBolsas.despachar(ids(requisicao));
    }

    /** Entrega: todas as bolsas da requisição passam a UTILIZADA, ou nenhuma (o Estoque decide). */
    public void confirmarUso(Requisicao requisicao) {
        movimentacaoBolsas.confirmarUso(ids(requisicao));
    }

    public Requisicao preencher(Requisicao requisicao) {
        if (requisicao != null) {
            preencher(List.of(requisicao));
        }
        return requisicao;
    }

    public List<Requisicao> preencher(List<Requisicao> requisicoes) {
        List<Long> todos = requisicoes.stream().flatMap(r -> ids(r).stream()).toList();
        Map<Long, BolsaResumo> porId = todos.isEmpty() ? Map.of()
                : movimentacaoBolsas.consultar(todos).stream()
                        .collect(Collectors.toMap(BolsaResumo::id, Function.identity(), (a, b) -> a));
        for (Requisicao requisicao : requisicoes) {
            if (requisicao.getItens() == null) {
                continue;
            }
            for (ItemRequisicao item : requisicao.getItens()) {
                item.setBolsasAlocadas(resumos(item.getIdsBolsasAlocadas(), porId));
            }
        }
        return requisicoes;
    }

    private static List<BolsaResumo> resumos(Collection<Long> ids, Map<Long, BolsaResumo> porId) {
        if (ids == null) {
            return List.of();
        }
        return ids.stream().map(porId::get).filter(r -> r != null).toList();
    }
}
