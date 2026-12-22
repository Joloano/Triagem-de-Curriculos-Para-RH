package br.ufsm.triagem.controller;

import br.ufsm.triagem.repository.CandidatoRepository;
import br.ufsm.triagem.repository.CandidaturaRepository;
import br.ufsm.triagem.repository.VagaRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

/** Base dos testes da API. O @Transactional desfaz tudo ao fim de cada teste. */
@SpringBootTest
@AutoConfigureMockMvc
@Transactional
@WithMockUser
abstract class ApiTest {

    @Autowired
    protected MockMvc mvc;
    @Autowired
    protected VagaRepository vagas;
    @Autowired
    protected CandidatoRepository candidatos;
    @Autowired
    protected CandidaturaRepository candidaturas;
}
