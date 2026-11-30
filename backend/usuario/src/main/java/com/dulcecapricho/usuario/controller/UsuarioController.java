package com.dulcecapricho.usuario.controller;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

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

import com.dulcecapricho.usuario.dto.UsuarioLoginRequestDTO;
import com.dulcecapricho.usuario.dto.UsuarioRegistroRequestDTO;
import com.dulcecapricho.usuario.dto.UsuarioResponseDTO;
import com.dulcecapricho.usuario.dto.UsuarioUpdateRequestDTO;
import com.dulcecapricho.usuario.services.UsuarioService;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/usuarios")
@RequiredArgsConstructor
public class UsuarioController {

	private final UsuarioService usuarioService;

	@GetMapping
	public List<UsuarioResponseDTO>	listarUsuarios() {
		return usuarioService.listarUsuarios();
	}

	@PostMapping
	public ResponseEntity<UsuarioResponseDTO> registrar(@Valid @RequestBody UsuarioRegistroRequestDTO usuario) {
		return ResponseEntity
			.status(HttpStatus.CREATED)
			.body(usuarioService.registrarUsuario(usuario));
	}

	@GetMapping("/{id}")
	public ResponseEntity<UsuarioResponseDTO> obtenerPorId(@PathVariable Long id) {
		return usuarioService.obtenerUsuarioPorId(id)
			.map(ResponseEntity::ok)
			.orElse(ResponseEntity.notFound().build());
	}

	@PutMapping("/{id}")
	public ResponseEntity<UsuarioResponseDTO> actualizarPorId(@PathVariable Long id, @Valid @RequestBody UsuarioUpdateRequestDTO usuario) {
		return usuarioService.actualizarUsuarioPorId(id, usuario)
			.map(ResponseEntity::ok)
			.orElse(ResponseEntity.notFound().build());
	}

	@DeleteMapping("/{id}")
	public ResponseEntity<Void> eliminarPorId(@PathVariable Long id) {
		usuarioService.eliminarUsuarioPorId(id);
		return ResponseEntity.noContent().build();
	}

	@PostMapping("/login")
	public UsuarioResponseDTO login(@Valid @RequestBody UsuarioLoginRequestDTO login) {
		return usuarioService.login(login);
	}
}
