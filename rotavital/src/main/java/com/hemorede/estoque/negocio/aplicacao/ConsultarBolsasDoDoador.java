package com.hemorede.estoque.negocio.aplicacao;

import com.hemorede.compartilhado.dominio.TipoSanguineo;
import com.hemorede.estoque.negocio.dominio.Bolsa;
import com.hemorede.estoque.negocio.dominio.BolsaRepository;
import com.hemorede.estoque.negocio.dominio.StatusBolsa;
import com.hemorede.exception.TransicaoStatusInvalidaException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;

/** Implementa {@link BolsasDoDoador} sobre o repositório do Estoque. */
@Service
public class ConsultarBolsasDoDoador implements BolsasDoDoador {

    private final BolsaRepository bolsaRepository;

    public ConsultarBolsasDoDoador(BolsaRepository bolsaRepository) {
        this.bolsaRepository = bolsaRepository;
    }

    @Override
    @Transactional(readOnly = true)
    public List<BolsaResumo> historico(Long doadorId) {
        return bolsaRepository.findByDoadorIdOrderByDataColetaDesc(doadorId).stream().map(BolsaResumo::de).toList();
    }

    @Override
    @Transactional(readOnly = true)
    public long contarColetasDepoisDe(Long doadorId, LocalDate data) {
        return bolsaRepository.countByDoadorIdAndDataColetaAfter(doadorId, data);
    }

    @Override
    @Transactional
    public void corrigirTipo(Long doadorId, TipoSanguineo novoTipo) {
        List<Bolsa> bolsas = bolsaRepository.findByDoadorIdOrderByDataColetaDesc(doadorId);
        boolean emUso = bolsas.stream().anyMatch(b ->
                b.getStatus() == StatusBolsa.RESERVADA || b.getStatus() == StatusBolsa.EM_TRANSITO);
        if (emUso) {
            throw new TransicaoStatusInvalidaException("O doador " + doadorId
                    + " tem bolsa reservada ou em trânsito; conclua ou cancele a requisição antes de corrigir o tipo.");
        }
        List<Bolsa> disponiveis = bolsas.stream().filter(Bolsa::estaDisponivel).toList();
        disponiveis.forEach(b -> b.corrigirTipo(novoTipo));
        bolsaRepository.saveAll(disponiveis);
    }
}
