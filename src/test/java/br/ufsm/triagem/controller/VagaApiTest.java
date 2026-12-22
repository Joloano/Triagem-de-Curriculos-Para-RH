package br.ufsm.triagem.controller;

import br.ufsm.triagem.Dados;
import br.ufsm.triagem.enums.EtapaCandidatura;
import br.ufsm.triagem.model.Candidatura;
import br.ufsm.triagem.model.Vaga;
import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;

import java.time.LocalDate;

import static org.hamcrest.Matchers.hasItems;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

class VagaApiTest extends ApiTest {

    private static final String JSON = """
            {"codigo":"%s","titulo":"Dev Java","descricao":"APIs","area":"Area Teste","nivel":"JUNIOR",
             "salario":3000.00,"experienciaMinima":1,"escolaridadeMinima":"TECNICO"}""";

    @Test
    void cadastraVagaAberta() throws Exception {
        mvc.perform(post("/api/vagas").contentType(MediaType.APPLICATION_JSON).content(JSON.formatted("t-001")))
                .andExpect(status().isCreated())
                .andExpect(header().exists("Location"))
                .andExpect(jsonPath("$.codigo").value("T-001"))
                .andExpect(jsonPath("$.aberta").value(true));
    }

    @Test
    void informaOsCamposInvalidos() throws Exception {
        mvc.perform(post("/api/vagas").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"codigo\":\"\",\"salario\":-1}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.campos[*].campo", hasItems("codigo", "salario", "titulo", "nivel")));
    }

    @Test
    void recusaValorForaDoEnum() throws Exception {
        mvc.perform(post("/api/vagas").contentType(MediaType.APPLICATION_JSON)
                        .content(JSON.formatted("T-001").replace("JUNIOR", "MESTRE")))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.detail").exists());
    }

    @Test
    void recusaCodigoRepetido() throws Exception {
        vagas.save(Dados.vaga("T-001"));

        mvc.perform(post("/api/vagas").contentType(MediaType.APPLICATION_JSON).content(JSON.formatted("t-001")))
                .andExpect(status().isConflict());
    }

    @Test
    void atualizaMantendoOProprioCodigo() throws Exception {
        Vaga vaga = vagas.save(Dados.vaga("T-001"));

        mvc.perform(put("/api/vagas/" + vaga.getId())
                        .contentType(MediaType.APPLICATION_JSON).content(JSON.formatted("T-001")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.titulo").value("Dev Java"));
    }

    @Test
    void filtraPorAreaENivel() throws Exception {
        vagas.save(Dados.vaga("T-001"));
        Vaga outra = Dados.vaga("T-002");
        outra.setArea("Area Teste");
        vagas.save(outra);

        mvc.perform(get("/api/vagas").param("area", "area teste").param("nivel", "PLENO"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalItens").value(1))
                .andExpect(jsonPath("$.itens[0].codigo").value("T-002"));
    }

    @Test
    void recusaOrdenacaoPorCampoInexistente() throws Exception {
        mvc.perform(get("/api/vagas").param("sort", "naoExiste")).andExpect(status().isBadRequest());
    }

    @Test
    void encerraEReabre() throws Exception {
        Vaga vaga = vagas.save(Dados.vaga("T-001"));

        mvc.perform(patch("/api/vagas/" + vaga.getId() + "/encerrar"))
                .andExpect(jsonPath("$.aberta").value(false));
        mvc.perform(patch("/api/vagas/" + vaga.getId() + "/reabrir"))
                .andExpect(jsonPath("$.aberta").value(true));
    }

    @Test
    void retorna404ParaVagaInexistente() throws Exception {
        mvc.perform(get("/api/vagas/0")).andExpect(status().isNotFound());
    }

    @Test
    void excluiSomenteVagaSemCandidaturas() throws Exception {
        Vaga livre = vagas.save(Dados.vaga("T-001"));
        Vaga comCandidatura = vagas.save(Dados.vaga("T-002"));
        Candidatura candidatura = new Candidatura();
        candidatura.setVaga(comCandidatura);
        candidatura.setCandidato(candidatos.save(Dados.candidato(Dados.CPF, "vaga@teste.com")));
        candidatura.setDataInscricao(LocalDate.now());
        candidatura.setEtapa(EtapaCandidatura.RECEBIDA);
        candidaturas.save(candidatura);

        mvc.perform(delete("/api/vagas/" + livre.getId())).andExpect(status().isNoContent());
        mvc.perform(delete("/api/vagas/" + comCandidatura.getId())).andExpect(status().isConflict());
        mvc.perform(delete("/api/candidatos/" + candidatura.getCandidato().getId())).andExpect(status().isConflict());
    }

    @Test
    void geraADocumentacao() throws Exception {
        mvc.perform(get("/v3/api-docs"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.paths['/api/vagas']").exists());
    }
}
