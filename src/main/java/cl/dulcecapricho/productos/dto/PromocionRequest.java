package cl.dulcecapricho.productos.dto;

import java.time.LocalDateTime;
import java.util.List;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

/** Cuerpo para crear una promoción. "productos" es opcional (se pueden agregar después). */
public record PromocionRequest(
	@NotBlank @Size(max = 120) String nombrePromocion,
	@NotNull LocalDateTime fechaInicio,
	@NotNull LocalDateTime fechaFin,
	@Valid List<PromocionProductoRequest> productos
) {
}
