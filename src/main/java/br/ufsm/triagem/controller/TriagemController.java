package br.ufsm.triagem.controller;

import br.ufsm.triagem.dto.CandidaturaResponse;
import br.ufsm.triagem.service.TriagemService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
@Tag(name = "Triagem", description = "Pontuação automática. Apenas recomenda, a decisão é do RH")
public class TriagemController {

    private final TriagemService service;

    @PostMapping("/candidaturas/{id}/triagem")
    @Operation(summary = "Tria uma candidatura")
    public CandidaturaResponse triar(@PathVariable Long id) {
        return service.triar(id);
    }

    @PostMapping("/vagas/{id}/triagem")
    @Operation(summary = "Tria todas as candidaturas recebidas da vaga")
    public List<CandidaturaResponse> triarRecebidas(@PathVariable Long id) {
        return service.triarRecebidas(id);
    }

    @GetMapping("/vagas/{id}/ranking")
    @Operation(summary = "Candidaturas triadas da vaga, da maior para a menor pontuação")
    public List<CandidaturaResponse> ranking(@PathVariable Long id) {
        return service.ranking(id);
    }
}
