package com.dulcecapricho.usuario.dto;

import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class AdministradorRegistroRequestDTO {

	@NotNull
	private Boolean puedeGestionarProductos = false;

	@NotNull
	private Boolean puedeGestionarUsuarios = false;

	@NotNull
	private Boolean puedeGestionarAdministradores = false;

	@NotNull
	private Boolean puedeGestionarPedidos = false;

}
