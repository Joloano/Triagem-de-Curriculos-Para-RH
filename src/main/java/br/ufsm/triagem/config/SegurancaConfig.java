package br.ufsm.triagem.config;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ProblemDetail;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.provisioning.InMemoryUserDetailsManager;
import org.springframework.security.web.AuthenticationEntryPoint;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
@EnableConfigurationProperties(CredenciaisRh.class)
public class SegurancaConfig {

    @Bean
    SecurityFilterChain filtros(HttpSecurity http, AuthenticationEntryPoint semLogin) throws Exception {
        return http
                // Sem cookie nem sessão, e sem o navegador guardar o login, não há o que o CSRF explorar.
                .csrf(AbstractHttpConfigurer::disable)
                .sessionManagement(sessao -> sessao.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .authorizeHttpRequests(rotas -> rotas
                        .requestMatchers("/swagger-ui.html", "/swagger-ui/**", "/v3/api-docs/**",
                                "/actuator/health").permitAll()
                        .anyRequest().authenticated())
                .httpBasic(basic -> basic.authenticationEntryPoint(semLogin))
                .exceptionHandling(erros -> erros.authenticationEntryPoint(semLogin))
                .build();
    }

    /** Responde 401 sem o cabeçalho WWW-Authenticate, que faria o navegador pedir e guardar a senha. */
    @Bean
    AuthenticationEntryPoint semLogin(ObjectMapper json) {
        return (request, response, ex) -> {
            response.setStatus(HttpStatus.UNAUTHORIZED.value());
            response.setContentType(MediaType.APPLICATION_PROBLEM_JSON_VALUE);
            json.writeValue(response.getOutputStream(), ProblemDetail.forStatusAndDetail(
                    HttpStatus.UNAUTHORIZED, "Informe usuário e senha válidos"));
        };
    }

    @Bean
    PasswordEncoder codificador() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    UserDetailsService usuarios(CredenciaisRh rh, PasswordEncoder codificador) {
        return new InMemoryUserDetailsManager(
                User.withUsername(rh.usuario()).password(codificador.encode(rh.senha())).roles("RH").build());
    }
}
