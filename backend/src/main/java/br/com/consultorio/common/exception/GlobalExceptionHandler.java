package br.com.consultorio.common.exception;

import br.com.consultorio.common.constants.ApiConstants;
import jakarta.persistence.OptimisticLockException;
import jakarta.validation.ConstraintViolation;
import jakarta.validation.ConstraintViolationException;
import java.net.URI;
import java.util.List;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.orm.ObjectOptimisticLockingFailureException;
import org.springframework.validation.FieldError;
import org.springframework.web.HttpRequestMethodNotSupportedException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.MissingServletRequestParameterException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.springframework.web.servlet.resource.NoResourceFoundException;

/**
 * Tratamento global de erros no padrão RFC 7807 (ProblemDetail), com mensagens em português e sem
 * vazamento de stack trace ou dados pessoais.
 */
@RestControllerAdvice
public class GlobalExceptionHandler {

  private static final Logger LOGGER = LoggerFactory.getLogger(GlobalExceptionHandler.class);

  @ExceptionHandler(MethodArgumentNotValidException.class)
  public ProblemDetail handleMethodArgumentNotValid(MethodArgumentNotValidException ex) {
    List<ErroCampo> erros =
        ex.getBindingResult().getAllErrors().stream()
            .map(
                erro ->
                    new ErroCampo(
                        erro instanceof FieldError fieldError
                            ? fieldError.getField()
                            : erro.getObjectName(),
                        erro.getDefaultMessage()))
            .toList();
    return problemaDeValidacao(erros);
  }

  @ExceptionHandler(ValidacaoNegocioException.class)
  public ProblemDetail handleValidacaoNegocio(ValidacaoNegocioException ex) {
    return problemaDeValidacao(ex.getErros());
  }

  @ExceptionHandler(ConstraintViolationException.class)
  public ProblemDetail handleConstraintViolation(ConstraintViolationException ex) {
    List<ErroCampo> erros =
        ex.getConstraintViolations().stream()
            .map(
                (ConstraintViolation<?> violacao) ->
                    new ErroCampo(ultimoNo(violacao.getPropertyPath().toString()), violacao.getMessage()))
            .toList();
    return problemaDeValidacao(erros);
  }

  @ExceptionHandler(HttpMessageNotReadableException.class)
  public ProblemDetail handleMensagemIlegivel(HttpMessageNotReadableException ex) {
    ProblemDetail problem = ProblemDetail.forStatus(HttpStatus.BAD_REQUEST);
    problem.setType(URI.create(ApiConstants.PROBLEM_TYPE_BASE + "corpo-invalido"));
    problem.setTitle("Corpo da requisição inválido");
    problem.setDetail("O corpo da requisição está ausente, malformado ou contém valores inválidos.");
    problem.setProperty("erros", List.of());
    return problem;
  }

  @ExceptionHandler(MissingServletRequestParameterException.class)
  public ProblemDetail handleParametroAusente(MissingServletRequestParameterException ex) {
    ProblemDetail problem = ProblemDetail.forStatus(HttpStatus.BAD_REQUEST);
    problem.setType(URI.create(ApiConstants.PROBLEM_TYPE_BASE + "parametro-ausente"));
    problem.setTitle("Parâmetro obrigatório ausente");
    problem.setDetail("O parâmetro '" + ex.getParameterName() + "' é obrigatório.");
    problem.setProperty(
        "erros", List.of(new ErroCampo(ex.getParameterName(), "Parâmetro obrigatório")));
    return problem;
  }

  @ExceptionHandler(MethodArgumentTypeMismatchException.class)
  public ProblemDetail handleTypeMismatch(MethodArgumentTypeMismatchException ex) {
    ProblemDetail problem = ProblemDetail.forStatus(HttpStatus.BAD_REQUEST);
    problem.setType(URI.create(ApiConstants.PROBLEM_TYPE_BASE + "parametro-invalido"));
    problem.setTitle("Parâmetro inválido");
    problem.setDetail("O valor informado para o parâmetro '" + ex.getName() + "' é inválido.");
    problem.setProperty("erros", List.of(new ErroCampo(ex.getName(), "Formato inválido")));
    return problem;
  }

  @ExceptionHandler(CredenciaisInvalidasException.class)
  public ProblemDetail handleCredenciaisInvalidas(CredenciaisInvalidasException ex) {
    ProblemDetail problem = ProblemDetail.forStatus(HttpStatus.UNAUTHORIZED);
    problem.setType(URI.create(ApiConstants.PROBLEM_TYPE_BASE + "credenciais-invalidas"));
    problem.setTitle("Não autenticado");
    problem.setDetail(ex.getMessage());
    return problem;
  }

  @ExceptionHandler(MuitasTentativasException.class)
  public ProblemDetail handleMuitasTentativas(MuitasTentativasException ex) {
    ProblemDetail problem = ProblemDetail.forStatus(HttpStatus.TOO_MANY_REQUESTS);
    problem.setType(URI.create(ApiConstants.PROBLEM_TYPE_BASE + "limite-tentativas"));
    problem.setTitle("Muitas tentativas");
    problem.setDetail(ex.getMessage());
    return problem;
  }

  @ExceptionHandler(RecursoNaoEncontradoException.class)
  public ProblemDetail handleRecursoNaoEncontrado(RecursoNaoEncontradoException ex) {
    ProblemDetail problem = ProblemDetail.forStatus(HttpStatus.NOT_FOUND);
    problem.setType(URI.create(ApiConstants.PROBLEM_TYPE_BASE + "recurso-nao-encontrado"));
    problem.setTitle("Recurso não encontrado");
    problem.setDetail(ex.getMessage());
    return problem;
  }

  @ExceptionHandler(NoResourceFoundException.class)
  public ProblemDetail handleRotaInexistente(NoResourceFoundException ex) {
    ProblemDetail problem = ProblemDetail.forStatus(HttpStatus.NOT_FOUND);
    problem.setType(URI.create(ApiConstants.PROBLEM_TYPE_BASE + "recurso-nao-encontrado"));
    problem.setTitle("Recurso não encontrado");
    problem.setDetail("O endereço solicitado não existe.");
    return problem;
  }

  @ExceptionHandler(HttpRequestMethodNotSupportedException.class)
  public ProblemDetail handleMetodoNaoSuportado(HttpRequestMethodNotSupportedException ex) {
    ProblemDetail problem = ProblemDetail.forStatus(HttpStatus.METHOD_NOT_ALLOWED);
    problem.setType(URI.create(ApiConstants.PROBLEM_TYPE_BASE + "metodo-nao-permitido"));
    problem.setTitle("Método não permitido");
    problem.setDetail("O método HTTP utilizado não é suportado neste endereço.");
    return problem;
  }

  @ExceptionHandler({
    ConflitoException.class,
    ObjectOptimisticLockingFailureException.class,
    OptimisticLockException.class
  })
  public ProblemDetail handleConflito(Exception ex) {
    ProblemDetail problem = ProblemDetail.forStatus(HttpStatus.CONFLICT);
    problem.setType(URI.create(ApiConstants.PROBLEM_TYPE_BASE + "conflito"));
    problem.setTitle("Conflito de dados");
    if (ex instanceof ConflitoException) {
      problem.setDetail(ex.getMessage());
    } else {
      problem.setDetail(
          "O registro foi atualizado por outra operação. Recarregue os dados e tente novamente.");
    }
    return problem;
  }

  @ExceptionHandler(DataIntegrityViolationException.class)
  public ProblemDetail handleDataIntegrityViolation(DataIntegrityViolationException ex) {
    LOGGER.warn("Violação de integridade ao persistir dados.");
    ProblemDetail problem = ProblemDetail.forStatus(HttpStatus.CONFLICT);
    problem.setType(URI.create(ApiConstants.PROBLEM_TYPE_BASE + "conflito-integridade"));
    problem.setTitle("Conflito de dados");
    problem.setDetail("Não foi possível concluir a operação devido a conflito de dados.");
    return problem;
  }

  @ExceptionHandler(Exception.class)
  public ProblemDetail handleUnexpected(Exception ex) {
    LOGGER.error("Erro inesperado ao processar requisição: {}", ex.getClass().getSimpleName());
    ProblemDetail problem = ProblemDetail.forStatus(HttpStatus.INTERNAL_SERVER_ERROR);
    problem.setType(URI.create(ApiConstants.PROBLEM_TYPE_BASE + "erro-interno"));
    problem.setTitle("Erro interno do servidor");
    problem.setDetail("Ocorreu um erro inesperado. Tente novamente mais tarde.");
    return problem;
  }

  private ProblemDetail problemaDeValidacao(List<ErroCampo> erros) {
    ProblemDetail problem = ProblemDetail.forStatus(HttpStatus.BAD_REQUEST);
    problem.setType(URI.create(ApiConstants.PROBLEM_TYPE_BASE + "dados-invalidos"));
    problem.setTitle("Dados inválidos");
    problem.setDetail("Um ou mais campos estão inválidos. Verifique os erros informados.");
    problem.setProperty("erros", erros);
    return problem;
  }

  private String ultimoNo(String caminho) {
    int ponto = caminho.lastIndexOf('.');
    return ponto >= 0 ? caminho.substring(ponto + 1) : caminho;
  }
}
