package com.gustavomp.devtrackerapi.configs;

import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.info.License;
import io.swagger.v3.oas.models.security.SecurityScheme;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class SpringDocConfig {

    @Bean
    public OpenAPI customOpenAPI() {
        return new OpenAPI()
                .components(new Components()
                        .addSecuritySchemes("bearer-key",
                                new SecurityScheme()
                                        .type(SecurityScheme.Type.HTTP)
                                        .scheme("bearer")
                                        .bearerFormat("JWT")))
                .info(new Info()
                        .title("DevTracker API")
                        .version("1.1.0")
                        .description("API REST para gerenciar clientes, projetos de desenvolvimento "
                                + "(preço fixo ou por hora) e suas transações financeiras, "
                                + "com consulta em BRL ou conversão para USD.")
                        .contact(new Contact()
                                .name("Gustavo Martins Pereira")
                                .url("https://github.com/gustavo-martins-pereira"))
                        .license(new License()
                                .name("The Unlicense")
                                .url("https://unlicense.org")));
    }

}
