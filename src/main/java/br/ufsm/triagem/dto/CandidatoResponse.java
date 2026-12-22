package br.ufsm.triagem.dto;

import br.ufsm.triagem.enums.Escolaridade;
import br.ufsm.triagem.model.Candidato;

import java.math.BigDecimal;
import java.time.LocalDate;

public record CandidatoResponse(
        Long id,
        String nome,
        String email,
        String cpf,
        String telefone,
        LocalDate dataNascimento,
        Escolaridade escolaridade,
        Integer anosExperiencia,
        BigDecimal pretensaoSalarial,
        String resumo) {

    public static CandidatoResponse de(Candidato candidato) {
        return new CandidatoResponse(candidato.getId(), candidato.getNome(), candidato.getEmail(),
                candidato.getCpf(), candidato.getTelefone(), candidato.getDataNascimento(),
                candidato.getEscolaridade(), candidato.getAnosExperiencia(), candidato.getPretensaoSalarial(),
                candidato.getResumo());
    }
}
