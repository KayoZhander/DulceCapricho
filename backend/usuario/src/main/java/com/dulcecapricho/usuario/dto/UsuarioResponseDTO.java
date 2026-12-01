package com.dulcecapricho.usuario.dto;

import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

import java.time.LocalDate;
import java.time.LocalDateTime;

import com.dulcecapricho.usuario.utils.NullButNotBlank;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class UsuarioResponseDTO {

	@NotNull
	private Long idUsuario;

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

	@NotBlank
	private String direccion;

	@NotNull
	private LocalDate fechaNacimiento;

	@NotNull
	private LocalDateTime fechaRegistro;

}
