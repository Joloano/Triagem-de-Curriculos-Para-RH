package br.ufsm.triagem.service;

import br.ufsm.triagem.dto.CandidaturaRequest;
import br.ufsm.triagem.dto.CandidaturaResponse;
import br.ufsm.triagem.dto.PaginaResponse;
import br.ufsm.triagem.enums.EtapaCandidatura;
import br.ufsm.triagem.exception.NaoEncontradoException;
import br.ufsm.triagem.exception.RegraNegocioException;
import br.ufsm.triagem.model.Candidato;
import br.ufsm.triagem.model.Candidatura;
import br.ufsm.triagem.model.Vaga;
import br.ufsm.triagem.repository.CandidatoRepository;
import br.ufsm.triagem.repository.CandidaturaRepository;
import br.ufsm.triagem.repository.VagaRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
import java.time.LocalDate;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class CandidaturaService {

    private final CandidaturaRepository candidaturas;
    private final CandidatoRepository candidatos;
    private final VagaRepository vagas;
    private final Clock relogio;

    @Transactional
    public CandidaturaResponse inscrever(CandidaturaRequest dados) {
        Candidato candidato = candidatos.findById(dados.candidatoId()).orElseThrow(() ->
                new NaoEncontradoException("Candidato " + dados.candidatoId() + " não encontrado"));
        Vaga vaga = vagas.findById(dados.vagaId()).orElseThrow(() ->
                new NaoEncontradoException("Vaga " + dados.vagaId() + " não encontrada"));
        LocalDate hoje = LocalDate.now(relogio);

        if (!vaga.getAberta()) {
            throw new RegraNegocioException("A vaga " + vaga.getCodigo() + " está encerrada");
        }
        if (vaga.getDataLimite() != null && hoje.isAfter(vaga.getDataLimite())) {
            throw new RegraNegocioException("O prazo de inscrição da vaga " + vaga.getCodigo() + " terminou");
        }
        if (candidaturas.existsByCandidatoIdAndVagaId(candidato.getId(), vaga.getId())) {
            throw new RegraNegocioException("O candidato já está inscrito nesta vaga");
        }

        Candidatura candidatura = new Candidatura();
        candidatura.setCandidato(candidato);
        candidatura.setVaga(vaga);
        candidatura.setDataInscricao(hoje);
        candidatura.setEtapa(EtapaCandidatura.RECEBIDA);
        return CandidaturaResponse.de(candidaturas.save(candidatura));
    }

    public PaginaResponse<CandidaturaResponse> listar(
            Long vagaId, Long candidatoId, EtapaCandidatura etapa, Pageable pagina) {
        return PaginaResponse.de(candidaturas
                .findAll(CandidaturaRepository.comFiltros(vagaId, candidatoId, etapa), pagina)
                .map(CandidaturaResponse::de));
    }

    public CandidaturaResponse buscar(Long id) {
        return CandidaturaResponse.de(candidaturas.findById(id).orElseThrow(() -> naoEncontrada(id)));
    }

    @Transactional
    public CandidaturaResponse mudarEtapa(Long id, EtapaCandidatura destino) {
        Candidatura candidatura = candidaturas.buscarParaAlterar(id).orElseThrow(() -> naoEncontrada(id));
        if (!candidatura.getEtapa().podeIrPara(destino)) {
            throw new RegraNegocioException(
                    "Não é possível passar de " + candidatura.getEtapa() + " para " + destino);
        }
        candidatura.setEtapa(destino);
        return CandidaturaResponse.de(candidatura);
    }

    private NaoEncontradoException naoEncontrada(Long id) {
        return new NaoEncontradoException("Candidatura " + id + " não encontrada");
    }
}
