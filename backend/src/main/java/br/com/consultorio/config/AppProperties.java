package br.com.consultorio.config;

import java.util.List;
import org.springframework.boot.context.properties.ConfigurationProperties;

/** Propriedades customizadas da aplicação (prefixo "app"). */
@ConfigurationProperties(prefix = "app")
public record AppProperties(
    JwtProps jwt,
    CorsProps cors,
    OpenapiProps openapi,
    AnotacaoProps anotacao,
    LoginRateLimitProps loginRateLimit) {

  public record JwtProps(String secret, long expirationSeconds) {}

  public record CorsProps(List<String> allowedOrigins) {}

  public record OpenapiProps(boolean enabled) {}

  public record AnotacaoProps(int tamanhoMaximo) {}

  public record LoginRateLimitProps(int maxTentativas, long janelaMinutos) {}
}
