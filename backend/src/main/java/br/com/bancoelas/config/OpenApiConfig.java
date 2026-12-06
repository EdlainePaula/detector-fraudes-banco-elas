package br.com.bancoelas.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Swagger em http://localhost:8080/swagger-ui.html
 * Parte 5 (Segurança) adiciona aqui o esquema "bearerAuth" para o botão Authorize.
 */
@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI apiBancoElas() {
        return new OpenAPI().info(new Info()
                .title("Banco Elas: Sistema Bancário Antifraude")
                .version("0.0.1")
                .description("Banco digital que protege a cliente contra golpes: contas, transações, "
                        + "detecção de fraude por Machine Learning e a assistente virtual Elô."));
    }
}
