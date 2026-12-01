package com.dulcecapricho.usuario.dto;

import com.dulcecapricho.usuario.utils.Password;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class UsuarioLoginRequestDTO {

	@Email
	@NotBlank
	private String correo;

	@NotNull
	@Password
	private String password;

}
