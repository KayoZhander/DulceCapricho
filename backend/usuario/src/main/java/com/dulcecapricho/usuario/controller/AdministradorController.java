package com.dulcecapricho.usuario.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.dulcecapricho.usuario.dto.AdministradorRegistroRequestDTO;
import com.dulcecapricho.usuario.dto.AdministradorResponseDTO;
import com.dulcecapricho.usuario.services.AdministradorService;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/admins")
@RequiredArgsConstructor
public class AdministradorController {

	private final AdministradorService administradorService;

	@GetMapping
	public List<AdministradorResponseDTO> listarAdministradores() {
		return administradorService.listarAdministradores();
	}

	@PostMapping("/{idUsuario}")
	public ResponseEntity<AdministradorResponseDTO> registrarAdministrador(
		@PathVariable Long idUsuario,
		@Valid @RequestBody AdministradorRegistroRequestDTO formulario
	) {
		return ResponseEntity.status(HttpStatus.CREATED)
			.body(administradorService.registrarAdministrador(idUsuario, formulario));
	}

	@GetMapping("/{idAdmin}")
	public ResponseEntity<AdministradorResponseDTO> obtenerAdministrador(@PathVariable Long idAdmin) {
		return administradorService.obtenerAdministradorPorId(idAdmin)
			.map(ResponseEntity::ok)
			.orElse(ResponseEntity.notFound().build());
	}

	@PutMapping("/{idAdmin}")
	public ResponseEntity<AdministradorResponseDTO> actualizarAdministrador(
		@PathVariable Long idAdmin,
		@Valid @RequestBody AdministradorRegistroRequestDTO formulario
	) {
		return administradorService.actualizarAdministradorPorId(idAdmin, formulario)
			.map(ResponseEntity::ok)
			.orElse(ResponseEntity.notFound().build());
	}

	@DeleteMapping("/{idAdmin}")
	public ResponseEntity<Void> eliminarAdministrador(@PathVariable Long idAdmin) {
		administradorService.eliminarAdministradorPorId(idAdmin);
		return ResponseEntity.noContent().build();
	}

}
