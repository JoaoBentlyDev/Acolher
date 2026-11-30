package br.com.consultorio.auth;

import br.com.consultorio.config.AppProperties;
import br.com.consultorio.profissional.Profissional;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import java.nio.charset.StandardCharsets;
import java.time.Clock;
import java.time.Instant;
import java.util.Date;
import java.util.Optional;
import java.util.UUID;
import javax.crypto.SecretKey;
import org.springframework.stereotype.Service;

/** Serviço responsável pela emissão e validação de tokens JWT assinados com HMAC-SHA256. */
@Service
public class JwtService {

  private static final int MIN_SECRET_BYTES = 32;
  private static final String CLAIM_EMAIL = "email";
  private static final String CLAIM_NOME = "nome";

  private final SecretKey secretKey;
  private final long expirationSeconds;
  private final Clock clock;

  public JwtService(AppProperties appProperties, Clock clock) {
    if (appProperties.jwt() == null
        || appProperties.jwt().secret() == null
        || appProperties.jwt().secret().getBytes(StandardCharsets.UTF_8).length
            < MIN_SECRET_BYTES) {
      throw new IllegalStateException(
          "A propriedade app.jwt.secret deve possuir no mínimo 32 bytes.");
    }
    this.secretKey =
        Keys.hmacShaKeyFor(appProperties.jwt().secret().getBytes(StandardCharsets.UTF_8));
    this.expirationSeconds = appProperties.jwt().expirationSeconds();
    this.clock = clock;
  }

  /**
   * Gera um token JWT para o profissional autenticado.
   *
   * @param profissional Entidade do profissional.
   * @return Token gerado e instante de expiração em UTC.
   */
  public TokenGerado gerarToken(Profissional profissional) {
    Instant agora = Instant.now(clock);
    Instant expiraEm = agora.plusSeconds(expirationSeconds);

    String token =
        Jwts.builder()
            .subject(profissional.getId().toString())
            .claim(CLAIM_EMAIL, profissional.getEmail())
            .claim(CLAIM_NOME, profissional.getNome())
            .issuedAt(Date.from(agora))
            .expiration(Date.from(expiraEm))
            .signWith(secretKey)
            .compact();

    return new TokenGerado(token, expiraEm);
  }

  /**
   * Valida assinatura e expiração de um JWT e extrai o principal autenticado.
   *
   * @param token Token JWT sem o prefixo Bearer.
   * @return Optional com o principal válido ou vazio se o token for inválido/expirado.
   */
  public Optional<ProfissionalPrincipal> validarEExtrair(String token) {
    try {
      Claims claims =
          Jwts.parser()
              .verifyWith(secretKey)
              .clock(() -> Date.from(Instant.now(clock)))
              .build()
              .parseSignedClaims(token)
              .getPayload();

      UUID id = UUID.fromString(claims.getSubject());
      String email = claims.get(CLAIM_EMAIL, String.class);
      String nome = claims.get(CLAIM_NOME, String.class);

      return Optional.of(new ProfissionalPrincipal(id, email, nome));
    } catch (JwtException | IllegalArgumentException ex) {
      return Optional.empty();
    }
  }

  public record TokenGerado(String token, Instant expiraEm) {}
}
