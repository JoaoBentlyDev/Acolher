package br.com.consultorio.auth;

import br.com.consultorio.auth.dto.LoginRequest;
import br.com.consultorio.auth.dto.LoginResponse;
import br.com.consultorio.auth.dto.ProfissionalResumoResponse;
import br.com.consultorio.common.constants.ApiConstants;
import br.com.consultorio.common.exception.CredenciaisInvalidasException;
import br.com.consultorio.common.exception.MuitasTentativasException;
import br.com.consultorio.profissional.Profissional;
import br.com.consultorio.profissional.ProfissionalRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** Serviço responsável pela autenticação de profissionais via e-mail, BCrypt e JWT. */
@Service
public class AuthService {

  private static final Logger LOGGER = LoggerFactory.getLogger(AuthService.class);

  private final ProfissionalRepository profissionalRepository;
  private final PasswordEncoder passwordEncoder;
  private final JwtService jwtService;
  private final LoginRateLimiter loginRateLimiter;

  public AuthService(
      ProfissionalRepository profissionalRepository,
      PasswordEncoder passwordEncoder,
      JwtService jwtService,
      LoginRateLimiter loginRateLimiter) {
    this.profissionalRepository = profissionalRepository;
    this.passwordEncoder = passwordEncoder;
    this.jwtService = jwtService;
    this.loginRateLimiter = loginRateLimiter;
  }

  /**
   * Autentica um profissional e emite um token JWT. Retorna sempre erro genérico em caso de falha
   * para não revelar se o e-mail existe.
   *
   * @param request Credenciais informadas.
   * @param origemChave Identificador de origem para controle de taxa.
   * @return Dados do token e resumo do profissional autenticado.
   */
  @Transactional(readOnly = true)
  public LoginResponse autenticar(LoginRequest request, String origemChave) {
    if (loginRateLimiter.isBloqueado(origemChave)) {
      LOGGER.warn("Tentativa de login bloqueada temporariamente por limite de taxa.");
      throw new MuitasTentativasException(
          "Muitas tentativas de login malsucedidas. Aguarde alguns minutos e tente novamente.");
    }

    String emailNormalizado = request.email().trim().toLowerCase();
    Profissional profissional =
        profissionalRepository.findByEmailIgnoreCase(emailNormalizado).orElse(null);

    if (profissional == null
        || !passwordEncoder.matches(request.senha(), profissional.getSenhaHash())) {
      loginRateLimiter.registrarFalha(origemChave);
      LOGGER.info("Falha de autenticação registrada.");
      throw new CredenciaisInvalidasException();
    }

    loginRateLimiter.limpar(origemChave);
    JwtService.TokenGerado tokenGerado = jwtService.gerarToken(profissional);
    LOGGER.info("Autenticação realizada com sucesso para profissionalId={}", profissional.getId());

    return new LoginResponse(
        tokenGerado.token(),
        ApiConstants.TOKEN_TYPE,
        tokenGerado.expiraEm(),
        new ProfissionalResumoResponse(
            profissional.getId(), profissional.getNome(), profissional.getEmail()));
  }
}
