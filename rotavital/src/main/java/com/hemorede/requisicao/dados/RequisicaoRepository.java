package com.hemorede.requisicao.dados;

import com.hemorede.requisicao.negocio.dominio.Prioridade;
import com.hemorede.requisicao.negocio.dominio.StatusRequisicao;
import com.hemorede.requisicao.negocio.dominio.Requisicao;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface RequisicaoRepository extends JpaRepository<Requisicao, Long> {
    List<Requisicao> findByStatusOrderByPrioridadeAscDataSolicitacaoAsc(StatusRequisicao status);
    List<Requisicao> findByPrioridadeAndStatus(Prioridade prioridade, StatusRequisicao status);

    // Perfil HOSPITAL: só as requisições do hospital do token.
    List<Requisicao> findByHospitalSolicitanteIdOrderByDataSolicitacaoDesc(Long hospitalId);
}
