package br.ufsm.triagem.config;

import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.core.io.ClassPathResource;
import org.springframework.jdbc.datasource.init.ResourceDatabasePopulator;
import org.springframework.stereotype.Component;

import javax.sql.DataSource;

/**
 * Carrega dados fictícios, somente no perfil "demo". Fica fora das migrations para nunca
 * entrar no histórico do Flyway de um banco de verdade.
 */
@Component
@Profile("demo")
public class DadosDemo implements ApplicationRunner {

    private final DataSource banco;

    public DadosDemo(DataSource banco) {
        this.banco = banco;
    }

    @Override
    public void run(ApplicationArguments args) {
        new ResourceDatabasePopulator(false, false, "UTF-8", new ClassPathResource("db/demo/dados.sql"))
                .execute(banco);
    }
}
