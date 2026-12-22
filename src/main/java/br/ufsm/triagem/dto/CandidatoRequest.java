package br.ufsm.triagem.dto;

import br.ufsm.triagem.enums.Escolaridade;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Past;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;
import org.hibernate.validator.constraints.br.CPF;

import java.math.BigDecimal;
import java.time.LocalDate;

@Schema(description = "Dados para cadastrar ou atualizar um candidato")
public record CandidatoRequest(
        @NotBlank @Size(max = 80) @Schema(example = "Pessoa Exemplo") String nome,
        @NotBlank @Email @Size(max = 80) @Schema(example = "pessoa@example.com") String email,
        @NotBlank @CPF(message = "CPF inválido")
        @Schema(description = "Com ou sem pontuação", example = "529.982.247-25") String cpf,
        @NotBlank @Size(max = 20) @Schema(example = "(55) 90000-0000") String telefone,
        @NotNull @Past @Schema(example = "1995-05-20") LocalDate dataNascimento,
        @NotNull @Schema(example = "SUPERIOR") Escolaridade escolaridade,
        @NotNull @Min(0) @Schema(example = "3") Integer anosExperiencia,
        @NotNull @Positive @Digits(integer = 8, fraction = 2) @Schema(example = "4800.00") BigDecimal pretensaoSalarial,
        @NotBlank @Size(max = 2000) @Schema(example = "Experiência com Java e PostgreSQL") String resumo) {
}
