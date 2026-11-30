package com.dulcecapricho.usuario.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.dulcecapricho.usuario.dto.ProductoResponseDTO;
import com.dulcecapricho.usuario.services.CarroItemService;

import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/carrito")
@RequiredArgsConstructor
public class CarroItemController {

	private final CarroItemService carroItemService;

	@GetMapping("/usuarios/{idUsuario}")
	public List<ProductoResponseDTO> listarCarrito(@PathVariable Long idUsuario) {
		return carroItemService.listarProductosEnCarrito(idUsuario);
	}

	@PostMapping("/usuarios/{idUsuario}/productos/{idProducto}")
	public ResponseEntity<ProductoResponseDTO> agregarProducto(
		@PathVariable Long idUsuario,
		@PathVariable Long idProducto
	) {
		return ResponseEntity.status(HttpStatus.CREATED)
			.body(carroItemService.agregarProductoAlCarrito(idUsuario, idProducto));
	}

	@GetMapping("/usuarios/{idUsuario}/productos/{idProducto}")
	public ProductoResponseDTO obtenerProducto(
		@PathVariable Long idUsuario,
		@PathVariable Long idProducto
	) {
		return carroItemService.obtenerProductoEnCarrito(idUsuario, idProducto);
	}

	@DeleteMapping("/usuarios/{idUsuario}/productos/{idProducto}")
	public ResponseEntity<Void> eliminarProducto(
		@PathVariable Long idUsuario,
		@PathVariable Long idProducto
	) {
		carroItemService.eliminarProductoDelCarrito(idUsuario, idProducto);
		return ResponseEntity.noContent().build();
	}

	@DeleteMapping("/usuarios/{idUsuario}")
	public ResponseEntity<Void> vaciarCarrito(@PathVariable Long idUsuario) {
		carroItemService.vaciarCarrito(idUsuario);
		return ResponseEntity.noContent().build();
	}

}
