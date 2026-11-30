package br.com.consultorio.common.exception;

/** Falha de autenticação. A mensagem é sempre genérica para não revelar se o e-mail existe. */
public class CredenciaisInvalidasException extends RuntimeException {

  public CredenciaisInvalidasException() {
    super("Credenciais inválidas");
  }
}
