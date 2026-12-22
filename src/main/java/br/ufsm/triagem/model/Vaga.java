package br.ufsm.triagem.model;

import br.ufsm.triagem.enums.Escolaridade;
import br.ufsm.triagem.enums.NivelVaga;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDate;

@Entity
@Table(name = "vaga")
@Getter
@Setter
@Schema(description = "Vaga de emprego aberta pelo RH")
public class Vaga {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank
    @Size(max = 10)
    @Column(name = "codigo", nullable = false, unique = true, length = 10)
    @Schema(description = "Código único da vaga", example = "DEV-001")
    private String codigo;

    @NotBlank
    @Size(max = 80)
    @Column(name = "titulo", nullable = false, length = 80)
    @Schema(example = "Desenvolvedor Java")
    private String titulo;

    @NotBlank
    @Size(max = 2000)
    @Column(name = "descricao", nullable = false, length = 2000)
    private String descricao;

    @NotBlank
    @Size(max = 50)
    @Column(name = "area", nullable = false, length = 50)
    @Schema(example = "Tecnologia")
    private String area;

    @NotNull
    @Enumerated(EnumType.STRING)
    @Column(name = "nivel", nullable = false, length = 30)
    private NivelVaga nivel;

    @NotNull
    @Positive
    @Column(name = "salario", nullable = false, precision = 10, scale = 2)
    @Schema(example = "5000.00")
    private BigDecimal salario;

    @NotNull
    @Min(0)
    @Column(name = "experiencia_minima", nullable = false)
    @Schema(description = "Anos mínimos de experiência", example = "2")
    private Integer experienciaMinima;

    @NotNull
    @Enumerated(EnumType.STRING)
    @Column(name = "escolaridade_minima", nullable = false, length = 30)
    private Escolaridade escolaridadeMinima;

    @Column(name = "data_limite")
    @Schema(description = "Último dia para inscrição (opcional)")
    private LocalDate dataLimite;

    @NotNull
    @Column(name = "aberta", nullable = false)
    private Boolean aberta;
}
