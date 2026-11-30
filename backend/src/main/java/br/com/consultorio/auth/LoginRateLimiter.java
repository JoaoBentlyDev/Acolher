package br.com.consultorio.auth;

import br.com.consultorio.config.AppProperties;
import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.util.ArrayDeque;
import java.util.Deque;
import java.util.concurrent.ConcurrentHashMap;
import org.springframework.stereotype.Component;

/**
 * Limitador simples em memória para proteger o endpoint de login contra força bruta por origem.
 */
@Component
public class LoginRateLimiter {

  private final int maxTentativas;
  private final Duration janela;
  private final Clock clock;
  private final ConcurrentHashMap<String, Deque<Instant>> tentativasPorChave =
      new ConcurrentHashMap<>();

  public LoginRateLimiter(AppProperties appProperties, Clock clock) {
    this.maxTentativas =
        appProperties.loginRateLimit() != null
            ? appProperties.loginRateLimit().maxTentativas()
            : 10;
    long minutos =
        appProperties.loginRateLimit() != null
            ? appProperties.loginRateLimit().janelaMinutos()
            : 15;
    this.janela = Duration.ofMinutes(minutos);
    this.clock = clock;
  }

  /**
   * Verifica se a origem já excedeu o limite de falhas na janela atual.
   *
   * @param chave Identificador de origem (ex.: endereço IP).
   * @return true se estiver bloqueada temporariamente.
   */
  public boolean isBloqueado(String chave) {
    Deque<Instant> fila = tentativasPorChave.get(chave);
    if (fila == null) {
      return false;
    }
    synchronized (fila) {
      limparExpiradas(fila, Instant.now(clock));
      return fila.size() >= maxTentativas;
    }
  }

  /**
   * Registra uma tentativa de autenticação malsucedida.
   *
   * @param chave Identificador de origem.
   */
  public void registrarFalha(String chave) {
    Instant agora = Instant.now(clock);
    Deque<Instant> fila = tentativasPorChave.computeIfAbsent(chave, k -> new ArrayDeque<>());
    synchronized (fila) {
      limparExpiradas(fila, agora);
      fila.addLast(agora);
    }
  }

  /**
   * Limpa o histórico de falhas após autenticação bem-sucedida.
   *
   * @param chave Identificador de origem.
   */
  public void limpar(String chave) {
    tentativasPorChave.remove(chave);
  }

  private void limparExpiradas(Deque<Instant> fila, Instant agora) {
    Instant corte = agora.minus(janela);
    while (!fila.isEmpty() && fila.peekFirst().isBefore(corte)) {
      fila.pollFirst();
    }
  }
}
