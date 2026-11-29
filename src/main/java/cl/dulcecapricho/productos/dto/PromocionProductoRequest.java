package cl.dulcecapricho.productos.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

public record PromocionProductoRequest(
	@NotNull Long idProducto,
	@NotNull @Min(1) @Max(100) Integer descuento
) {
}
