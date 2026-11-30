package br.com.consultorio.common.exception;

import java.util.List;

/** Violação de regra de negócio com lista de erros por campo (HTTP 400). */
public class ValidacaoNegocioException extends RuntimeException {

  private final List<ErroCampo> erros;

  public ValidacaoNegocioException(List<ErroCampo> erros) {
    super("Dados inválidos");
    this.erros = List.copyOf(erros);
  }

  public ValidacaoNegocioException(String campo, String mensagem) {
    this(List.of(new ErroCampo(campo, mensagem)));
  }

  public List<ErroCampo> getErros() {
    return erros;
  }
}
