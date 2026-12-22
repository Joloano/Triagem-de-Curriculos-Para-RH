package br.ufsm.triagem.controller;

import br.ufsm.triagem.dto.CandidaturaRequest;
import br.ufsm.triagem.dto.CandidaturaResponse;
import br.ufsm.triagem.dto.EtapaRequest;
import br.ufsm.triagem.dto.PaginaResponse;
import br.ufsm.triagem.enums.EtapaCandidatura;
import br.ufsm.triagem.service.CandidaturaService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springdoc.core.annotations.ParameterObject;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.net.URI;

@RestController
@RequestMapping("/api/candidaturas")
@RequiredArgsConstructor
@Tag(name = "Candidaturas")
public class CandidaturaController {

    private final CandidaturaService service;

    @PostMapping
    @Operation(summary = "Inscreve um candidato em uma vaga aberta")
    public ResponseEntity<CandidaturaResponse> inscrever(@RequestBody @Valid CandidaturaRequest dados) {
        CandidaturaResponse candidatura = service.inscrever(dados);
        return ResponseEntity.created(URI.create("/api/candidaturas/" + candidatura.id())).body(candidatura);
    }

    @GetMapping
    @Operation(summary = "Lista as candidaturas, com filtros opcionais")
    public PaginaResponse<CandidaturaResponse> listar(
            @RequestParam(required = false) Long vagaId,
            @RequestParam(required = false) Long candidatoId,
            @RequestParam(required = false) EtapaCandidatura etapa,
            @ParameterObject @PageableDefault(size = 20, sort = "id") Pageable pagina) {
        return service.listar(vagaId, candidatoId, etapa, pagina);
    }

    @GetMapping("/{id}")
    @Operation(summary = "Busca uma candidatura")
    public CandidaturaResponse buscar(@PathVariable Long id) {
        return service.buscar(id);
    }

    @PatchMapping("/{id}/etapa")
    @Operation(summary = "Muda a etapa no processo seletivo")
    public CandidaturaResponse mudarEtapa(@PathVariable Long id, @RequestBody @Valid EtapaRequest dados) {
        return service.mudarEtapa(id, dados.etapa());
    }
}
