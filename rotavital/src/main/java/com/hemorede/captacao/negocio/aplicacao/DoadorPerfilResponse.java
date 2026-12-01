package com.hemorede.captacao.negocio.aplicacao;

import com.hemorede.compartilhado.dominio.HemoComponente;
import com.hemorede.captacao.negocio.dominio.Sexo;
import com.hemorede.compartilhado.dominio.TipoSanguineo;

import java.time.LocalDate;
import java.util.List;

/** Painel do DOADOR: dados básicos, elegibilidade para doar e histórico de doações. */
public record DoadorPerfilResponse(
        Long id,
        String nome,
        String cpfMascarado,
        TipoSanguineo tipoSanguineo,
        Sexo sexo,
        LocalDate dataNascimento,
        Double pesoKg,
        String telefone,
        LocalDate dataUltimaDoacao,
        boolean apto,
        List<String> motivos,
        LocalDate proximaDataPossivel,
        List<Doacao> doacoes
) {
    public record Doacao(Long bolsaId, LocalDate dataColeta, HemoComponente hemoComponente, String status) {
    }
}
