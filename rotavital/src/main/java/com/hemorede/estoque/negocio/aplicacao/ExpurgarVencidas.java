package com.hemorede.estoque.negocio.aplicacao;

import com.hemorede.estoque.negocio.dominio.Bolsa;
import com.hemorede.estoque.negocio.dominio.BolsaRepository;
import com.hemorede.estoque.negocio.dominio.Estoque;
import com.hemorede.estoque.negocio.dominio.StatusBolsa;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;

/**
 * Regra de negócio 3: bolsas vencidas nunca podem ser alocadas.
 * Job diário que varre o estoque e descarta automaticamente bolsas vencidas; a decisão de descartar
 * é do {@link Estoque}.
 */
@Service
public class ExpurgarVencidas {

    private final BolsaRepository bolsaRepository;

    public ExpurgarVencidas(BolsaRepository bolsaRepository) {
        this.bolsaRepository = bolsaRepository;
    }

    @Scheduled(cron = "0 0 3 * * *") // todo dia às 03h
    @Transactional
    public void expurgarBolsasVencidas() {
        LocalDate hoje = LocalDate.now();
        List<Bolsa> vencidas = bolsaRepository.findByStatusAndDataValidadeBefore(StatusBolsa.DISPONIVEL, hoje);

        List<Bolsa> descartadas = Estoque.dasBolsas(vencidas).expurgarVencidas(hoje);

        bolsaRepository.saveAll(descartadas);
    }
}
