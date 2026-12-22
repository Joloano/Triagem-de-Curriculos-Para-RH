package br.ufsm.triagem.service;

import br.ufsm.triagem.dto.CandidatoRequest;
import br.ufsm.triagem.dto.CandidatoResponse;
import br.ufsm.triagem.dto.PaginaResponse;
import br.ufsm.triagem.exception.NaoEncontradoException;
import br.ufsm.triagem.exception.RegraNegocioException;
import br.ufsm.triagem.model.Candidato;
import br.ufsm.triagem.repository.CandidatoRepository;
import br.ufsm.triagem.repository.CandidaturaRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Locale;
import java.util.Optional;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class CandidatoService {

    private final CandidatoRepository candidatos;
    private final CandidaturaRepository candidaturas;

    @Transactional
    public CandidatoResponse cadastrar(CandidatoRequest dados) {
        Candidato candidato = new Candidato();
        preencher(candidato, dados);
        return CandidatoResponse.de(candidatos.save(candidato));
    }

    public PaginaResponse<CandidatoResponse> listar(Pageable pagina) {
        return PaginaResponse.de(candidatos.findAll(pagina).map(CandidatoResponse::de));
    }

    public CandidatoResponse buscar(Long id) {
        return CandidatoResponse.de(obter(id));
    }

    @Transactional
    public CandidatoResponse atualizar(Long id, CandidatoRequest dados) {
        Candidato candidato = obter(id);
        preencher(candidato, dados);
        return CandidatoResponse.de(candidato);
    }

    @Transactional
    public void excluir(Long id) {
        Candidato candidato = obter(id);
        if (candidaturas.existsByCandidatoId(id)) {
            throw new RegraNegocioException("O candidato tem candidaturas e não pode ser excluído");
        }
        candidatos.delete(candidato);
    }

    private Candidato obter(Long id) {
        return candidatos.findById(id)
                .orElseThrow(() -> new NaoEncontradoException("Candidato " + id + " não encontrado"));
    }

    private void preencher(Candidato candidato, CandidatoRequest dados) {
        String cpf = formatarCpf(dados.cpf());
        String email = dados.email().trim().toLowerCase(Locale.ROOT);
        impedirRepetido(candidatos.findByCpf(cpf), candidato, "Já existe um candidato com este CPF");
        impedirRepetido(candidatos.findByEmail(email), candidato, "Já existe um candidato com este e-mail");

        candidato.setNome(dados.nome().trim());
        candidato.setEmail(email);
        candidato.setCpf(cpf);
        candidato.setTelefone(dados.telefone().trim());
        candidato.setDataNascimento(dados.dataNascimento());
        candidato.setEscolaridade(dados.escolaridade());
        candidato.setAnosExperiencia(dados.anosExperiencia());
        candidato.setPretensaoSalarial(dados.pretensaoSalarial());
        candidato.setResumo(dados.resumo().trim());
    }

    private void impedirRepetido(Optional<Candidato> encontrado, Candidato atual, String mensagem) {
        if (encontrado.isPresent() && !encontrado.get().getId().equals(atual.getId())) {
            throw new RegraNegocioException(mensagem);
        }
    }

    /** Grava sempre como 000.000.000-00, para o UNIQUE do banco reconhecer CPFs iguais. */
    private String formatarCpf(String cpf) {
        return cpf.replaceAll("\\D", "").replaceFirst("(\\d{3})(\\d{3})(\\d{3})(\\d{2})", "$1.$2.$3-$4");
    }
}
