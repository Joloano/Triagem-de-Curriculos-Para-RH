package br.ufsm.triagem.enums;

import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import java.util.Arrays;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

class EtapaCandidaturaTest {

    @ParameterizedTest
    @CsvSource({
            "RECEBIDA, EM_ANALISE REPROVADA",
            "EM_ANALISE, ENTREVISTA REPROVADA",
            "ENTREVISTA, APROVADA REPROVADA",
            "APROVADA, ''",
            "REPROVADA, ''"})
    void permiteApenasAsTransicoesPrevistas(EtapaCandidatura origem, String permitidas) {
        List<String> esperadas = Arrays.stream(permitidas.split(" ")).filter(s -> !s.isEmpty()).toList();

        for (EtapaCandidatura destino : EtapaCandidatura.values()) {
            assertThat(origem.podeIrPara(destino))
                    .as("%s -> %s", origem, destino)
                    .isEqualTo(esperadas.contains(destino.name()));
        }
        assertThat(origem.ehFinal()).isEqualTo(esperadas.isEmpty());
    }
}
