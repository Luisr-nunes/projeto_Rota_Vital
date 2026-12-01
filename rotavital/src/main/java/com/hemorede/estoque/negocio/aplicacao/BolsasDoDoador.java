package com.hemorede.estoque.negocio.aplicacao;

import com.hemorede.compartilhado.dominio.TipoSanguineo;

import java.time.LocalDate;
import java.util.List;

/** Caso de uso público do Estoque para a Captação: o que o Estoque sabe das bolsas de um doador. */
public interface BolsasDoDoador {

    /** Bolsas coletadas do doador, da coleta mais recente para a mais antiga. */
    List<BolsaResumo> historico(Long doadorId);

    /** Quantas coletas o doador teve depois da data informada (RN-04, frequência anual). */
    long contarColetasDepoisDe(Long doadorId, LocalDate data);

    /**
     * Correção do tipo sanguíneo confirmada pelo hemocentro: as bolsas DISPONIVEL do doador passam
     * ao novo tipo. Se houver bolsa dele RESERVADA ou EM_TRANSITO, nada muda e é lançada
     * {@code TransicaoStatusInvalidaException}.
     */
    void corrigirTipo(Long doadorId, TipoSanguineo novoTipo);
}
