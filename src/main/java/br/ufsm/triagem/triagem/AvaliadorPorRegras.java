package br.ufsm.triagem.triagem;

import br.ufsm.triagem.enums.Escolaridade;
import br.ufsm.triagem.model.Vaga;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;

@Component
public class AvaliadorPorRegras implements AvaliadorCurriculo {

    static final int PESO_EXPERIENCIA = 40;
    static final int PESO_ESCOLARIDADE = 30;
    static final int PESO_PRETENSAO = 30;

    /** Pretensão 50% acima do salário já zera o critério. */
    private static final double EXCESSO_MAXIMO = 0.5;

    @Override
    public Avaliacao avaliar(Vaga vaga, PerfilProfissional perfil) {
        int experiencia = pontuarExperiencia(vaga.getExperienciaMinima(), perfil.anosExperiencia());
        int escolaridade = pontuarEscolaridade(vaga.getEscolaridadeMinima(), perfil.escolaridade());
        int pretensao = pontuarPretensao(vaga.getSalario(), perfil.pretensaoSalarial());
        int total = experiencia + escolaridade + pretensao;

        String parecer = """
                Triagem por regras: %d/100. \
                Experiência %d/%d (tem %d ano(s), a vaga pede %d). \
                Escolaridade %d/%d (tem %s, a vaga pede %s). \
                Pretensão salarial %d/%d (%s).""".formatted(total,
                experiencia, PESO_EXPERIENCIA, perfil.anosExperiencia(), vaga.getExperienciaMinima(),
                escolaridade, PESO_ESCOLARIDADE, perfil.escolaridade(), vaga.getEscolaridadeMinima(),
                pretensao, PESO_PRETENSAO, perfil.pretensaoSalarial().compareTo(vaga.getSalario()) <= 0
                        ? "dentro do salário da vaga" : "acima do salário da vaga");
        return new Avaliacao(total, parecer);
    }

    private int pontuarExperiencia(int minima, int anos) {
        if (anos >= minima) {
            return PESO_EXPERIENCIA;
        }
        return (int) Math.round(PESO_EXPERIENCIA * (double) anos / minima);
    }

    // Conta com a ordem do enum, que vai da menor para a maior escolaridade.
    private int pontuarEscolaridade(Escolaridade minima, Escolaridade escolaridade) {
        int niveisAbaixo = minima.ordinal() - escolaridade.ordinal();
        if (niveisAbaixo <= 0) {
            return PESO_ESCOLARIDADE;
        }
        return niveisAbaixo == 1 ? PESO_ESCOLARIDADE / 2 : 0;
    }

    private int pontuarPretensao(BigDecimal salario, BigDecimal pretensao) {
        double excesso = pretensao.doubleValue() / salario.doubleValue() - 1;
        if (excesso <= 0) {
            return PESO_PRETENSAO;
        }
        return (int) Math.round(PESO_PRETENSAO * Math.max(0, 1 - excesso / EXCESSO_MAXIMO));
    }
}
