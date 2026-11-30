package br.com.consultorio.common.validation;

import br.com.consultorio.common.util.TelefoneUtils;
import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;

/** Implementação da validação Bean Validation para a anotação {@link Telefone}. */
public class TelefoneConstraintValidator implements ConstraintValidator<Telefone, String> {

  @Override
  public boolean isValid(String value, ConstraintValidatorContext context) {
    if (value == null || value.isBlank()) {
      return true;
    }
    return TelefoneUtils.isValido(value);
  }
}
