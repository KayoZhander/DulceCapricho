package cl.dulcecapricho.productos.dto;

import java.time.LocalDateTime;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

/** Cuerpo para modificar los datos de una promoción (los productos se manejan aparte). */
public record PromocionActualizarRequest(
	@NotBlank @Size(max = 120) String nombrePromocion,
	@NotNull LocalDateTime fechaInicio,
	@NotNull LocalDateTime fechaFin
) {
}
