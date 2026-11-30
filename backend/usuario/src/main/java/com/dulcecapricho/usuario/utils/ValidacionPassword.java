package com.dulcecapricho.usuario.utils;

import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;

public class ValidacionPassword implements ConstraintValidator<Password, String> {

	@Override
	public boolean isValid(String value, ConstraintValidatorContext context) {
		if (value == null)
			return true;
		for (char c : value.toCharArray())
			if (c >= 127)
				return false;
		return true;
	}

}
