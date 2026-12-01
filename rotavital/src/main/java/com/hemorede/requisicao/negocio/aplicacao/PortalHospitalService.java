package com.hemorede.requisicao.negocio.aplicacao;

import com.hemorede.requisicao.negocio.dominio.Hospital;
import com.hemorede.requisicao.negocio.dominio.Requisicao;
import com.hemorede.requisicao.negocio.aplicacao.HospitalRequisicaoRequest;
import com.hemorede.expedicao.negocio.aplicacao.RastreamentoResponse;
import com.hemorede.requisicao.negocio.aplicacao.RequisicaoRequest;
import com.hemorede.exception.AcessoNegadoRecursoException;
import com.hemorede.requisicao.dados.HospitalRepository;
import com.hemorede.requisicao.dados.RequisicaoRepository;
import com.hemorede.requisicao.negocio.aplicacao.RequisicaoService;
import com.hemorede.expedicao.negocio.aplicacao.RastreamentoService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Objects;

/**
 * Operações do perfil HOSPITAL. O hospitalId sempre vem do JWT; requisição de outro hospital
 * responde 404, igual a inexistente, para não revelar que ela existe.
 */
@Service
public class PortalHospitalService {

    private final RequisicaoRepository requisicaoRepository;
    private final HospitalRepository hospitalRepository;
    private final RequisicaoService requisicaoService;
    private final RastreamentoService rastreamentoService;
    private final BolsasDaRequisicao bolsasDaRequisicao;

    public PortalHospitalService(RequisicaoRepository requisicaoRepository, HospitalRepository hospitalRepository,
                                 RequisicaoService requisicaoService, RastreamentoService rastreamentoService,
                                 BolsasDaRequisicao bolsasDaRequisicao) {
        this.requisicaoRepository = requisicaoRepository;
        this.hospitalRepository = hospitalRepository;
        this.requisicaoService = requisicaoService;
        this.rastreamentoService = rastreamentoService;
        this.bolsasDaRequisicao = bolsasDaRequisicao;
    }

    public Hospital hospital(Long hospitalId) {
        return hospitalRepository.findById(hospitalId)
                .orElseThrow(() -> new AcessoNegadoRecursoException("Hospital não encontrado"));
    }

    public List<Requisicao> listar(Long hospitalId) {
        return bolsasDaRequisicao.preencher(
                requisicaoRepository.findByHospitalSolicitanteIdOrderByDataSolicitacaoDesc(hospitalId));
    }

    public Requisicao buscar(Long hospitalId, Long requisicaoId) {
        Requisicao r = requisicaoRepository.findById(requisicaoId)
                .orElseThrow(() -> new AcessoNegadoRecursoException("Requisição não encontrada: " + requisicaoId));
        if (r.getHospitalSolicitante() == null || !Objects.equals(r.getHospitalSolicitante().getId(), hospitalId)) {
            throw new AcessoNegadoRecursoException("Requisição não encontrada: " + requisicaoId);
        }
        return bolsasDaRequisicao.preencher(r);
    }

    @Transactional
    public Requisicao solicitar(Long hospitalId, HospitalRequisicaoRequest request) {
        return requisicaoService.registrar(new RequisicaoRequest(hospitalId, request.prioridade(), request.itens()));
    }

    @Transactional(readOnly = true)
    public RastreamentoResponse rastrear(Long hospitalId, Long requisicaoId) {
        return rastreamentoService.rastrear(buscar(hospitalId, requisicaoId));
    }

    @Transactional
    public Requisicao confirmarRecebimento(Long hospitalId, Long requisicaoId) {
        buscar(hospitalId, requisicaoId);
        return requisicaoService.confirmarEntrega(requisicaoId);
    }
}
