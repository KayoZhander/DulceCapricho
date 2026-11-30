package com.dulcecapricho.usuario.exception;

import java.util.List;

public class ValidationException extends BadRequestException {

	private final List<String> subErrors;

	public ValidationException(String message, List<String> subErrors) {
		super(message);
		this.subErrors = List.copyOf(subErrors);
	}

	public List<String> getSubErrors() {
		return subErrors;
	}

}
