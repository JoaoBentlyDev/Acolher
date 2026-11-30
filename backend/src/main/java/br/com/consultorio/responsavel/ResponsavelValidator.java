package br.com.consultorio.responsavel;

import br.com.consultorio.common.constants.BusinessConstants;
import br.com.consultorio.common.exception.ErroCampo;
import br.com.consultorio.common.util.CpfUtils;
import br.com.consultorio.common.util.IdadeUtils;
import br.com.consultorio.common.util.TelefoneUtils;
import br.com.consultorio.responsavel.dto.ResponsavelRequest;
import java.time.Clock;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Pattern;
import org.springframework.stereotype.Component;

/**
 * Valida todas as regras de domínio do responsável legal quando o paciente é menor de 18 anos.
 */
@Component
public class ResponsavelValidator {

  private static final Pattern EMAIL_PATTERN = Pattern.compile("^[^\\s@]+@[^\\s@]+\\.[^\\s@]+$");

  private final Clock clock;

  public ResponsavelValidator(Clock clock) {
    this.clock = clock;
  }

  /**
   * Executa validação completa do responsável legal e retorna os erros encontrados por campo.
   *
   * @param request Dados do responsável enviados na requisição.
   * @return Lista de erros de validação (vazia se estiver tudo válido).
   */
  public List<ErroCampo> validarParaMenor(ResponsavelRequest request) {
    List<ErroCampo> erros = new ArrayList<>();

    if (request == null) {
      erros.add(
          new ErroCampo(
              "responsavel",
              "Os dados do responsável são obrigatórios para pacientes menores de 18 anos."));
      return erros;
    }

    if (request.nome() == null || request.nome().isBlank()) {
      erros.add(new ErroCampo("responsavel.nome", "Informe o nome completo do responsável."));
    } else if (request.nome().trim().length() < BusinessConstants.NOME_MIN_LENGTH
        || request.nome().trim().length() > BusinessConstants.NOME_MAX_LENGTH) {
      erros.add(
          new ErroCampo(
              "responsavel.nome",
              "O nome do responsável deve ter entre "
                  + BusinessConstants.NOME_MIN_LENGTH
                  + " e "
                  + BusinessConstants.NOME_MAX_LENGTH
                  + " caracteres."));
    }

    if (request.cpf() == null || request.cpf().isBlank()) {
      erros.add(new ErroCampo("responsavel.cpf", "Informe o CPF do responsável."));
    } else if (!CpfUtils.isValido(request.cpf())) {
      erros.add(new ErroCampo("responsavel.cpf", "CPF do responsável inválido."));
    }

    if (request.rg() == null || request.rg().isBlank()) {
      erros.add(new ErroCampo("responsavel.rg", "Informe o RG do responsável."));
    } else if (request.rg().trim().length() > BusinessConstants.RG_MAX_LENGTH) {
      erros.add(
          new ErroCampo(
              "responsavel.rg",
              "O RG do responsável deve ter no máximo "
                  + BusinessConstants.RG_MAX_LENGTH
                  + " caracteres."));
    }

    if (request.dataNascimento() == null) {
      erros.add(
          new ErroCampo(
              "responsavel.dataNascimento",
              "Informe a data de nascimento do responsável."));
    } else if (request.dataNascimento().isAfter(LocalDate.now(clock))) {
      erros.add(
          new ErroCampo(
              "responsavel.dataNascimento",
              "A data de nascimento do responsável não pode ser futura."));
    } else if (IdadeUtils.isMenorDeIdade(request.dataNascimento(), clock)) {
      erros.add(
          new ErroCampo(
              "responsavel.dataNascimento",
              "O responsável deve ser maior de idade (18 anos ou mais)."));
    }

    if (request.endereco() == null || request.endereco().isBlank()) {
      erros.add(new ErroCampo("responsavel.endereco", "Informe o endereço do responsável."));
    } else if (request.endereco().trim().length() > BusinessConstants.ENDERECO_MAX_LENGTH) {
      erros.add(
          new ErroCampo(
              "responsavel.endereco",
              "O endereço do responsável deve ter no máximo "
                  + BusinessConstants.ENDERECO_MAX_LENGTH
                  + " caracteres."));
    }

    if (request.telefone() == null || request.telefone().isBlank()) {
      erros.add(new ErroCampo("responsavel.telefone", "Informe o telefone do responsável."));
    } else if (!TelefoneUtils.isValido(request.telefone())) {
      erros.add(
          new ErroCampo(
              "responsavel.telefone",
              "Telefone do responsável inválido. Informe DDD e número (10 ou 11 dígitos)."));
    }

    if (request.sexo() == null) {
      erros.add(new ErroCampo("responsavel.sexo", "Informe o sexo do responsável."));
    }

    if (request.email() == null || request.email().isBlank()) {
      erros.add(new ErroCampo("responsavel.email", "Informe o e-mail do responsável."));
    } else if (!EMAIL_PATTERN.matcher(request.email().trim()).matches()
        || request.email().trim().length() > BusinessConstants.EMAIL_MAX_LENGTH) {
      erros.add(new ErroCampo("responsavel.email", "E-mail do responsável inválido."));
    }

    return erros;
  }
}
