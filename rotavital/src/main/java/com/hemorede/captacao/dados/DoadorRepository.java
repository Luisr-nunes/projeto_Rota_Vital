package com.hemorede.captacao.dados;

import com.hemorede.captacao.negocio.dominio.Doador;
import org.springframework.data.jpa.repository.JpaRepository;

public interface DoadorRepository extends JpaRepository<Doador, Long> {
    Doador findByCpf(String cpf);

    boolean existsByCpf(String cpf);
}
