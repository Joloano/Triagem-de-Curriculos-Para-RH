package br.ufsm.triagem;

import io.swagger.v3.oas.annotations.OpenAPIDefinition;
import io.swagger.v3.oas.annotations.enums.SecuritySchemeType;
import io.swagger.v3.oas.annotations.info.Info;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.security.SecurityScheme;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
//classe que inicia a aplicação. O @OpenAPIDefinition é usado para gerar a documentação da API com o Swagger
@OpenAPIDefinition(info = @Info(title = "API de Triagem de Currículos - UFSM", version = "1.0", description = "Vagas, candidatos e candidaturas com triagem automática"),
		security = @SecurityRequirement(name = "basic"))
@SecurityScheme(name = "basic", type = SecuritySchemeType.HTTP, scheme = "basic")

@SpringBootApplication
public class TriagemApplication {

	public static void main(String[] args) {
		SpringApplication.run(TriagemApplication.class, args);
	}

}
