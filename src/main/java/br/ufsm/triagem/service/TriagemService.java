package br.ufsm.triagem.service;

import br.ufsm.triagem.dto.CandidaturaResponse;
import br.ufsm.triagem.enums.EtapaCandidatura;
import br.ufsm.triagem.exception.NaoEncontradoException;
import br.ufsm.triagem.exception.RegraNegocioException;
import br.ufsm.triagem.model.Candidatura;
import br.ufsm.triagem.repository.CandidaturaRepository;
import br.ufsm.triagem.repository.VagaRepository;
import br.ufsm.triagem.triagem.Avaliacao;
import br.ufsm.triagem.triagem.AvaliadorCurriculo;
import br.ufsm.triagem.triagem.PerfilProfissional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class TriagemService {

    private final CandidaturaRepository candidaturas;
    private final VagaRepository vagas;
    private final AvaliadorCurriculo avaliador;
    private final Clock relogio;

    /** Pode ser repetida enquanto a candidatura estiver em andamento, por exemplo após corrigir o cadastro. */
    @Transactional
    public CandidaturaResponse triar(Long candidaturaId) {
        Candidatura candidatura = candidaturas.buscarParaAlterar(candidaturaId).orElseThrow(() ->
                new NaoEncontradoException("Candidatura " + candidaturaId + " não encontrada"));
        if (candidatura.getEtapa().ehFinal()) {
            throw new RegraNegocioException(
                    "A candidatura já está " + candidatura.getEtapa() + " e não pode ser triada");
        }
        return aplicar(candidatura);
    }

    @Transactional
    public List<CandidaturaResponse> triarRecebidas(Long vagaId) {
        exigirVaga(vagaId);
        return candidaturas.buscarParaTriar(vagaId, EtapaCandidatura.RECEBIDA).stream()
                .map(this::aplicar).toList();
    }

    public List<CandidaturaResponse> ranking(Long vagaId) {
        exigirVaga(vagaId);
        return candidaturas.findByVagaIdAndPontuacaoNotNullOrderByPontuacaoDescDataInscricaoAscIdAsc(vagaId)
                .stream().map(CandidaturaResponse::de).toList();
    }

    private CandidaturaResponse aplicar(Candidatura candidatura) {
        Avaliacao avaliacao = avaliador.avaliar(
                candidatura.getVaga(), PerfilProfissional.de(candidatura.getCandidato()));
        candidatura.setPontuacao(avaliacao.pontuacao());
        candidatura.setParecer(avaliacao.parecer());
        candidatura.setDataTriagem(LocalDateTime.now(relogio));
        if (candidatura.getEtapa() == EtapaCandidatura.RECEBIDA) {
            candidatura.setEtapa(EtapaCandidatura.EM_ANALISE);
        }
        return CandidaturaResponse.de(candidatura);
    }

    private void exigirVaga(Long vagaId) {
        if (!vagas.existsById(vagaId)) {
            throw new NaoEncontradoException("Vaga " + vagaId + " não encontrada");
        }
    }
}
