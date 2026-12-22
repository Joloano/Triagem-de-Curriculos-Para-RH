package br.ufsm.triagem.dto;

import br.ufsm.triagem.enums.EtapaCandidatura;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;

public record EtapaRequest(@NotNull @Schema(example = "ENTREVISTA") EtapaCandidatura etapa) {
}
