package br.ufsm.triagem.triagem;

import br.ufsm.triagem.enums.Escolaridade;
import br.ufsm.triagem.model.Candidato;

import java.math.BigDecimal;

/**
 * Tudo o que o avaliador pode ver do candidato. Nome, idade, CPF e contato ficam de fora
 * de propósito, para não influenciarem a nota.
 */
public record PerfilProfissional(
        Escolaridade escolaridade, int anosExperiencia, BigDecimal pretensaoSalarial, String resumo) {

    public static PerfilProfissional de(Candidato candidato) {
        return new PerfilProfissional(candidato.getEscolaridade(), candidato.getAnosExperiencia(),
                candidato.getPretensaoSalarial(), candidato.getResumo());
    }
}
