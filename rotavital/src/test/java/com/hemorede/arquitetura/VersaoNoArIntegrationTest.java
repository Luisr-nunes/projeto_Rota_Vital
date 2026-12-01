package com.hemorede.arquitetura;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * O que o teste de fumaça da esteira (.github/workflows/fumaca.yml) confere em produção: a versão no ar
 * aparece em /actuator/info sem login, a saúde em /actuator/health e a API continua protegida.
 */
// O application.yml de src/test/resources substitui o principal nos testes; por isso as linhas de
// management e info abaixo repetem o que application.yml e application-prod.yml configuram.
@SpringBootTest(properties = {
        "spring.datasource.url=jdbc:h2:mem:versao_no_ar;DB_CLOSE_DELAY=-1",
        "hemorede.seed.enabled=false",
        "management.endpoints.web.exposure.include=health,info",
        "management.info.env.enabled=true",
        "info.app.name=hemorede",
        "info.app.versao=commit-de-teste"
})
@AutoConfigureMockMvc
@DisplayName("Fumaça: versão no ar, saúde e API protegida")
class VersaoNoArIntegrationTest {

    @Autowired
    private MockMvc mvc;

    @Test
    @DisplayName("/actuator/info é público e traz o commit da versão")
    void infoPublicoComVersao() throws Exception {
        mvc.perform(get("/actuator/info"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.app.versao").value("commit-de-teste"))
                .andExpect(jsonPath("$.app.name").value("hemorede"));
    }

    @Test
    @DisplayName("/actuator/health responde UP sem login")
    void healthPublico() throws Exception {
        mvc.perform(get("/actuator/health"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("UP"));
    }

    @Test
    @DisplayName("A API continua exigindo login")
    void apiProtegida() throws Exception {
        mvc.perform(get("/api/v1/requisicoes")).andExpect(status().isUnauthorized());
    }
}
