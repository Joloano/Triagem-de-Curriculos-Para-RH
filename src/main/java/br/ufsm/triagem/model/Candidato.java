package br.ufsm.triagem.model;

import br.ufsm.triagem.enums.Escolaridade;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Past;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDate;

@Entity
@Table(name = "candidato")
@Getter
@Setter
@Schema(description = "Pessoa que se candidata às vagas")
public class Candidato {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank
    @Size(max = 80)
    @Column(name = "nome", nullable = false, length = 80)
    private String nome;

    @NotBlank
    @Email
    @Size(max = 80)
    @Column(name = "email", nullable = false, unique = true, length = 80)
    private String email;

    @NotBlank
    @Size(max = 14)
    @Column(name = "cpf", nullable = false, unique = true, length = 14)
    @Schema(description = "CPF no formato 000.000.000-00")
    private String cpf;

    @NotBlank
    @Size(max = 20)
    @Column(name = "telefone", nullable = false, length = 20)
    private String telefone;

    @NotNull
    @Past
    @Column(name = "data_nascimento", nullable = false)
    private LocalDate dataNascimento;

    @NotNull
    @Enumerated(EnumType.STRING)
    @Column(name = "escolaridade", nullable = false, length = 30)
    private Escolaridade escolaridade;

    @NotNull
    @Min(0)
    @Column(name = "anos_experiencia", nullable = false)
    private Integer anosExperiencia;

    @NotNull
    @Positive
    @Column(name = "pretensao_salarial", nullable = false, precision = 10, scale = 2)
    private BigDecimal pretensaoSalarial;

    @NotBlank
    @Size(max = 2000)
    @Column(name = "resumo", nullable = false, length = 2000)
    @Schema(description = "Resumo profissional do currículo")
    private String resumo;
}
