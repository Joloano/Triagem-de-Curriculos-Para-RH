package br.ufsm.triagem.repository;

import br.ufsm.triagem.model.Vaga;
import org.springframework.data.jpa.repository.JpaRepository;

public interface VagaRepository extends JpaRepository<Vaga, Long> {
}
