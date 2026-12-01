package com.hemorede.requisicao.dados;

import com.hemorede.requisicao.negocio.dominio.ItemRequisicao;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ItemRequisicaoRepository extends JpaRepository<ItemRequisicao, Long> {
}
