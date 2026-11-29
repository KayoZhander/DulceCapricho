package cl.dulcecapricho.productos.controller;

import java.net.URI;
import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import cl.dulcecapricho.productos.dto.DescuentoRequest;
import cl.dulcecapricho.productos.dto.PromocionActualizarRequest;
import cl.dulcecapricho.productos.dto.PromocionProductoRequest;
import cl.dulcecapricho.productos.dto.PromocionRequest;
import cl.dulcecapricho.productos.dto.PromocionResponse;
import cl.dulcecapricho.productos.service.PromocionService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/promociones")
@RequiredArgsConstructor
public class PromocionController {
	private final PromocionService servicio;

	@GetMapping
	public List<PromocionResponse> listar(@RequestParam(defaultValue = "false") boolean vigentes) {
		return servicio.listar(vigentes);
	}

	@GetMapping("/{id}")
	public PromocionResponse obtener(@PathVariable Long id) {
		return servicio.obtener(id);
	}

	@PostMapping
	public ResponseEntity<PromocionResponse> crear(@Valid @RequestBody PromocionRequest req) {
		PromocionResponse creada = servicio.crear(req);
		return ResponseEntity.created(URI.create("/api/promociones/" + creada.idPromocion())).body(creada);
	}

	@PutMapping("/{id}")
	public PromocionResponse actualizar(@PathVariable Long id, @Valid @RequestBody PromocionActualizarRequest req) {
		return servicio.actualizar(id, req);
	}

	@DeleteMapping("/{id}")
	public ResponseEntity<Void> eliminar(@PathVariable Long id) {
		servicio.eliminar(id);
		return ResponseEntity.noContent().build();
	}

	// ---------- productos dentro de la promoción (tabla promocion_producto) ----------

	@PostMapping("/{id}/productos")
	public ResponseEntity<PromocionResponse> agregarProducto(
		@PathVariable Long id, @Valid @RequestBody PromocionProductoRequest req
	) {
		PromocionResponse actualizada = servicio.agregarProducto(id, req);
		return ResponseEntity.created(URI.create("/api/promociones/" + id)).body(actualizada);
	}

	@PutMapping("/{id}/productos/{idProducto}")
	public PromocionResponse cambiarDescuento(
		@PathVariable Long id, @PathVariable Long idProducto, @Valid @RequestBody DescuentoRequest req
	) {
		return servicio.cambiarDescuento(id, idProducto, req);
	}

	@DeleteMapping("/{id}/productos/{idProducto}")
	public PromocionResponse quitarProducto(@PathVariable Long id, @PathVariable Long idProducto) {
		return servicio.quitarProducto(id, idProducto);
	}
}
