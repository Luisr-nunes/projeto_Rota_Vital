package com.hemorede.estoque.apresentacao;

import com.hemorede.estoque.negocio.dominio.Estoque;

/**
 * Resposta de {@code GET /api/v1/estoques}: o cabeçalho de um estoque. O hospital aparece só pelo
 * identificador (ele fica fora do agregado), e as bolsas têm endpoint próprio.
 */
public record EstoqueResponse(Long id, Long hospitalId, Integer capacidadeMaxima) {

    public static EstoqueResponse de(Estoque estoque) {
        return new EstoqueResponse(estoque.getId(), estoque.getHospitalId(), estoque.getCapacidadeMaxima());
    }
}
