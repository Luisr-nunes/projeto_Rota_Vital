package com.hemorede.estoque.negocio.aplicacao;

import com.hemorede.estoque.negocio.dominio.Bolsa;
import com.hemorede.estoque.negocio.dominio.BolsaRepository;
import com.hemorede.estoque.negocio.dominio.Estoque;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Collection;
import java.util.List;

/** Implementa {@link MovimentacaoBolsas}: carrega as bolsas, pede a mudança à raiz {@link Estoque} e grava. */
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
        // A regra fica na raiz do agregado; aqui só se carrega e grava.
        List<Bolsa> despachadas = Estoque.dasBolsas(bolsaRepository.findAllById(ids)).despachar(ids);
        bolsaRepository.saveAll(despachadas);
    }

    @Override
    @Transactional
    public void confirmarUso(Collection<Long> ids) {
        List<Bolsa> entregues = Estoque.dasBolsas(bolsaRepository.findAllById(ids)).confirmarEntrega(ids);
        bolsaRepository.saveAll(entregues);
    }
}
