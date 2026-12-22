package br.ufsm.triagem.repository;

import br.ufsm.triagem.enums.EtapaCandidatura;
import br.ufsm.triagem.model.Candidatura;
import jakarta.persistence.LockModeType;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;

import java.util.List;
import java.util.Optional;

public interface CandidaturaRepository
        extends JpaRepository<Candidatura, Long>, JpaSpecificationExecutor<Candidatura> {

    boolean existsByVagaId(Long vagaId);

    boolean existsByCandidatoId(Long candidatoId);

    boolean existsByCandidatoIdAndVagaId(Long candidatoId, Long vagaId);

    // Traz candidato e vaga na mesma consulta, em vez de uma consulta extra por linha.
    @Override
    @EntityGraph(attributePaths = {"candidato", "vaga"})
    Page<Candidatura> findAll(Specification<Candidatura> filtro, Pageable pagina);

    /** Bloqueia a linha, para duas mudanças de etapa simultâneas não se atropelarem. */
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select c from Candidatura c where c.id = :id")
    Optional<Candidatura> buscarParaAlterar(Long id);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select c from Candidatura c where c.vaga.id = :vagaId and c.etapa = :etapa order by c.id")
    List<Candidatura> buscarParaTriar(Long vagaId, EtapaCandidatura etapa);

    @EntityGraph(attributePaths = {"candidato", "vaga"})
    List<Candidatura> findByVagaIdAndPontuacaoNotNullOrderByPontuacaoDescDataInscricaoAscIdAsc(Long vagaId);

    static Specification<Candidatura> comFiltros(Long vagaId, Long candidatoId, EtapaCandidatura etapa) {
        Specification<Candidatura> daVaga = vagaId == null ? null
                : (raiz, consulta, cb) -> cb.equal(raiz.get("vaga").get("id"), vagaId);
        Specification<Candidatura> doCandidato = candidatoId == null ? null
                : (raiz, consulta, cb) -> cb.equal(raiz.get("candidato").get("id"), candidatoId);
        Specification<Candidatura> naEtapa = etapa == null ? null
                : (raiz, consulta, cb) -> cb.equal(raiz.get("etapa"), etapa);
        return Specification.where(daVaga).and(doCandidato).and(naEtapa);
    }
}
