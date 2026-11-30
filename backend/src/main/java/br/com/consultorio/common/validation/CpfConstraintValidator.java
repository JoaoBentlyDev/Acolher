package br.com.consultorio.common.validation;

import br.com.consultorio.common.util.CpfUtils;
import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;

/** Implementação da validação Bean Validation para a anotação {@link Cpf}. */
public class CpfConstraintValidator implements ConstraintValidator<Cpf, String> {

  @Override
  public boolean isValid(String value, ConstraintValidatorContext context) {
    if (value == null || value.isBlank()) {
      return true;
    }
    return CpfUtils.isValido(value);
  }
}
