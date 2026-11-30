package br.com.consultorio.common.util;

import java.text.Normalizer;
import java.util.Locale;

/** Utilitário puro para higienização e normalização de textos para busca sem acentos. */
public final class TextoUtils {

  private TextoUtils() {}

  /**
   * Remove espaços nas extremidades e retorna null caso o resultado fique vazio.
   *
   * @param valor Texto de entrada.
   * @return Texto aparado ou null.
   */
  public static String trimToNull(String valor) {
    if (valor == null) {
      return null;
    }
    String trimmed = valor.trim();
    return trimmed.isEmpty() ? null : trimmed;
  }

  /**
   * Normaliza texto removendo acentos diacríticos e convertendo para minúsculas.
   *
   * @param valor Texto original.
   * @return Texto normalizado para comparação em buscas.
   */
  public static String normalizarParaBusca(String valor) {
    if (valor == null) {
      return "";
    }
    String semAcentos =
        Normalizer.normalize(valor.trim(), Normalizer.Form.NFD)
            .replaceAll("\\p{InCombiningDiacriticalMarks}+", "");
    return semAcentos.toLowerCase(Locale.ROOT);
  }
}
