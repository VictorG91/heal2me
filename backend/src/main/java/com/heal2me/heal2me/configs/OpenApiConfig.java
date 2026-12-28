package com.heal2me.heal2me.configs;

import org.springframework.context.annotation.Configuration;

import io.swagger.v3.oas.annotations.OpenAPIDefinition;
import io.swagger.v3.oas.annotations.info.Contact;
import io.swagger.v3.oas.annotations.info.Info;

@Configuration
@OpenAPIDefinition(
    info= @Info(
        title = "Heal2ME API",
        version = "1.0",
        description="Estos son los Endpoints de Heal2Me",
        contact = @Contact(
            name = "Soporte Heal2Me",
            email = "soporte@heal2me.com",
            url = "https://wikipedia.com"
        )
    )
)
public class OpenApiConfig {

}
