package br.ufsm.triagem.config;

import jakarta.validation.constraints.NotBlank;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.validation.annotation.Validated;

/** Login do RH. Sem senha definida, a aplicação não sobe. */
@Validated
@ConfigurationProperties("triagem.seguranca")
public record CredenciaisRh(
        @NotBlank(message = "defina a variável TRIAGEM_USUARIO") String usuario,
        @NotBlank(message = "defina a variável TRIAGEM_SENHA") String senha) {

    /** Evita que a senha apareça em logs. */
    @Override
    public String toString() {
        return "CredenciaisRh[usuario=" + usuario + "]";
    }
}
