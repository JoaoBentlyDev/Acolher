package br.com.consultorio.common.exception;

/** Recurso inexistente ou pertencente a outro profissional (HTTP 404). */
public class RecursoNaoEncontradoException extends RuntimeException {

  public RecursoNaoEncontradoException(String mensagem) {
    super(mensagem);
  }
}
