package br.ufsm.triagem.controller;

import br.ufsm.triagem.Dados;
import br.ufsm.triagem.model.Candidato;
import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.ResultActions;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

class CandidatoApiTest extends ApiTest {

    private static final String JSON = """
            {"nome":"Pessoa Teste","email":"%s","cpf":"%s","telefone":"(55) 90000-0000",
             "dataNascimento":"1995-05-20","escolaridade":"SUPERIOR","anosExperiencia":3,
             "pretensaoSalarial":4000.00,"resumo":"Java"}""";

    @Test
    void padronizaCpfEEmail() throws Exception {
        cadastrar("Pessoa@Teste.com", "52998224725")
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.cpf").value(Dados.CPF))
                .andExpect(jsonPath("$.email").value("pessoa@teste.com"));
    }

    @Test
    void recusaCpfInvalido() throws Exception {
        cadastrar("pessoa@teste.com", "529.982.247-26")
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.campos[0].campo").value("cpf"));
    }

    @Test
    void recusaCpfOuEmailRepetidoMesmoComOutroFormato() throws Exception {
        candidatos.save(Dados.candidato(Dados.CPF, "pessoa@teste.com"));

        cadastrar("outra@teste.com", "52998224725").andExpect(status().isConflict());
        cadastrar("PESSOA@teste.com", Dados.OUTRO_CPF).andExpect(status().isConflict());
    }

    @Test
    void atualizaBuscaEExclui() throws Exception {
        Candidato candidato = candidatos.save(Dados.candidato(Dados.CPF, "pessoa@teste.com"));
        String url = "/api/candidatos/" + candidato.getId();

        mvc.perform(put(url).contentType(MediaType.APPLICATION_JSON)
                .content(JSON.formatted("nova@teste.com", Dados.CPF))).andExpect(status().isOk());
        mvc.perform(get(url)).andExpect(jsonPath("$.email").value("nova@teste.com"));
        mvc.perform(delete(url)).andExpect(status().isNoContent());
        mvc.perform(get(url)).andExpect(status().isNotFound());
    }

    private ResultActions cadastrar(String email, String cpf) throws Exception {
        return mvc.perform(post("/api/candidatos").contentType(MediaType.APPLICATION_JSON)
                .content(JSON.formatted(email, cpf)));
    }
}
