package br.ufsm.triagem.triagem;

import br.ufsm.triagem.Dados;
import br.ufsm.triagem.enums.Escolaridade;
import br.ufsm.triagem.model.Vaga;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import java.math.BigDecimal;

import static org.assertj.core.api.Assertions.assertThat;

/** A vaga dos testes pede SUPERIOR, 4 anos de experiência e paga 5000. */
class AvaliadorPorRegrasTest {

    private final AvaliadorPorRegras avaliador = new AvaliadorPorRegras();
    private final Vaga vaga = Dados.vaga("T-001");

    @ParameterizedTest(name = "{0}, {1} anos, pretensão {2} = {3}")
    @CsvSource({
            "SUPERIOR,      4,  5000.00, 100",
            "MESTRADO,      20, 1000.00, 100",
            "SUPERIOR,      3,  5000.00, 90",
            "SUPERIOR,      0,  5000.00, 60",
            "TECNICO,       4,  5000.00, 85",
            "MEDIO,         4,  5000.00, 70",
            "SUPERIOR,      4,  6250.00, 85",
            "SUPERIOR,      4,  7500.00, 70",
            "SUPERIOR,      4,  50000.00, 70",
            "MEDIO,         0,  7500.00, 0"})
    void somaOsCriterios(Escolaridade escolaridade, int anos, BigDecimal pretensao, int esperado) {
        assertThat(avaliar(escolaridade, anos, pretensao).pontuacao()).isEqualTo(esperado);
    }

    @Test
    void vagaSemExperienciaMinimaDaPontuacaoCheia() {
        vaga.setExperienciaMinima(0);
        assertThat(avaliar(Escolaridade.SUPERIOR, 0, new BigDecimal("5000")).pontuacao()).isEqualTo(100);
    }

    @Test
    void parecerExplicaCadaCriterio() {
        assertThat(avaliar(Escolaridade.TECNICO, 2, new BigDecimal("6250")).parecer())
                .contains("50/100", "Experiência 20/40", "Escolaridade 15/30", "Pretensão salarial 15/30")
                .hasSizeLessThanOrEqualTo(1000);
    }

    private Avaliacao avaliar(Escolaridade escolaridade, int anos, BigDecimal pretensao) {
        return avaliador.avaliar(vaga, new PerfilProfissional(escolaridade, anos, pretensao, "Java"));
    }
}
