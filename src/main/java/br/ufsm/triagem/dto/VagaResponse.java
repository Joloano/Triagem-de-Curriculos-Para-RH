package br.ufsm.triagem.dto;

import br.ufsm.triagem.enums.Escolaridade;
import br.ufsm.triagem.enums.NivelVaga;
import br.ufsm.triagem.model.Vaga;

import java.math.BigDecimal;
import java.time.LocalDate;

public record VagaResponse(
        Long id,
        String codigo,
        String titulo,
        String descricao,
        String area,
        NivelVaga nivel,
        BigDecimal salario,
        Integer experienciaMinima,
        Escolaridade escolaridadeMinima,
        LocalDate dataLimite,
        Boolean aberta) {

    public static VagaResponse de(Vaga vaga) {
        return new VagaResponse(vaga.getId(), vaga.getCodigo(), vaga.getTitulo(), vaga.getDescricao(),
                vaga.getArea(), vaga.getNivel(), vaga.getSalario(), vaga.getExperienciaMinima(),
                vaga.getEscolaridadeMinima(), vaga.getDataLimite(), vaga.getAberta());
    }
}
