package br.com.consultorio.common.exception;

/** Conflito de regra de negócio, como CPF duplicado ou versão desatualizada (HTTP 409). */
public class ConflitoException extends RuntimeException {

  public ConflitoException(String mensagem) {
    super(mensagem);
  }
}
