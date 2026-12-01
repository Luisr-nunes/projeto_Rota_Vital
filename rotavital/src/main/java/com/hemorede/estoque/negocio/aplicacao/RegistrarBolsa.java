package com.hemorede.estoque.negocio.aplicacao;

import com.hemorede.compartilhado.dominio.HemoComponente;
import com.hemorede.compartilhado.dominio.TipoSanguineo;
import com.hemorede.estoque.negocio.dominio.Bolsa;
import com.hemorede.estoque.negocio.dominio.BolsaColetada;
import com.hemorede.estoque.negocio.dominio.BolsaRepository;
import com.hemorede.estoque.negocio.dominio.Estoque;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;

/**
 * Caso de uso público do Estoque para a Captação: dá entrada a uma bolsa coletada. A Captação
 * manda só dados simples; quem monta a {@link BolsaColetada} e aplica as regras de entrada (RN-03)
 * é o Estoque.
 */
@Service
public class RegistrarBolsa {

    private final BolsaRepository bolsaRepository;

    public RegistrarBolsa(BolsaRepository bolsaRepository) {
        this.bolsaRepository = bolsaRepository;
    }

    /**
     * Confere as datas da coleta sem gravar nada, para a Captação falhar cedo (HTTP 400) antes das
     * regras do doador. O {@link Estoque} confere de novo ao registrar.
     */
    public void conferirDatas(TipoSanguineo tipoSanguineo, HemoComponente hemoComponente,
                              LocalDate dataColeta, LocalDate validade) {
        new BolsaColetada(null, tipoSanguineo, hemoComponente, dataColeta, validade).validarDatas(LocalDate.now());
    }

    @Transactional
    public BolsaResumo registrar(Long doadorId, TipoSanguineo tipoSanguineo, HemoComponente hemoComponente,
                                 LocalDate dataColeta, LocalDate validade) {
        BolsaColetada coleta = new BolsaColetada(doadorId, tipoSanguineo, hemoComponente, dataColeta, validade);
        Bolsa nova = Estoque.dasBolsas(List.of()).registrar(coleta, LocalDate.now());
        return BolsaResumo.de(bolsaRepository.save(nova));
    }
}
