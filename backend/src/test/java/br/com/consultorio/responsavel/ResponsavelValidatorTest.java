package br.com.consultorio.responsavel;

import static org.assertj.core.api.Assertions.assertThat;

import br.com.consultorio.common.exception.ErroCampo;
import br.com.consultorio.paciente.Sexo;
import br.com.consultorio.responsavel.dto.ResponsavelRequest;
import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneOffset;
import java.util.List;
import org.junit.jupiter.api.Test;

class ResponsavelValidatorTest {

  private final Clock clockFixo = Clock.fixed(Instant.parse("2026-11-30T12:00:00Z"), ZoneOffset.UTC);
  private final ResponsavelValidator validator = new ResponsavelValidator(clockFixo);

  @Test
  void deveRetornarErroQuandoResponsavelForNulo() {
    List<ErroCampo> erros = validator.validarParaMenor(null);
    assertThat(erros).hasSize(1);
    assertThat(erros.get(0).campo()).isEqualTo("responsavel");
  }

  @Test
  void deveRejeitarResponsavelMenorDeIdadeECpfInvalido() {
    ResponsavelRequest request =
        new ResponsavelRequest(
            "João Menor",
            "111.111.111-11",
            "12.345.678-9",
            LocalDate.of(2010, 5, 10),
            "Rua A, 100",
            "(13) 99999-1234",
            Sexo.MASCULINO,
            "joao@email.com");

    List<ErroCampo> erros = validator.validarParaMenor(request);
    assertThat(erros)
        .extracting(ErroCampo::campo)
        .containsExactlyInAnyOrder("responsavel.cpf", "responsavel.dataNascimento");
  }

  @Test
  void deveAceitarResponsavelValidoEMaiorDeIdade() {
    ResponsavelRequest request =
        new ResponsavelRequest(
            "Fernanda Cristina Monteiro",
            "135.792.468-28",
            "32.918.440-1",
            LocalDate.of(1984, 2, 25),
            "Av. Costa e Silva, 890",
            "(13) 98842-1190",
            Sexo.FEMININO,
            "fernanda@email.com");

    assertThat(validator.validarParaMenor(request)).isEmpty();
  }
}
