package br.ufsm.triagem;

import br.ufsm.triagem.enums.Escolaridade;
import br.ufsm.triagem.enums.NivelVaga;
import br.ufsm.triagem.model.Candidato;
import br.ufsm.triagem.model.Vaga;

import java.math.BigDecimal;
import java.time.LocalDate;

/** Objetos fictícios e válidos para os testes. */
public final class Dados {

    public static final String CPF = "529.982.247-25";
    public static final String OUTRO_CPF = "111.444.777-35";

    private Dados() {
    }

    public static Vaga vaga(String codigo) {
        Vaga vaga = new Vaga();
        vaga.setCodigo(codigo);
        vaga.setTitulo("Desenvolvedor Java");
        vaga.setDescricao("Desenvolvimento de APIs com Spring Boot");
        vaga.setArea("Tecnologia");
        vaga.setNivel(NivelVaga.PLENO);
        vaga.setSalario(new BigDecimal("5000.00"));
        vaga.setExperienciaMinima(4);
        vaga.setEscolaridadeMinima(Escolaridade.SUPERIOR);
        vaga.setAberta(true);
        return vaga;
    }

    public static Candidato candidato(String cpf, String email) {
        Candidato candidato = new Candidato();
        candidato.setNome("Pessoa Teste");
        candidato.setCpf(cpf);
        candidato.setEmail(email);
        candidato.setTelefone("(55) 90000-0000");
        candidato.setDataNascimento(LocalDate.of(1995, 5, 20));
        candidato.setEscolaridade(Escolaridade.SUPERIOR);
        candidato.setAnosExperiencia(4);
        candidato.setPretensaoSalarial(new BigDecimal("5000.00"));
        candidato.setResumo("Experiência com Java e PostgreSQL");
        return candidato;
    }
}
