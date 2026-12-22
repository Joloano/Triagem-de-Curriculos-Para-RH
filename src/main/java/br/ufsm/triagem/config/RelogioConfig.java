package br.ufsm.triagem.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.time.Clock;
import java.time.ZoneId;

/** Fuso de Brasília. Num servidor em UTC, as inscrições fechariam três horas antes da meia-noite. */
@Configuration
public class RelogioConfig {

    @Bean
    Clock relogio() {
        return Clock.system(ZoneId.of("America/Sao_Paulo"));
    }
}
