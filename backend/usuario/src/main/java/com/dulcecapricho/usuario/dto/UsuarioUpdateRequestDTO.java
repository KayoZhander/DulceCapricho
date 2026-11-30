package com.dulcecapricho.usuario.dto;

import com.dulcecapricho.usuario.utils.NullButNotBlank;
import com.dulcecapricho.usuario.utils.Password;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class UsuarioUpdateRequestDTO {

	@NotBlank
	private String primerNombre;

	@NullButNotBlank
	private String segundoNombre;

	@NotBlank
	private String apellidoPaterno;

	@NotBlank
	private String apellidoMaterno;

	@Email
	@NotBlank
	private String correo;

	@Password
	private String password;

	@NotBlank
	private String direccion;

}
