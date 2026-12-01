package com.hemorede.expedicao.dados;

import com.hemorede.expedicao.negocio.dominio.StatusVeiculo;
import com.hemorede.compartilhado.dominio.TipoRefrigeracao;
import com.hemorede.expedicao.negocio.dominio.Veiculo;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface VeiculoRepository extends JpaRepository<Veiculo, Long> {
    List<Veiculo> findByStatusAndTipoRefrigeracao(StatusVeiculo status, TipoRefrigeracao tipoRefrigeracao);
}
