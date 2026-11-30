package com.dulcecapricho.usuario.services;

import java.text.Normalizer;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;

import com.dulcecapricho.usuario.dto.AdministradorRegistroRequestDTO;
import com.dulcecapricho.usuario.dto.AdministradorResponseDTO;
import com.dulcecapricho.usuario.exception.BadRequestException;
import com.dulcecapricho.usuario.exception.ConflictException;
import com.dulcecapricho.usuario.exception.NotFoundException;
import com.dulcecapricho.usuario.model.Administrador;
import com.dulcecapricho.usuario.model.Usuario;
import com.dulcecapricho.usuario.repository.AdministradorRepository;
import com.dulcecapricho.usuario.repository.UsuarioRepository;
import com.dulcecapricho.usuario.utils.Auxiliar;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Service
@RequiredArgsConstructor
public class AdministradorService {

	private final AdministradorRepository administradorRepository;
	private final UsuarioRepository usuarioRepository;

	private AdministradorResponseDTO mapToDTO(Administrador administrador) {
		Usuario usuario = administrador.getUsuario();
		AdministradorResponseDTO dto = new AdministradorResponseDTO();
		dto.setIdAdmin(administrador.getIdAdmin());
		dto.setPrimerNombre(usuario != null ? usuario.getPrimerNombre() : null);
		dto.setSegundoNombre(usuario != null ? usuario.getSegundoNombre() : null);
		dto.setApellidoPaterno(usuario != null ? usuario.getApellidoPaterno() : null);
		dto.setApellidoMaterno(usuario != null ? usuario.getApellidoMaterno() : null);
		dto.setCorreo(usuario != null ? usuario.getCorreo() : null);
		dto.setDireccion(usuario != null ? usuario.getDireccion() : null);
		dto.setFechaNacimiento(usuario != null ? usuario.getFechaNacimiento() : null);
		dto.setPuedeGestionarProductos(administrador.getPuedeGestionarProductos());
		dto.setPuedeGestionarUsuarios(administrador.getPuedeGestionarUsuarios());
		dto.setPuedeGestionarAdministradores(administrador.getPuedeGestionarAdministradores());
		dto.setPuedeGestionarPedidos(administrador.getPuedeGestionarPedidos());
		return dto;
	}

	private String normalizarTexto(String texto) {
		if (texto == null)
			return "";
		return Normalizer.normalize(Auxiliar.simplifyString(texto), Normalizer.Form.NFD)
			.replaceAll("\\p{M}", "")
			.toLowerCase();
	}

	private String generarCorreoAdministrador(Usuario usuario) {
		String primerNombre = normalizarTexto(usuario.getPrimerNombre());
		String apellidoPaterno = normalizarTexto(usuario.getApellidoPaterno());
		String apellidoMaterno = normalizarTexto(usuario.getApellidoMaterno());
		String apellido = !apellidoPaterno.isBlank() ? apellidoPaterno : apellidoMaterno;

		if (primerNombre.isBlank() || apellido.isBlank())
			throw new BadRequestException("No se puede generar el correo del administrador con los datos actuales.");

		return primerNombre + "." + apellido + "@dulcecapricho.cl";
	}

	public List<AdministradorResponseDTO> listarAdministradores() {
		return administradorRepository.findAll().stream().map(this::mapToDTO).collect(Collectors.toList());
	}

	public AdministradorResponseDTO registrarAdministrador(Long idUsuario, AdministradorRegistroRequestDTO formulario) {
		if (formulario == null)
			throw new BadRequestException("El formulario no puede ser nulo.");

		Usuario usuario = usuarioRepository.findById(idUsuario)
			.orElseThrow(() -> new NotFoundException("No existe el usuario #" + idUsuario));

		if (administradorRepository.existsById(idUsuario))
			throw new ConflictException("Este usuario ya es administrador.");

		String correoGenerado = generarCorreoAdministrador(usuario);
		if (usuarioRepository.findByCorreo(correoGenerado).filter(u -> !u.getIdUsuario().equals(idUsuario)).isPresent())
			throw new ConflictException("El correo generado ya está registrado.");

		usuario.setCorreo(correoGenerado);
		usuarioRepository.save(usuario);

		Administrador administrador = new Administrador();
		administrador.setIdAdmin(idUsuario);
		administrador.setUsuario(usuario);
		administrador.setPuedeGestionarProductos(formulario.getPuedeGestionarProductos() != null && formulario.getPuedeGestionarProductos());
		administrador.setPuedeGestionarUsuarios(formulario.getPuedeGestionarUsuarios() != null && formulario.getPuedeGestionarUsuarios());
		administrador.setPuedeGestionarAdministradores(formulario.getPuedeGestionarAdministradores() != null && formulario.getPuedeGestionarAdministradores());
		administrador.setPuedeGestionarPedidos(formulario.getPuedeGestionarPedidos() != null && formulario.getPuedeGestionarPedidos());
		log.info("Administrador registrado: {}", administrador);
		return mapToDTO(administradorRepository.save(administrador));
	}

	public Optional<AdministradorResponseDTO> obtenerAdministradorPorId(Long idAdmin) {
		return administradorRepository.findById(idAdmin).map(this::mapToDTO);
	}

	public Optional<AdministradorResponseDTO> actualizarAdministradorPorId(Long idAdmin, AdministradorRegistroRequestDTO formulario) {
		if (formulario == null)
			throw new BadRequestException("El formulario no puede ser nulo.");

		return administradorRepository.findById(idAdmin).map(administrador -> {
			administrador.setPuedeGestionarProductos(formulario.getPuedeGestionarProductos() != null && formulario.getPuedeGestionarProductos());
			administrador.setPuedeGestionarUsuarios(formulario.getPuedeGestionarUsuarios() != null && formulario.getPuedeGestionarUsuarios());
			administrador.setPuedeGestionarAdministradores(formulario.getPuedeGestionarAdministradores() != null && formulario.getPuedeGestionarAdministradores());
			administrador.setPuedeGestionarPedidos(formulario.getPuedeGestionarPedidos() != null && formulario.getPuedeGestionarPedidos());
			log.info("Administrador {} actualizado", idAdmin);
			return mapToDTO(administradorRepository.save(administrador));
		});
	}

	public void eliminarAdministradorPorId(Long idAdmin) {
		if (!administradorRepository.existsById(idAdmin))
			throw new NotFoundException("No existe el administrador #" + idAdmin);
		administradorRepository.deleteById(idAdmin);
		log.info("Administrador {} eliminado", idAdmin);
	}

}
