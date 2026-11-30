package br.com.consultorio.common.util;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

class CpfUtilsTest {

  @ParameterizedTest
  @ValueSource(
      strings = {"52998224725", "529.982.247-25", "123.456.789-09", "111.444.777-35", "39053344705"})
  void deveAceitarCpfsValidosComOuSemMascara(String cpf) {
    assertThat(CpfUtils.isValido(cpf)).isTrue();
  }

  @ParameterizedTest
  @ValueSource(
      strings = {
        "",
        "123",
        "111.111.111-11",
        "00000000000",
        "529.982.247-20",
        "529.982.247-05",
        "abcdefghijk"
      })
  void deveRejeitarCpfsInvalidosOuSequenciasRepetidas(String cpf) {
    assertThat(CpfUtils.isValido(cpf)).isFalse();
  }

  @Test
  void deveNormalizarApenasDigitos() {
    assertThat(CpfUtils.normalizar("529.982.247-25")).isEqualTo("52998224725");
    assertThat(CpfUtils.normalizar(null)).isNull();
  }
}
