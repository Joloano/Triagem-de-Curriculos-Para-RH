package br.ufsm.triagem.controller;

import br.ufsm.triagem.Dados;
import br.ufsm.triagem.model.Candidato;
import br.ufsm.triagem.model.Vaga;
import com.jayway.jsonpath.JsonPath;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.ResultActions;

import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

class CandidaturaApiTest extends ApiTest {

    /** 23h30 do dia 10 em Brasília, já dia 11 em UTC. */
    private static final Instant AGORA = Instant.parse("2026-06-11T02:30:00Z");

    @MockBean
    private Clock relogio;

    private Vaga vaga;
    private Candidato candidato;

    @BeforeEach
    void preparar() {
        when(relogio.instant()).thenReturn(AGORA);
        when(relogio.getZone()).thenReturn(ZoneId.of("America/Sao_Paulo"));
        vaga = vagas.save(Dados.vaga("T-001"));
        candidato = candidatos.save(Dados.candidato(Dados.CPF, "inscrito@teste.com"));
    }

    @Test
    void inscreveNaEtapaRecebida() throws Exception {
        inscrever().andExpect(status().isCreated())
                .andExpect(jsonPath("$.etapa").value("RECEBIDA"))
                .andExpect(jsonPath("$.dataInscricao").value("2026-06-10"))
                .andExpect(jsonPath("$.pontuacao").isEmpty());
    }

    @Test
    void recusaInscricaoRepetida() throws Exception {
        inscrever().andExpect(status().isCreated());
        inscrever().andExpect(status().isConflict());
    }

    @Test
    void recusaVagaEncerrada() throws Exception {
        vaga.setAberta(false);
        inscrever().andExpect(status().isConflict());
    }

    @Test
    void aceitaAteOFimDoDiaLimiteEmBrasilia() throws Exception {
        vaga.setDataLimite(LocalDate.of(2026, 6, 9));
        inscrever().andExpect(status().isConflict());

        vaga.setDataLimite(LocalDate.of(2026, 6, 10));
        inscrever().andExpect(status().isCreated());
    }

    @Test
    void retorna404SeVagaNaoExiste() throws Exception {
        mvc.perform(post("/api/candidaturas").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"candidatoId\":%d,\"vagaId\":0}".formatted(candidato.getId())))
                .andExpect(status().isNotFound());
    }

    @Test
    void mudaEtapaSomenteNaOrdem() throws Exception {
        int id = idDe(inscrever());

        mudarEtapa(id, "APROVADA").andExpect(status().isConflict());
        mudarEtapa(id, "EM_ANALISE").andExpect(status().isOk())
                .andExpect(jsonPath("$.etapa").value("EM_ANALISE"));
    }

    @Test
    void filtraPorVagaEEtapa() throws Exception {
        inscrever();

        listar("RECEBIDA").andExpect(jsonPath("$.totalItens").value(1))
                .andExpect(jsonPath("$.itens[0].candidatoNome").value("Pessoa Teste"));
        listar("APROVADA").andExpect(jsonPath("$.totalItens").value(0));
    }

    private ResultActions inscrever() throws Exception {
        return mvc.perform(post("/api/candidaturas").contentType(MediaType.APPLICATION_JSON)
                .content("{\"candidatoId\":%d,\"vagaId\":%d}".formatted(candidato.getId(), vaga.getId())));
    }

    private ResultActions mudarEtapa(int id, String etapa) throws Exception {
        return mvc.perform(patch("/api/candidaturas/" + id + "/etapa").contentType(MediaType.APPLICATION_JSON)
                .content("{\"etapa\":\"%s\"}".formatted(etapa)));
    }

    private ResultActions listar(String etapa) throws Exception {
        return mvc.perform(get("/api/candidaturas")
                .param("vagaId", vaga.getId().toString()).param("etapa", etapa)).andExpect(status().isOk());
    }

    private int idDe(ResultActions resultado) throws Exception {
        return JsonPath.read(resultado.andReturn().getResponse().getContentAsString(), "$.id");
    }
}
