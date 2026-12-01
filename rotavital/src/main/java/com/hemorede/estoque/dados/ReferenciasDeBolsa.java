package com.hemorede.estoque.dados;

import com.hemorede.estoque.negocio.dominio.Bolsa;
import org.springframework.stereotype.Component;

import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * PONTE TRANSITÓRIA. O {@code ItemRequisicao} ainda mapeia {@code @ManyToMany} direto para a entidade
 * JPA da bolsa, então a requisição precisa de {@link BolsaJpaEntity} para guardar as bolsas que o
 * Estoque reservou. Esta classe devolve as entidades correspondentes, na mesma ordem.
 * <p>
 * Some quando o contexto Requisição for migrado e passar a guardar só os ids das bolsas (Seção B:
 * ninguém fora do Estoque guarda referência direta a uma bolsa).
 * </p>
 */
@Component
public class ReferenciasDeBolsa {

    private final BolsaJpaRepository jpa;

    public ReferenciasDeBolsa(BolsaJpaRepository jpa) {
        this.jpa = jpa;
    }

    public List<BolsaJpaEntity> de(Collection<Bolsa> bolsas) {
        List<Long> ids = bolsas.stream().map(Bolsa::getId).toList();
        Map<Long, BolsaJpaEntity> porId = new LinkedHashMap<>();
        jpa.findAllById(ids).forEach(e -> porId.put(e.getId(), e));
        return ids.stream().map(porId::get).toList();
    }
}
