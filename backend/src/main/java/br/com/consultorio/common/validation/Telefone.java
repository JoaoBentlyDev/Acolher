package br.com.consultorio.common.validation;

import jakarta.validation.Constraint;
import jakarta.validation.Payload;
import java.lang.annotation.Documented;
import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/** Valida que o telefone possui 10 ou 11 dígitos após normalização. */
@Documented
@Constraint(validatedBy = TelefoneConstraintValidator.class)
@Target({ElementType.FIELD, ElementType.PARAMETER})
@Retention(RetentionPolicy.RUNTIME)
public @interface Telefone {

  String message() default "Telefone inválido. Informe DDD e número (10 ou 11 dígitos).";

  Class<?>[] groups() default {};

  Class<? extends Payload>[] payload() default {};
}
