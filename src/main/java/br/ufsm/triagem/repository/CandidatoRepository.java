package br.ufsm.triagem.repository;

import br.ufsm.triagem.model.Candidato;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface CandidatoRepository extends JpaRepository<Candidato, Long> {

    Optional<Candidato> findByCpf(String cpf);

    Optional<Candidato> findByEmail(String email);
}
