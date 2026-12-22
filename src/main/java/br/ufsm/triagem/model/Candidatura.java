package br.ufsm.triagem.model;

import br.ufsm.triagem.enums.EtapaCandidatura;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@Table(name = "candidatura", uniqueConstraints =
        @UniqueConstraint(name = "uk_candidatura_candidato_vaga", columnNames = {"candidato_id", "vaga_id"}))
@Getter
@Setter
@Schema(description = "Inscrição de um candidato em uma vaga")
public class Candidatura {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotNull
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "candidato_id", nullable = false)
    private Candidato candidato;

    @NotNull
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "vaga_id", nullable = false)
    private Vaga vaga;

    @NotNull
    @Column(name = "data_inscricao", nullable = false)
    private LocalDate dataInscricao;

    @NotNull
    @Enumerated(EnumType.STRING)
    @Column(name = "etapa", nullable = false, length = 30)
    private EtapaCandidatura etapa;

    @Min(0)
    @Max(100)
    @Column(name = "pontuacao")
    @Schema(description = "Aderência à vaga, de 0 a 100. Vazia até a triagem")
    private Integer pontuacao;

    @Size(max = 1000)
    @Column(name = "parecer", length = 1000)
    private String parecer;

    @Column(name = "data_triagem")
    private LocalDateTime dataTriagem;
}
