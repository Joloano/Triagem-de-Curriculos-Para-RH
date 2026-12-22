package br.ufsm.triagem.service;

import br.ufsm.triagem.dto.PaginaResponse;
import br.ufsm.triagem.dto.VagaRequest;
import br.ufsm.triagem.dto.VagaResponse;
import br.ufsm.triagem.enums.NivelVaga;
import br.ufsm.triagem.exception.NaoEncontradoException;
import br.ufsm.triagem.exception.RegraNegocioException;
import br.ufsm.triagem.model.Vaga;
import br.ufsm.triagem.repository.CandidaturaRepository;
import br.ufsm.triagem.repository.VagaRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Example;
import org.springframework.data.domain.ExampleMatcher;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Locale;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class VagaService {

    private final VagaRepository vagas;
    private final CandidaturaRepository candidaturas;

    @Transactional
    public VagaResponse cadastrar(VagaRequest dados) {
        Vaga vaga = new Vaga();
        vaga.setAberta(true);
        preencher(vaga, dados);
        return VagaResponse.de(vagas.save(vaga));
    }

    public PaginaResponse<VagaResponse> listar(String area, NivelVaga nivel, Boolean aberta, Pageable pagina) {
        // Campos nulos do exemplo são ignorados, então cada filtro é opcional.
        Vaga filtro = new Vaga();
        filtro.setArea(area);
        filtro.setNivel(nivel);
        filtro.setAberta(aberta);
        ExampleMatcher regras = ExampleMatcher.matching().withIgnoreCase("area");
        return PaginaResponse.de(vagas.findAll(Example.of(filtro, regras), pagina).map(VagaResponse::de));
    }

    public VagaResponse buscar(Long id) {
        return VagaResponse.de(obter(id));
    }

    @Transactional
    public VagaResponse atualizar(Long id, VagaRequest dados) {
        Vaga vaga = obter(id);
        preencher(vaga, dados);
        return VagaResponse.de(vaga);
    }

    @Transactional
    public VagaResponse definirAberta(Long id, boolean aberta) {
        Vaga vaga = obter(id);
        vaga.setAberta(aberta);
        return VagaResponse.de(vaga);
    }

    @Transactional
    public void excluir(Long id) {
        Vaga vaga = obter(id);
        if (candidaturas.existsByVagaId(id)) {
            throw new RegraNegocioException("A vaga tem candidaturas e não pode ser excluída. Encerre a vaga");
        }
        vagas.delete(vaga);
    }

    private Vaga obter(Long id) {
        return vagas.findById(id)
                .orElseThrow(() -> new NaoEncontradoException("Vaga " + id + " não encontrada"));
    }

    private void preencher(Vaga vaga, VagaRequest dados) {
        String codigo = dados.codigo().trim().toUpperCase(Locale.ROOT);
        vagas.findByCodigo(codigo)
                .filter(outra -> !outra.getId().equals(vaga.getId()))
                .ifPresent(outra -> {
                    throw new RegraNegocioException("Já existe uma vaga com o código " + codigo);
                });
        vaga.setCodigo(codigo);
        vaga.setTitulo(dados.titulo().trim());
        vaga.setDescricao(dados.descricao().trim());
        vaga.setArea(dados.area().trim());
        vaga.setNivel(dados.nivel());
        vaga.setSalario(dados.salario());
        vaga.setExperienciaMinima(dados.experienciaMinima());
        vaga.setEscolaridadeMinima(dados.escolaridadeMinima());
        vaga.setDataLimite(dados.dataLimite());
    }
}
