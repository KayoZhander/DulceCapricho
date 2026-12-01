package com.dulcecapricho.usuario.utils;

import java.time.LocalDate;
import java.time.Period;

import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;

public class ValidacionEsMayorDe18 implements ConstraintValidator<EsMayorDe18, LocalDate> {

	@Override
	public boolean isValid(LocalDate birthDate, ConstraintValidatorContext context) {
		if (birthDate == null)
			return true;
		return Period.between(birthDate, LocalDate.now()).getYears() >= 18;
	}

}
