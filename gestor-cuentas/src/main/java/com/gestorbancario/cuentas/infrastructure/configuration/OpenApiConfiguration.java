package com.gestorbancario.cuentas.infrastructure.configuration;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenApiConfiguration {

    @Bean
    public OpenAPI openAPI() {

        return new OpenAPI()
                .info(new Info()
                        .title("Gestor Cuentas")
                        .description("Gestión de cuentas, movimientos y reportes bancarios")
                        .version("v1"));

    }

}
