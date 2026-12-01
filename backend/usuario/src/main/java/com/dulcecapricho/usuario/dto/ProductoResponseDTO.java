package com.dulcecapricho.usuario.dto;

import jakarta.annotation.PostConstruct;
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
public class ProductoResponseDTO {

	@NotNull
	private Long idProducto;

	@NotBlank
	private String linkImagen;

	@NotBlank
	private String nombreProducto;

	@NotBlank
	private String descripcionProducto;

	@NotBlank
	private String categoria;

	@NotNull
	@Positive
	private Integer cantidad;

	@NotNull
	@Min(0)
	@Max(100)
	private Integer descuento;

	@NotNull
	@Positive
	private Integer precioBase;

	@NotNull
	@Positive
	private Integer precioFinal;

	@NotNull
	@Positive
	private Integer precioSumatoria;

}
