package com.dulcecapricho.usuario.utils;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;
import jakarta.validation.Constraint;
import jakarta.validation.Payload;

@Target({ ElementType.FIELD })
@Retention(RetentionPolicy.RUNTIME)
@Constraint(validatedBy = ValidacionPassword.class)
public @interface Password {

	String message() default "Formato de contraseña no valido";

	Class<?>[] groups() default {};

	Class<? extends Payload>[] payload() default {};

}
