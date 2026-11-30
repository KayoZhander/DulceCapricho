package com.dulcecapricho.usuario.utils;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

import jakarta.validation.Constraint;

@Target({ ElementType.FIELD, ElementType.PARAMETER })
@Retention(RetentionPolicy.RUNTIME)
@Constraint(validatedBy = ValidacionEsMayorDe18.class)
public @interface EsMayorDe18 {

	String message() default "Debes ser mayor de 18 para registrarse.";

	Class<?>[] groups() default {};

	Class<?>[] payload() default {};

}
