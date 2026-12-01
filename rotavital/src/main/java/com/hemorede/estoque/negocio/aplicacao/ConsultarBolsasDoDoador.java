package com.hemorede.estoque.negocio.aplicacao;

import com.hemorede.compartilhado.dominio.TipoSanguineo;
import com.hemorede.estoque.negocio.dominio.Bolsa;
import com.hemorede.estoque.negocio.dominio.BolsaRepository;
import com.hemorede.estoque.negocio.dominio.Estoque;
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
        // A regra (recusar com bolsa em uso, corrigir só as disponíveis) fica na raiz do agregado.
        List<Bolsa> corrigidas = Estoque.dasBolsas(bolsaRepository.findByDoadorIdOrderByDataColetaDesc(doadorId))
                .corrigirTipoDoDoador(doadorId, novoTipo);
        bolsaRepository.saveAll(corrigidas);
    }
}
