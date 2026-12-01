package com.hemorede.estoque.negocio.aplicacao;

import com.hemorede.compartilhado.dominio.HemoComponente;
import com.hemorede.compartilhado.dominio.TipoSanguineo;

import java.util.List;

/** Caso de uso público do contexto de Estoque para reservar bolsas compatíveis. */
public interface ReservaEstoque {

    /** Reserva as bolsas pela regra do agregado (compatibilidade, validade e FEFO) e devolve o que foi reservado. */
    List<BolsaResumo> reservar(HemoComponente componente, TipoSanguineo tipoSolicitado, int quantidade);
}
