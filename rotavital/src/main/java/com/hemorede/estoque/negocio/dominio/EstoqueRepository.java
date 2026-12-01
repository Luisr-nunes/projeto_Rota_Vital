package com.hemorede.estoque.negocio.dominio;

import java.util.List;
import java.util.Optional;

/**
 * Porta de saída do domínio para guardar e buscar estoques. Os estoques voltam sem as bolsas
 * (carga parcial deliberada: o estoque pode ter dezenas de milhares); quem opera sobre bolsas
 * as carrega pelo {@link BolsaRepository}.
 */
public interface EstoqueRepository {

    Estoque save(Estoque estoque);

    Optional<Estoque> findById(Long id);

    List<Estoque> findAll();

    List<Estoque> findByHospitalId(Long hospitalId);
}
