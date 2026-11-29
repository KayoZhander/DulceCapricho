package cl.dulcecapricho.productos.dto;

import cl.dulcecapricho.productos.model.Categoria;

/**
 * Se usa "id" (no "idProducto") para que calce con el modelo Torta del front.
 * "descuento" es el mayor % vigente hoy (0 si no hay) y "precioFinal" ya lo trae aplicado.
 */
public record ProductoResponse(
	Long id,
	String nombre,
	String descripcion,
	Integer precio,
	Categoria categoria,
	String imagen,
	Integer descuento,
	Integer precioFinal
) {
}
