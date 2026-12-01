package com.hemorede.expedicao.negocio.aplicacao;

import com.hemorede.algoritmos.DadosSinteticos;
import com.hemorede.expedicao.negocio.dominio.GrafoRotas;
import com.hemorede.requisicao.negocio.dominio.Prioridade;
import com.hemorede.requisicao.negocio.dominio.StatusRequisicao;
import com.hemorede.expedicao.negocio.dominio.StatusVeiculo;
import com.hemorede.requisicao.negocio.dominio.Hospital;
import com.hemorede.requisicao.negocio.dominio.Requisicao;
import com.hemorede.expedicao.negocio.dominio.Veiculo;
import com.hemorede.exception.RotaIndisponivelException;
import com.hemorede.exception.VeiculoIncompativelException;
import com.hemorede.requisicao.dados.RequisicaoRepository;
import com.hemorede.expedicao.dados.VeiculoRepository;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * Regra de negócio 5: requisições urgentes têm prioridade de roteirização.
 * Regra de negócio 6: veículo só pode atender rota se a refrigeração for
 * compatível com o hemocomponente transportado.
 */
@Service
public class RoteirizacaoService {

    private final RequisicaoRepository requisicaoRepository;
    private final VeiculoRepository veiculoRepository;
    private final GrafoRotas grafoRotas;

    public RoteirizacaoService(RequisicaoRepository requisicaoRepository, VeiculoRepository veiculoRepository,
                                GrafoRotas grafoRotas) {
        this.requisicaoRepository = requisicaoRepository;
        this.veiculoRepository = veiculoRepository;
        this.grafoRotas = grafoRotas;
    }

    /**
     * Retorna as requisições pendentes de roteirização, com as urgentes
     * primeiro (ordenação já vem do repository).
     */
    public List<Requisicao> proximasParaRoteirizar() {
        return requisicaoRepository
                .findByStatusOrderByPrioridadeAscDataSolicitacaoAsc(StatusRequisicao.APROVADA);
    }

    public Veiculo selecionarVeiculoCompativel(Requisicao requisicao) {
        var componente = requisicao.getItens().isEmpty()
                ? null
                : requisicao.getItens().get(0).getHemoComponente();

        if (componente == null) {
            throw new IllegalStateException("Requisição sem itens: " + requisicao.getId());
        }

        List<Veiculo> disponiveis = veiculoRepository.findByStatusAndTipoRefrigeracao(
                StatusVeiculo.DISPONIVEL, componente.getRefrigeracaoExigida());

        if (disponiveis.isEmpty()) {
            throw new VeiculoIncompativelException(
                    "Nenhum veículo disponível com refrigeração compatível com "
                            + componente + " para a requisição " + requisicao.getId());
        }

        // Em um cenário real, aqui entraria cálculo de distância até o hospital
        // solicitante (ex: fórmula de Haversine com lat/long) para escolher o
        // veículo mais próximo. Simplificado para o primeiro compatível.
        return disponiveis.get(0);
    }

    public boolean isUrgente(Requisicao requisicao) {
        return requisicao.getPrioridade() == Prioridade.URGENTE;
    }

    /**
     * HU05: calcula a rota de menor custo do Hemocentro até o hospital
     * solicitante da requisição, via Dijkstra ({@link GrafoRotas}).
     */
    public GrafoRotas.ResultadoRota calcularRotaMinima(Requisicao requisicao) {
        Hospital hospital = requisicao.getHospitalSolicitante();
        if (hospital == null || hospital.getCodigoNo() == null || hospital.getCodigoNo().isBlank()) {
            throw new RotaIndisponivelException(
                    "Hospital solicitante da requisição " + requisicao.getId()
                            + " não possui nó associado no grafo de rotas.");
        }

        GrafoRotas.ResultadoRota resultado = grafoRotas.calcularMenorRota(
                DadosSinteticos.N0_HEMOCENTRO, hospital.getCodigoNo());

        if (resultado.caminho().isEmpty()) {
            throw new RotaIndisponivelException(
                    "Não há rota alcançável do Hemocentro até " + hospital.getNome()
                            + " (nó " + hospital.getCodigoNo() + ").");
        }

        return resultado;
    }
}
