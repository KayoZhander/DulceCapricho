package com.dulcecapricho.usuario.dto;

import java.time.LocalDate;
import java.time.LocalDateTime;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class AdministradorResponseDTO {

	@NotNull
	private Long idAdmin;

	@NotBlank
	private String primerNombre;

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
	private LocalDateTime fechaContrato;

	@NotNull
	private Boolean puedeGestionarProductos = false;

	@NotNull
	private Boolean puedeGestionarUsuarios = false;

	@NotNull
	private Boolean puedeGestionarAdministradores = false;

	@NotNull
	private Boolean puedeGestionarPedidos = false;

}
