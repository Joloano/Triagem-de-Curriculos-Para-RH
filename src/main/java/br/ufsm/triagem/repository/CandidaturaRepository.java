package br.ufsm.triagem.repository;

import br.ufsm.triagem.model.Candidatura;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CandidaturaRepository extends JpaRepository<Candidatura, Long> {

    boolean existsByVagaId(Long vagaId);

    boolean existsByCandidatoId(Long candidatoId);
}
