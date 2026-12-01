package com.hemorede.requisicao.dados;

import com.hemorede.requisicao.negocio.dominio.Hospital;
import org.springframework.data.jpa.repository.JpaRepository;

public interface HospitalRepository extends JpaRepository<Hospital, Long> {
}
