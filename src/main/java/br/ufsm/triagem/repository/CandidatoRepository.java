package br.ufsm.triagem.repository;

import br.ufsm.triagem.model.Candidato;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CandidatoRepository extends JpaRepository<Candidato, Long> {
}
