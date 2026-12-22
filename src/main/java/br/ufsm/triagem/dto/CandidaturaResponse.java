package br.ufsm.triagem.dto;

import br.ufsm.triagem.enums.EtapaCandidatura;
import br.ufsm.triagem.model.Candidatura;

import java.time.LocalDate;
import java.time.LocalDateTime;

public record CandidaturaResponse(
        Long id,
        Long candidatoId,
        String candidatoNome,
        Long vagaId,
        String vagaCodigo,
        LocalDate dataInscricao,
        EtapaCandidatura etapa,
        Integer pontuacao,
        String parecer,
        LocalDateTime dataTriagem) {

    public static CandidaturaResponse de(Candidatura c) {
        return new CandidaturaResponse(c.getId(), c.getCandidato().getId(), c.getCandidato().getNome(),
                c.getVaga().getId(), c.getVaga().getCodigo(), c.getDataInscricao(), c.getEtapa(),
                c.getPontuacao(), c.getParecer(), c.getDataTriagem());
    }
}
