package com.hemorede.controller;

import com.hemorede.compartilhado.dominio.HemoComponente;
import org.springframework.security.test.context.support.WithMockUser;
import com.hemorede.requisicao.negocio.dominio.Prioridade;
import com.hemorede.estoque.negocio.dominio.StatusBolsa;
import com.hemorede.requisicao.negocio.dominio.StatusRequisicao;
import com.hemorede.compartilhado.dominio.TipoSanguineo;
import com.hemorede.estoque.negocio.dominio.Bolsa;
import com.hemorede.requisicao.negocio.dominio.Hospital;
import com.hemorede.requisicao.negocio.dominio.ItemRequisicao;
import com.hemorede.requisicao.negocio.dominio.Requisicao;
import com.hemorede.estoque.negocio.dominio.BolsaRepository;
import com.hemorede.estoque.dados.ReferenciasDeBolsa;
import com.hemorede.requisicao.dados.HospitalRepository;
import com.hemorede.requisicao.dados.RequisicaoRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.support.TransactionTemplate;

import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * HU06 — Confirmar entrega (PI2-181): PATCH /api/v1/requisicoes/{id}/entrega.
 */
@SpringBootTest(properties = {
        "spring.datasource.url=jdbc:h2:mem:confirmar_entrega;DB_CLOSE_DELAY=-1",
        "hemorede.seed.enabled=false"
})
@AutoConfigureMockMvc
// Operações do hemocentro: a API exige o perfil HEMOCENTRO desde a autenticação JWT.
@WithMockUser(roles = "HEMOCENTRO")
class ConfirmarEntregaIntegrationTest {

    @Autowired
    private MockMvc mockMvc;
    @Autowired
    private HospitalRepository hospitalRepository;
    @Autowired
    private BolsaRepository bolsaRepository;
    @Autowired
    private ReferenciasDeBolsa referenciasDeBolsa;
    @Autowired
    private RequisicaoRepository requisicaoRepository;
    @Autowired
    private PlatformTransactionManager transactionManager;

    @BeforeEach
    void limparBanco() {
        new TransactionTemplate(transactionManager).executeWithoutResult(s -> {
            requisicaoRepository.deleteAll();
            requisicaoRepository.flush();
            bolsaRepository.deleteAll();
            hospitalRepository.deleteAll();
        });
    }

    @Test
    @DisplayName("Dada requisição ALOCADA, quando confirmar a entrega, então fica ENTREGUE e as bolsas UTILIZADA")
    void deveConfirmarEntregaDeRequisicaoAlocada() throws Exception {
        Bolsa bolsa = bolsaRepository.save(novaBolsa(StatusBolsa.RESERVADA));
        Requisicao requisicao = requisicaoRepository.save(
                novaRequisicao(StatusRequisicao.ALOCADA, List.of(bolsa)));

        mockMvc.perform(patch("/api/v1/requisicoes/{id}/entrega", requisicao.getId()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(requisicao.getId()))
                .andExpect(jsonPath("$.status").value("ENTREGUE"))
                .andExpect(jsonPath("$.itens[0].bolsasAlocadas[0].status").value("UTILIZADA"));

        assertEquals(StatusRequisicao.ENTREGUE,
                requisicaoRepository.findById(requisicao.getId()).orElseThrow().getStatus());
        assertEquals(StatusBolsa.UTILIZADA,
                bolsaRepository.findById(bolsa.getId()).orElseThrow().getStatus());
    }

    @Test
    @DisplayName("Dada requisição PENDENTE, quando confirmar a entrega, então responde 409 e nada muda")
    void deveRecusarEntregaDeRequisicaoNaoAlocada() throws Exception {
        Requisicao requisicao = requisicaoRepository.save(
                novaRequisicao(StatusRequisicao.PENDENTE, List.of()));

        mockMvc.perform(patch("/api/v1/requisicoes/{id}/entrega", requisicao.getId()))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.erro").value("TransicaoStatusInvalidaException"));

        assertEquals(StatusRequisicao.PENDENTE,
                requisicaoRepository.findById(requisicao.getId()).orElseThrow().getStatus());
    }

    @Test
    @DisplayName("Dada requisição já ENTREGUE, quando confirmar de novo, então responde 409")
    void deveRecusarSegundaConfirmacaoDeEntrega() throws Exception {
        Bolsa bolsa = bolsaRepository.save(novaBolsa(StatusBolsa.UTILIZADA));
        Requisicao requisicao = requisicaoRepository.save(
                novaRequisicao(StatusRequisicao.ENTREGUE, List.of(bolsa)));

        mockMvc.perform(patch("/api/v1/requisicoes/{id}/entrega", requisicao.getId()))
                .andExpect(status().isConflict());
    }

    @Test
    @DisplayName("Dada requisição inexistente, quando confirmar a entrega, então responde 404")
    void deveResponder404ParaRequisicaoInexistente() throws Exception {
        mockMvc.perform(patch("/api/v1/requisicoes/{id}/entrega", 999_999L))
                .andExpect(status().isNotFound());
    }

    private Requisicao novaRequisicao(StatusRequisicao status, List<Bolsa> bolsas) {
        Hospital hospital = new Hospital();
        hospital.setNome("Hospital Entrega");
        hospital.setCnpj("11222333000181");
        hospital.setCodigoNo("N5");
        hospital = hospitalRepository.save(hospital);

        Requisicao requisicao = new Requisicao();
        requisicao.setHospitalSolicitante(hospital);
        requisicao.setPrioridade(Prioridade.NORMAL);
        requisicao.setStatus(status);

        ItemRequisicao item = new ItemRequisicao();
        item.setRequisicao(requisicao);
        item.setHemoComponente(HemoComponente.HEMACIAS);
        item.setTipoSanguineo(TipoSanguineo.A_POS);
        item.setQuantidade(1);
        item.getBolsasAlocadas().addAll(referenciasDeBolsa.de(bolsas));
        requisicao.getItens().add(item);
        return requisicao;
    }

    private Bolsa novaBolsa(StatusBolsa status) {
        return Bolsa.builder()
                .hemoComponente(HemoComponente.HEMACIAS)
                .tipoSanguineo(TipoSanguineo.A_POS)
                .dataColeta(LocalDate.now().minusDays(10))
                .dataValidade(LocalDate.now().plusDays(5))
                .status(status)
                .build();
    }
}
