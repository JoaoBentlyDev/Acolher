package br.com.consultorio.common.util;

import br.com.consultorio.common.constants.BusinessConstants;

/** Utilitário puro para normalização e validação de telefone brasileiro (DDD + número). */
public final class TelefoneUtils {

  private TelefoneUtils() {}

  /**
   * Remove qualquer caractere não numérico de um telefone.
   *
   * @param telefone Telefone com ou sem máscara.
   * @return String contendo apenas dígitos, ou null se a entrada for null.
   */
  public static String normalizar(String telefone) {
    if (telefone == null) {
      return null;
    }
    return telefone.replaceAll("\\D", "");
  }

  /**
   * Valida se o telefone normalizado possui 10 (fixo) ou 11 (celular) dígitos.
   *
   * @param telefone Telefone com ou sem máscara.
   * @return true se possuir comprimento válido.
   */
  public static boolean isValido(String telefone) {
    String digitos = normalizar(telefone);
    if (digitos == null) {
      return false;
    }
    int length = digitos.length();
    return length >= BusinessConstants.TELEFONE_MIN_DIGITOS
        && length <= BusinessConstants.TELEFONE_MAX_DIGITOS;
  }
}
