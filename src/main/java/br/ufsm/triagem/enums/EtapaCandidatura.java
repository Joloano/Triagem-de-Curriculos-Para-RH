package br.ufsm.triagem.enums;

import java.util.Set;

public enum EtapaCandidatura {
    RECEBIDA,
    EM_ANALISE,
    ENTREVISTA,
    APROVADA,
    REPROVADA;

    /** Etapas para onde a candidatura pode ir a partir desta. */
    public Set<EtapaCandidatura> proximas() {
        return switch (this) {
            case RECEBIDA -> Set.of(EM_ANALISE, REPROVADA);
            case EM_ANALISE -> Set.of(ENTREVISTA, REPROVADA);
            case ENTREVISTA -> Set.of(APROVADA, REPROVADA);
            case APROVADA, REPROVADA -> Set.of();
        };
    }

    public boolean podeIrPara(EtapaCandidatura destino) {
        return proximas().contains(destino);
    }

    public boolean ehFinal() {
        return proximas().isEmpty();
    }
}
