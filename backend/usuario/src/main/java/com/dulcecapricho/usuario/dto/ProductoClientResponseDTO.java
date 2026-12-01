package com.dulcecapricho.usuario.dto;

import com.fasterxml.jackson.annotation.JsonAlias;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class ProductoClientResponseDTO {

	@NotNull
	@JsonAlias("id")
	private Long idProducto;

	@NotBlank
	@JsonAlias("imagen")
	private String linkImagen;

	@NotBlank
	@JsonAlias("nombre")
	private String nombreProducto;

	@NotBlank
	@JsonAlias("descripcion")
	private String descripcionProducto;

	@NotBlank
	private String categoria;

	@NotNull
	@Positive
	private Integer precio;

	@NotNull
	@Positive
	@JsonAlias("precioFinal")
	private Integer precioFinal;

	@Min(0)
	@Max(100)
	private Integer descuento;
}
