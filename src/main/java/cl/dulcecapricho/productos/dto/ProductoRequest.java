package cl.dulcecapricho.productos.dto;

import cl.dulcecapricho.productos.model.Categoria;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

/**
 * Cuerpo para crear (POST) o modificar (PUT) un producto.
 * "imagen" es opcional: si es null en un PUT, se conserva la imagen actual;
 * si es un texto vacío, se quita la imagen.
 */
public record ProductoRequest(
	@NotBlank @Size(max = 120) String nombre,
	@NotBlank @Size(max = 1000) String descripcion,
	@NotNull @Positive Integer precio,
	@NotNull Categoria categoria,
	@Size(max = 500) String imagen
) {
}
