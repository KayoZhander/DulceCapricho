package cl.dulcecapricho.productos.dto;

public record PromocionProductoResponse(
	Long idPromocionProducto,
	Long idProducto,
	String nombreProducto,
	Integer precio,
	Integer descuento,
	Integer precioFinal
) {
}
