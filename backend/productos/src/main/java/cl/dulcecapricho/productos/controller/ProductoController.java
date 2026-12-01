package cl.dulcecapricho.productos.controller;

import java.net.URI;
import java.util.List;

import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RequestPart;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import cl.dulcecapricho.productos.dto.ProductoRequest;
import cl.dulcecapricho.productos.dto.ProductoResponse;
import cl.dulcecapricho.productos.model.Categoria;
import cl.dulcecapricho.productos.service.ProductoService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/productos")
@RequiredArgsConstructor
public class ProductoController {
	private final ProductoService servicio;

	@GetMapping
	public List<ProductoResponse> listar(@RequestParam(required = false) Categoria categoria) {
		return servicio.listar(categoria);
	}

	@GetMapping("/{id}")
	public ProductoResponse obtener(@PathVariable Long id) {
		return servicio.obtener(id);
	}

	@PostMapping
	public ResponseEntity<ProductoResponse> crear(@Valid @RequestBody ProductoRequest req) {
		ProductoResponse creado = servicio.crear(req);
		return ResponseEntity.created(URI.create("/api/productos/" + creado.id())).body(creado);
	}

	@PutMapping("/{id}")
	public ProductoResponse actualizar(@PathVariable Long id, @Valid @RequestBody ProductoRequest req) {
		return servicio.actualizar(id, req);
	}

	@DeleteMapping("/{id}")
	public ResponseEntity<Void> eliminar(@PathVariable Long id) {
		servicio.eliminar(id);
		return ResponseEntity.noContent().build();
	}

	// ---------- imagen del producto (multipart/form-data, campo "archivo") ----------

	@PostMapping(path = "/{id}/imagen", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
	public ResponseEntity<ProductoResponse> agregarImagen(
		@PathVariable Long id, @RequestPart("archivo") MultipartFile archivo
	) {
		ProductoResponse actualizado = servicio.agregarImagen(id, archivo);
		return ResponseEntity.created(URI.create("/api/productos/" + id)).body(actualizado);
	}

	@PutMapping(path = "/{id}/imagen", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
	public ProductoResponse reemplazarImagen(
		@PathVariable Long id, @RequestPart("archivo") MultipartFile archivo
	) {
		return servicio.reemplazarImagen(id, archivo);
	}

	@DeleteMapping("/{id}/imagen")
	public ProductoResponse eliminarImagen(@PathVariable Long id) {
		return servicio.eliminarImagen(id);
	}
}
