package br.com.consultorio.config;

import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.security.SecurityRequirement;
import io.swagger.v3.oas.models.security.SecurityScheme;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/** Documentação OpenAPI/Swagger, habilitada somente quando app.openapi.enabled=true. */
@Configuration
@ConditionalOnProperty(prefix = "app.openapi", name = "enabled", havingValue = "true")
public class OpenApiConfig {

  private static final String SCHEME_NAME = "bearerAuth";

  @Bean
  public OpenAPI consultorioOpenApi() {
    return new OpenAPI()
        .info(
            new Info()
                .title("Consultório API")
                .version("v1")
                .description("API de gestão de pacientes para consultório (app Acolher)."))
        .components(
            new Components()
                .addSecuritySchemes(
                    SCHEME_NAME,
                    new SecurityScheme()
                        .type(SecurityScheme.Type.HTTP)
                        .scheme("bearer")
                        .bearerFormat("JWT")))
        .addSecurityItem(new SecurityRequirement().addList(SCHEME_NAME));
  }
}
