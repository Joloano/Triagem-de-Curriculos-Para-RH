package br.ufsm.triagem.controller;

import br.ufsm.triagem.Dados;
import br.ufsm.triagem.enums.EtapaCandidatura;
import br.ufsm.triagem.model.Candidato;
import br.ufsm.triagem.model.Candidatura;
import br.ufsm.triagem.model.Vaga;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

class TriagemApiTest extends ApiTest {

    private Vaga vaga;

    @BeforeEach
    void preparar() {
        vaga = vagas.save(Dados.vaga("T-001"));
    }

    @Test
    void triaAsRecebidasEOrdenaORanking() throws Exception {
        inscrever(Dados.CPF, "menor@teste.com", 0, EtapaCandidatura.RECEBIDA);
        inscrever(Dados.OUTRO_CPF, "maior@teste.com", 4, EtapaCandidatura.RECEBIDA);

        mvc.perform(post("/api/vagas/" + vaga.getId() + "/triagem"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(2))
                .andExpect(jsonPath("$[0].etapa").value("EM_ANALISE"))
                .andExpect(jsonPath("$[0].dataTriagem").isNotEmpty());

        mvc.perform(get("/api/vagas/" + vaga.getId() + "/ranking"))
                .andExpect(jsonPath("$[0].pontuacao").value(100))
                .andExpect(jsonPath("$[1].pontuacao").value(60));
    }

    @Test
    void naoMudaAEtapaDeQuemJaAvancou() throws Exception {
        Candidatura candidatura = inscrever(Dados.CPF, "a@teste.com", 4, EtapaCandidatura.ENTREVISTA);

        mvc.perform(post("/api/candidaturas/" + candidatura.getId() + "/triagem"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.pontuacao").value(100))
                .andExpect(jsonPath("$.etapa").value("ENTREVISTA"));
    }

    @Test
    void recusaCandidaturaEmEtapaFinal() throws Exception {
        Candidatura candidatura = inscrever(Dados.CPF, "a@teste.com", 4, EtapaCandidatura.REPROVADA);

        mvc.perform(post("/api/candidaturas/" + candidatura.getId() + "/triagem"))
                .andExpect(status().isConflict());
    }

    @Test
    void rankingDeVagaInexistenteRetorna404() throws Exception {
        mvc.perform(get("/api/vagas/0/ranking")).andExpect(status().isNotFound());
    }

    private Candidatura inscrever(String cpf, String email, int anos, EtapaCandidatura etapa) {
        Candidato candidato = Dados.candidato(cpf, email);
        candidato.setAnosExperiencia(anos);
        Candidatura candidatura = new Candidatura();
        candidatura.setVaga(vaga);
        candidatura.setCandidato(candidatos.save(candidato));
        candidatura.setDataInscricao(LocalDate.now());
        candidatura.setEtapa(etapa);
        return candidaturas.save(candidatura);
    }
}
