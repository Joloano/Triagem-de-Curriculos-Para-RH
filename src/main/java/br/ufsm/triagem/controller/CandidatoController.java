package br.ufsm.triagem.controller;

import br.ufsm.triagem.dto.CandidatoRequest;
import br.ufsm.triagem.dto.CandidatoResponse;
import br.ufsm.triagem.dto.PaginaResponse;
import br.ufsm.triagem.service.CandidatoService;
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
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.net.URI;

@RestController
@RequestMapping("/api/candidatos")
@RequiredArgsConstructor
@Tag(name = "Candidatos")
public class CandidatoController {

    private final CandidatoService service;

    @PostMapping
    @Operation(summary = "Cadastra um candidato")
    public ResponseEntity<CandidatoResponse> cadastrar(@RequestBody @Valid CandidatoRequest dados) {
        CandidatoResponse candidato = service.cadastrar(dados);
        return ResponseEntity.created(URI.create("/api/candidatos/" + candidato.id())).body(candidato);
    }

    @GetMapping
    @Operation(summary = "Lista os candidatos")
    public PaginaResponse<CandidatoResponse> listar(
            @ParameterObject @PageableDefault(size = 20, sort = "id") Pageable pagina) {
        return service.listar(pagina);
    }

    @GetMapping("/{id}")
    @Operation(summary = "Busca um candidato")
    public CandidatoResponse buscar(@PathVariable Long id) {
        return service.buscar(id);
    }

    @PutMapping("/{id}")
    @Operation(summary = "Atualiza os dados de um candidato")
    public CandidatoResponse atualizar(@PathVariable Long id, @RequestBody @Valid CandidatoRequest dados) {
        return service.atualizar(id, dados);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Operation(summary = "Exclui um candidato sem candidaturas")
    public void excluir(@PathVariable Long id) {
        service.excluir(id);
    }
}
