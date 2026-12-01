package com.dulcecapricho.usuario.dto;

import java.time.LocalDate;

import com.dulcecapricho.usuario.utils.EsMayorDe18;
import com.dulcecapricho.usuario.utils.NullButNotBlank;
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
public class UsuarioRegistroRequestDTO {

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

	@NotNull
	@Password
	private String password;

	@NotBlank
	private String direccion;

	@NotNull
	@EsMayorDe18
	private LocalDate fechaNacimiento;

}
