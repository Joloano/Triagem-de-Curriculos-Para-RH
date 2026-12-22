package br.ufsm.triagem.dto;

import br.ufsm.triagem.enums.Escolaridade;
import br.ufsm.triagem.enums.NivelVaga;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;
import java.time.LocalDate;

@Schema(description = "Dados para cadastrar ou atualizar uma vaga")
public record VagaRequest(
        @NotBlank @Size(max = 10) @Schema(example = "DEV-001") String codigo,
        @NotBlank @Size(max = 80) @Schema(example = "Desenvolvedor Java") String titulo,
        @NotBlank @Size(max = 2000) @Schema(example = "Desenvolvimento de APIs com Spring Boot") String descricao,
        @NotBlank @Size(max = 50) @Schema(example = "Tecnologia") String area,
        @NotNull @Schema(example = "PLENO") NivelVaga nivel,
        @NotNull @Positive @Digits(integer = 8, fraction = 2) @Schema(example = "5000.00") BigDecimal salario,
        @NotNull @Min(0) @Schema(example = "2") Integer experienciaMinima,
        @NotNull @Schema(example = "SUPERIOR") Escolaridade escolaridadeMinima,
        @Schema(description = "Último dia para inscrição (opcional)", example = "2030-12-31") LocalDate dataLimite) {
}
