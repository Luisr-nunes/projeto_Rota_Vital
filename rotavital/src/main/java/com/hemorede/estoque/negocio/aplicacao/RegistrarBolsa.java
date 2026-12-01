package com.hemorede.estoque.negocio.aplicacao;

import com.hemorede.estoque.negocio.dominio.Bolsa;
import com.hemorede.estoque.negocio.dominio.BolsaColetada;
import com.hemorede.estoque.negocio.dominio.BolsaRepository;
import com.hemorede.estoque.negocio.dominio.Estoque;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;

/**
 * Caso de uso público do Estoque para a captação: dá entrada a uma bolsa coletada. As regras de
 * entrada (RN-03) estão no {@link Estoque}; aqui só se grava.
 */
@Service
public class RegistrarBolsa {

    private final BolsaRepository bolsaRepository;

    public RegistrarBolsa(BolsaRepository bolsaRepository) {
        this.bolsaRepository = bolsaRepository;
    }

    @Transactional
    public Bolsa registrar(BolsaColetada coleta) {
        Bolsa nova = Estoque.dasBolsas(List.of()).registrar(coleta, LocalDate.now());
        return bolsaRepository.save(nova);
    }
}
