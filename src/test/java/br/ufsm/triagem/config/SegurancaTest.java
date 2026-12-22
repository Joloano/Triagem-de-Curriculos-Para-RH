package br.ufsm.triagem.config;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.context.runner.ApplicationContextRunner;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.test.web.servlet.MockMvc;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.httpBasic;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class SegurancaTest {

    @Autowired
    private MockMvc mvc;

    @ParameterizedTest
    @ValueSource(strings = {"/api/vagas", "/api/candidatos", "/api/candidaturas", "/api/vagas/1/ranking"})
    void exigeLogin(String rota) throws Exception {
        mvc.perform(get(rota)).andExpect(status().isUnauthorized())
                .andExpect(header().doesNotExist("WWW-Authenticate"))
                .andExpect(jsonPath("$.status").value(401));
        mvc.perform(get(rota).with(httpBasic("rh-teste", "errada"))).andExpect(status().isUnauthorized());
    }

    @Test
    void aceitaOLoginDoRh() throws Exception {
        mvc.perform(get("/api/vagas").with(httpBasic("rh-teste", "senha-de-teste"))).andExpect(status().isOk());
    }

    @ParameterizedTest
    @ValueSource(strings = {"/v3/api-docs", "/swagger-ui/index.html", "/actuator/health"})
    void deixaDocumentacaoESaudePublicas(String rota) throws Exception {
        mvc.perform(get(rota)).andExpect(status().isOk());
    }

    @Test
    void naoSobeSemSenha() {
        new ApplicationContextRunner().withUserConfiguration(SoCredenciais.class)
                .withPropertyValues("triagem.seguranca.usuario=rh", "triagem.seguranca.senha=")
                .run(contexto -> assertThat(contexto).hasFailed());
    }

    @EnableConfigurationProperties(CredenciaisRh.class)
    static class SoCredenciais {
    }
}
