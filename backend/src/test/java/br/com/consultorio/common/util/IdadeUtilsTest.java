package br.com.consultorio.common.util;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneOffset;
import org.junit.jupiter.api.Test;

class IdadeUtilsTest {

  private final Clock clockFixo = Clock.fixed(Instant.parse("2026-11-30T12:00:00Z"), ZoneOffset.UTC);

  @Test
  void deveConsiderarMaiorDeIdadeNoDiaDoAniversarioDe18Anos() {
    LocalDate nascimento = LocalDate.of(2008, 11, 30);
    assertThat(IdadeUtils.calcularAnos(nascimento, clockFixo)).isEqualTo(18);
    assertThat(IdadeUtils.isMenorDeIdade(nascimento, clockFixo)).isFalse();
  }

  @Test
  void deveConsiderarMenorDeIdadeUmDiaAntesDeCompletar18Anos() {
    LocalDate nascimento = LocalDate.of(2008, 12, 1);
    assertThat(IdadeUtils.calcularAnos(nascimento, clockFixo)).isEqualTo(17);
    assertThat(IdadeUtils.isMenorDeIdade(nascimento, clockFixo)).isTrue();
  }

  @Test
  void deveCalcularZeroAnosParaMenorDeUmAno() {
    LocalDate nascimento = LocalDate.of(2026, 5, 10);
    assertThat(IdadeUtils.calcularAnos(nascimento, clockFixo)).isZero();
    assertThat(IdadeUtils.isMenorDeIdade(nascimento, clockFixo)).isTrue();
  }

  @Test
  void deveLancarExcecaoParaDataFutura() {
    LocalDate dataFutura = LocalDate.of(2026, 12, 1);
    assertThatThrownBy(() -> IdadeUtils.calcularAnos(dataFutura, clockFixo))
        .isInstanceOf(IllegalArgumentException.class);
  }
}
