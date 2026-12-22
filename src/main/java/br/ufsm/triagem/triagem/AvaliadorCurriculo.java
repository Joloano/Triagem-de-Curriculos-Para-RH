package br.ufsm.triagem.triagem;

import br.ufsm.triagem.model.Vaga;

/** Compara um perfil com a vaga. Apenas recomenda: quem aprova ou reprova é o RH. */
public interface AvaliadorCurriculo {

    Avaliacao avaliar(Vaga vaga, PerfilProfissional perfil);
}
