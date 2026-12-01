package com.dulcecapricho.usuario.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.dulcecapricho.usuario.dto.CodigoRecuperacionResponseDTO;
import com.dulcecapricho.usuario.services.CodigoRecuperacionService;

import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/codigos-recuperacion")
@RequiredArgsConstructor
public class CodigoRecuperacionController {

	private final CodigoRecuperacionService codigoRecuperacionService;

	@GetMapping
	public List<CodigoRecuperacionResponseDTO> listarCodigosRecuperacion() {
		return codigoRecuperacionService.listarCodigosRecuperacion();
	}

	@GetMapping("/{idCodigo}")
	public ResponseEntity<CodigoRecuperacionResponseDTO> obtenerPorId(@PathVariable Long idCodigo) {
		return codigoRecuperacionService.obtenerCodigoRecuperacionPorId(idCodigo)
			.map(ResponseEntity::ok)
			.orElse(ResponseEntity.notFound().build());
	}

	@GetMapping("/usuarios/{idUsuario}")
	public ResponseEntity<CodigoRecuperacionResponseDTO> obtenerMasRecientePorUsuario(@PathVariable Long idUsuario) {
		return codigoRecuperacionService.obtenerCodigoRecuperacionPorUsuario(idUsuario)
			.map(ResponseEntity::ok)
			.orElse(ResponseEntity.notFound().build());
	}

	@PostMapping("/usuarios/{idUsuario}")
	public ResponseEntity<CodigoRecuperacionResponseDTO> generar(@PathVariable Long idUsuario) {
		return ResponseEntity.status(HttpStatus.CREATED)
			.body(codigoRecuperacionService.generarCodigoRecuperacion(idUsuario));
	}

	@PostMapping("/usuarios/{idUsuario}/validar")
	public ResponseEntity<Boolean> validar(
		@PathVariable Long idUsuario,
		@RequestParam String codigo
	) {
		return ResponseEntity.ok(codigoRecuperacionService.validarCodigoRecuperacion(idUsuario, codigo));
	}

	@DeleteMapping("/usuarios/{idUsuario}")
	public ResponseEntity<Void> eliminar(@PathVariable Long idUsuario) {
		codigoRecuperacionService.eliminarCodigoRecuperacion(idUsuario);
		return ResponseEntity.noContent().build();
	}

}
