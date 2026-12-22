package br.ufsm.triagem.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;

@Schema(description = "Inscrição de um candidato em uma vaga")
public record CandidaturaRequest(
        @NotNull @Schema(example = "1") Long candidatoId,
        @NotNull @Schema(example = "1") Long vagaId) {
}
