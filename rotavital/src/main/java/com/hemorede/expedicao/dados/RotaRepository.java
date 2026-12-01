package com.hemorede.expedicao.dados;

import com.hemorede.expedicao.negocio.dominio.Rota;
import org.springframework.data.jpa.repository.JpaRepository;

public interface RotaRepository extends JpaRepository<Rota, Long> {
}
