package com.hemorede.expedicao.dados;

import com.hemorede.expedicao.negocio.dominio.Motorista;
import org.springframework.data.jpa.repository.JpaRepository;

public interface MotoristaRepository extends JpaRepository<Motorista, Long> {
}
