package br.ufsm.triagem.controller;

import br.ufsm.triagem.dto.PaginaResponse;
import br.ufsm.triagem.dto.VagaRequest;
import br.ufsm.triagem.dto.VagaResponse;
import br.ufsm.triagem.enums.NivelVaga;
import br.ufsm.triagem.service.VagaService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springdoc.core.annotations.ParameterObject;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.net.URI;

@RestController
@RequestMapping("/api/vagas")
@RequiredArgsConstructor
@Tag(name = "Vagas")
public class VagaController {

    private final VagaService service;

    @PostMapping
    @Operation(summary = "Cadastra uma vaga, que nasce aberta")
    public ResponseEntity<VagaResponse> cadastrar(@RequestBody @Valid VagaRequest dados) {
        VagaResponse vaga = service.cadastrar(dados);
        return ResponseEntity.created(URI.create("/api/vagas/" + vaga.id())).body(vaga);
    }

    @GetMapping
    @Operation(summary = "Lista as vagas, com filtros opcionais")
    public PaginaResponse<VagaResponse> listar(@RequestParam(required = false) String area,
                                               @RequestParam(required = false) NivelVaga nivel,
                                               @RequestParam(required = false) Boolean aberta,
                                               @ParameterObject @PageableDefault(size = 20, sort = "id") Pageable pagina) {
        return service.listar(area, nivel, aberta, pagina);
    }

    @GetMapping("/{id}")
    @Operation(summary = "Busca uma vaga")
    public VagaResponse buscar(@PathVariable Long id) {
        return service.buscar(id);
    }

    @PutMapping("/{id}")
    @Operation(summary = "Atualiza os dados de uma vaga")
    public VagaResponse atualizar(@PathVariable Long id, @RequestBody @Valid VagaRequest dados) {
        return service.atualizar(id, dados);
    }

    @PatchMapping("/{id}/encerrar")
    @Operation(summary = "Encerra a vaga para novas inscrições")
    public VagaResponse encerrar(@PathVariable Long id) {
        return service.definirAberta(id, false);
    }

    @PatchMapping("/{id}/reabrir")
    @Operation(summary = "Reabre uma vaga encerrada")
    public VagaResponse reabrir(@PathVariable Long id) {
        return service.definirAberta(id, true);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Operation(summary = "Exclui uma vaga sem candidaturas")
    public void excluir(@PathVariable Long id) {
        service.excluir(id);
    }
}
