package br.com.consultorio.common.util;

import br.com.consultorio.common.constants.BusinessConstants;
import java.time.Clock;
import java.time.LocalDate;
import java.time.Period;

/** Utilitário puro para cálculo de idade e verificação de maioridade usando Clock injetável. */
public final class IdadeUtils {

  private IdadeUtils() {}

  /**
   * Calcula a idade completa em anos na data fornecida pelo Clock.
   *
   * @param dataNascimento Data de nascimento.
   * @param clock Relógio de referência.
   * @return Idade em anos completos.
   * @throws IllegalArgumentException Se a data for nula ou futura.
   */
  public static int calcularAnos(LocalDate dataNascimento, Clock clock) {
    if (dataNascimento == null) {
      throw new IllegalArgumentException("Data de nascimento não pode ser nula.");
    }
    LocalDate hoje = LocalDate.now(clock);
    if (dataNascimento.isAfter(hoje)) {
      throw new IllegalArgumentException("Data de nascimento não pode ser futura.");
    }
    return Period.between(dataNascimento, hoje).getYears();
  }

  /**
   * Indica se a pessoa tem menos de 18 anos completos na data de referência.
   *
   * @param dataNascimento Data de nascimento.
   * @param clock Relógio de referência.
   * @return true se a idade for menor que 18 anos.
   */
  public static boolean isMenorDeIdade(LocalDate dataNascimento, Clock clock) {
    return calcularAnos(dataNascimento, clock) < BusinessConstants.IDADE_MAIORIDADE;
  }
}
