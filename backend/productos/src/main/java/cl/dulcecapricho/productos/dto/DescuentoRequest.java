package cl.dulcecapricho.productos.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

public record DescuentoRequest(
	@NotNull @Min(1) @Max(100) Integer descuento
) {
}
