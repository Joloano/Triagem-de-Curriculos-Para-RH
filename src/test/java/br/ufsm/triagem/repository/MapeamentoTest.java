package br.ufsm.triagem.repository;

import br.ufsm.triagem.Dados;
import br.ufsm.triagem.enums.EtapaCandidatura;
import br.ufsm.triagem.model.Candidato;
import br.ufsm.triagem.model.Candidatura;
import br.ufsm.triagem.model.Vaga;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.jdbc.AutoConfigureTestDatabase;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.boot.test.autoconfigure.orm.jpa.TestEntityManager;
import org.springframework.dao.DataIntegrityViolationException;

import java.time.LocalDate;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

/** Usa o PostgreSQL de verdade, com as tabelas criadas pelo Flyway. */
@DataJpaTest
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
class MapeamentoTest {

    @Autowired
    private TestEntityManager em;
    @Autowired
    private CandidaturaRepository candidaturas;

    @Test
    void gravaELeCandidaturaComVagaECandidato() {
        Candidatura salva = candidaturas.saveAndFlush(nova(
                em.persist(Dados.candidato(Dados.CPF, "mapa@teste.com")), em.persist(Dados.vaga("T-MAPA"))));
        em.clear();

        Candidatura lida = candidaturas.findById(salva.getId()).orElseThrow();

        assertThat(lida.getVaga().getCodigo()).isEqualTo("T-MAPA");
        assertThat(lida.getCandidato().getAnosExperiencia()).isEqualTo(4);
        assertThat(lida.getEtapa()).isEqualTo(EtapaCandidatura.RECEBIDA);
        assertThat(lida.getPontuacao()).isNull();
    }

    @Test
    void bancoImpedeCandidaturaRepetida() {
        Candidato candidato = em.persist(Dados.candidato(Dados.CPF, "mapa@teste.com"));
        Vaga vaga = em.persist(Dados.vaga("T-MAPA"));
        candidaturas.saveAndFlush(nova(candidato, vaga));

        assertThatThrownBy(() -> candidaturas.saveAndFlush(nova(candidato, vaga)))
                .isInstanceOf(DataIntegrityViolationException.class);
    }

    private Candidatura nova(Candidato candidato, Vaga vaga) {
        Candidatura candidatura = new Candidatura();
        candidatura.setCandidato(candidato);
        candidatura.setVaga(vaga);
        candidatura.setDataInscricao(LocalDate.now());
        candidatura.setEtapa(EtapaCandidatura.RECEBIDA);
        return candidatura;
    }
}
