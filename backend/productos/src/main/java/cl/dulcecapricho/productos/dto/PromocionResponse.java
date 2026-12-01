package cl.dulcecapricho.productos.dto;

import java.time.LocalDateTime;
import java.util.List;

public record PromocionResponse(
	Long idPromocion,
	String nombrePromocion,
	LocalDateTime fechaInicio,
	LocalDateTime fechaFin,
	boolean vigente,
	List<PromocionProductoResponse> productos
) {
}
