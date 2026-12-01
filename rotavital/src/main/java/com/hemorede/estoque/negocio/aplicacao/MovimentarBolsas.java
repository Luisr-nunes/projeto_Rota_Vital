package com.hemorede.estoque.negocio.aplicacao;

import com.hemorede.estoque.negocio.dominio.Bolsa;
import com.hemorede.estoque.negocio.dominio.BolsaRepository;
import com.hemorede.estoque.negocio.dominio.StatusBolsa;
import com.hemorede.exception.TransicaoStatusInvalidaException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Collection;
import java.util.List;

/** Implementa {@link MovimentacaoBolsas}: carrega as bolsas, aplica a regra da {@link Bolsa} e grava. */
@Service
public class MovimentarBolsas implements MovimentacaoBolsas {

    private final BolsaRepository bolsaRepository;

    public MovimentarBolsas(BolsaRepository bolsaRepository) {
        this.bolsaRepository = bolsaRepository;
    }

    @Override
    @Transactional(readOnly = true)
    public List<BolsaResumo> consultar(Collection<Long> ids) {
        return bolsaRepository.findAllById(ids).stream().map(BolsaResumo::de).toList();
    }

    @Override
    @Transactional
    public void despachar(Collection<Long> ids) {
        List<Bolsa> reservadas = bolsaRepository.findAllById(ids).stream()
                .filter(b -> b.getStatus() == StatusBolsa.RESERVADA)
                .toList();
        reservadas.forEach(Bolsa::despachar);
        bolsaRepository.saveAll(reservadas);
    }

    @Override
    @Transactional
    public void confirmarUso(Collection<Long> ids) {
        List<Bolsa> bolsas = bolsaRepository.findAllById(ids);
        for (Bolsa bolsa : bolsas) {
            if (!bolsa.podeSerEntregue()) {
                throw new TransicaoStatusInvalidaException("Bolsa " + bolsa.getId() + " está "
                        + bolsa.getStatus() + " e não pode ser entregue");
            }
        }
        bolsas.forEach(Bolsa::utilizar);
        bolsaRepository.saveAll(bolsas);
    }
}
