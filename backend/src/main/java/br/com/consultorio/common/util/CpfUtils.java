package br.com.consultorio.common.util;

import br.com.consultorio.common.constants.BusinessConstants;

/** Utilitário puro para normalização e validação de CPF brasileiro. */
public final class CpfUtils {

  private CpfUtils() {}

  /**
   * Remove qualquer caractere não numérico de um CPF.
   *
   * @param cpf CPF com ou sem máscara.
   * @return String contendo apenas dígitos, ou null se a entrada for null.
   */
  public static String normalizar(String cpf) {
    if (cpf == null) {
      return null;
    }
    return cpf.replaceAll("\\D", "");
  }

  /**
   * Verifica se o CPF possui 11 dígitos, não é uma sequência repetida e possui dígitos
   * verificadores válidos.
   *
   * @param cpf CPF com ou sem máscara.
   * @return true se for matematicamente válido.
   */
  public static boolean isValido(String cpf) {
    String digitos = normalizar(cpf);
    if (digitos == null || digitos.length() != BusinessConstants.CPF_DIGITOS) {
      return false;
    }

    if (digitos.chars().distinct().count() == 1) {
      return false;
    }

    int primeiroDigito = calcularDigitoVerificador(digitos, 9, 10);
    if (primeiroDigito != Character.getNumericValue(digitos.charAt(9))) {
      return false;
    }

    int segundoDigito = calcularDigitoVerificador(digitos, 10, 11);
    return segundoDigito == Character.getNumericValue(digitos.charAt(10));
  }

  private static int calcularDigitoVerificador(String digitos, int quantidade, int pesoInicial) {
    int soma = 0;
    for (int i = 0; i < quantidade; i++) {
      soma += Character.getNumericValue(digitos.charAt(i)) * (pesoInicial - i);
    }
    int resto = (soma * 10) % 11;
    return (resto == 10 || resto == 11) ? 0 : resto;
  }
}
