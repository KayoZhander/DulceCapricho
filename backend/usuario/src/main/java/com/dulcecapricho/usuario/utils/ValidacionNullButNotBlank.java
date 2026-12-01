package com.dulcecapricho.usuario.utils;

import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;

public class ValidacionNullButNotBlank implements ConstraintValidator<NullButNotBlank, String> {

	@Override
	public boolean isValid(String string, ConstraintValidatorContext context) {
		return string == null || !string.isBlank();
	}

}
