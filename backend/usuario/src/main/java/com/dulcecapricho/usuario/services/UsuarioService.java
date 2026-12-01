package com.dulcecapricho.usuario.services;

import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;

import com.dulcecapricho.usuario.dto.UsuarioLoginRequestDTO;
import com.dulcecapricho.usuario.dto.UsuarioRegistroRequestDTO;
import com.dulcecapricho.usuario.dto.UsuarioResponseDTO;
import com.dulcecapricho.usuario.dto.UsuarioUpdateRequestDTO;
import com.dulcecapricho.usuario.exception.BadRequestException;
import com.dulcecapricho.usuario.exception.ConflictException;
import com.dulcecapricho.usuario.exception.NotFoundException;
import com.dulcecapricho.usuario.exception.ValidationException;
import com.dulcecapricho.usuario.model.Usuario;
import com.dulcecapricho.usuario.repository.UsuarioRepository;
import com.dulcecapricho.usuario.utils.Auxiliar;
import com.dulcecapricho.usuario.utils.Limites;
import com.dulcecapricho.usuario.utils.PasswordHasher;
import com.dulcecapricho.usuario.utils.PasswordHasher.HashedPassword;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Service
@RequiredArgsConstructor
public class UsuarioService {

	private final UsuarioRepository usuarioRepository;

	private UsuarioResponseDTO mapToDTO(Usuario usuario) {
		UsuarioResponseDTO dto = new UsuarioResponseDTO();
		dto.setIdUsuario(usuario.getIdUsuario());
		dto.setPrimerNombre(usuario.getPrimerNombre());
		dto.setSegundoNombre(usuario.getSegundoNombre());
		dto.setApellidoPaterno(usuario.getApellidoPaterno());
		dto.setApellidoMaterno(usuario.getApellidoMaterno());
		dto.setCorreo(usuario.getCorreo());
		dto.setDireccion(usuario.getDireccion());
		dto.setFechaNacimiento(usuario.getFechaNacimiento());
		return dto;
	}

	private void validarFormularioRegistro(UsuarioRegistroRequestDTO formulario) {
		if (formulario == null)
			throw new BadRequestException("El formulario no puede ser nulo.");

		List<String> subErrors = new ArrayList<>();
		String primerNombre = Auxiliar.simplifyString(formulario.getPrimerNombre());
		String segundoNombre = formulario.getSegundoNombre() == null ? null : Auxiliar.simplifyString(formulario.getSegundoNombre());
		String apellidoPaterno = Auxiliar.simplifyString(formulario.getApellidoPaterno());
		String apellidoMaterno = Auxiliar.simplifyString(formulario.getApellidoMaterno());
		String correo = formulario.getCorreo() == null ? "" : formulario.getCorreo().trim().toLowerCase();
		String direccion = Auxiliar.simplifyString(formulario.getDireccion());
		String password = formulario.getPassword() == null ? "" : formulario.getPassword();

		if (primerNombre.isBlank() || primerNombre.length() < Limites.NOMBRE_MIN || primerNombre.length() > Limites.NOMBRE_MAX)
			subErrors.add("El primer nombre debe tener entre " + Limites.NOMBRE_MIN + " y " + Limites.NOMBRE_MAX + " caracteres.");

		if (segundoNombre != null && !segundoNombre.isBlank() && (segundoNombre.length() < Limites.NOMBRE_MIN || segundoNombre.length() > Limites.NOMBRE_MAX))
			subErrors.add("El segundo nombre debe tener entre " + Limites.NOMBRE_MIN + " y " + Limites.NOMBRE_MAX + " caracteres.");

		if (apellidoPaterno.isBlank() || apellidoPaterno.length() < Limites.NOMBRE_MIN || apellidoPaterno.length() > Limites.NOMBRE_MAX)
			subErrors.add("El apellido paterno debe tener entre " + Limites.NOMBRE_MIN + " y " + Limites.NOMBRE_MAX + " caracteres.");

		if (apellidoMaterno.isBlank() || apellidoMaterno.length() < Limites.NOMBRE_MIN || apellidoMaterno.length() > Limites.NOMBRE_MAX)
			subErrors.add("El apellido materno debe tener entre " + Limites.NOMBRE_MIN + " y " + Limites.NOMBRE_MAX + " caracteres.");

		if (correo.isBlank() || correo.length() > Limites.CORREO_MAX || !correo.matches("^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+[.][A-Za-z]{2,}$"))
			subErrors.add("El correo no es válido.");

		if (password.isBlank() || password.length() < Limites.PASSWORD_MIN || password.length() > Limites.PASSWORD_MAX)
			subErrors.add("La contraseña debe tener entre " + Limites.PASSWORD_MIN + " y " + Limites.PASSWORD_MAX + " caracteres.");

		if (direccion.isBlank() || direccion.length() > Limites.DIRECCION_MAX)
			subErrors.add("La dirección no es válida.");

		if (formulario.getFechaNacimiento() == null)
			subErrors.add("La fecha de nacimiento es obligatoria.");

		if (!subErrors.isEmpty())
			throw new ValidationException("Se encontraron errores de validación.", subErrors);
	}

	public List<UsuarioResponseDTO> listarUsuarios() {
		return usuarioRepository
			.findAll()
			.stream()
			.map(u -> mapToDTO(u))
			.collect(Collectors.toList());
	}

	public UsuarioResponseDTO registrarUsuario(UsuarioRegistroRequestDTO usuario) {
		validarFormularioRegistro(usuario);

		String correo = usuario.getCorreo().trim().toLowerCase();
		if (usuarioRepository.findByCorreo(correo).isPresent())
			throw new ConflictException("Este correo ya esta registrado.");

		String passwordString = usuario.getPassword();
		HashedPassword password = PasswordHasher.hashAndBuildPassword(passwordString);
		Usuario u = new Usuario(
			null,
			usuario.getPrimerNombre(),
			usuario.getSegundoNombre(),
			usuario.getApellidoPaterno(),
			usuario.getApellidoMaterno(),
			correo,
			password.hashBytesString(),
			password.saltBytesString(),
			usuario.getDireccion(),
			usuario.getFechaNacimiento(),
			LocalDateTime.now(ZoneId.of("UTC")),
			null
		);
		log.info("Usuario registrado: {}", u);
		return mapToDTO(usuarioRepository.save(u));
	}

	public Optional<UsuarioResponseDTO> obtenerUsuarioPorId(Long id) {
		return usuarioRepository.findById(id)
			.map(this::mapToDTO)
			.or(() -> {
				throw new NotFoundException("No existe el usuario " + id);
			});
	}

	public Optional<UsuarioResponseDTO> actualizarUsuarioPorId(Long id, UsuarioUpdateRequestDTO usuario) {
		var nuevo = usuarioRepository.findById(id).map(u -> {
			u.setPrimerNombre(usuario.getPrimerNombre());
			u.setSegundoNombre(usuario.getSegundoNombre());
			u.setApellidoPaterno(usuario.getApellidoPaterno());
			u.setApellidoMaterno(usuario.getApellidoMaterno());
			u.setCorreo(usuario.getCorreo());
			var hashed = PasswordHasher.hashAndBuildPassword(usuario.getPassword());
			u.setDireccion(usuario.getDireccion());
			u.setPassword(hashed.hashBytesString());
			u.setPasswordSal(hashed.saltBytesString());
			return mapToDTO(usuarioRepository.save(u));
		});
		if (nuevo.isEmpty())
			throw new NotFoundException("No existe el usuario #" + id);
		log.info("Usuario {} actualizado", id);
		return nuevo;
	}

	public void eliminarUsuarioPorId(Long id) {
		if (!usuarioRepository.existsById(id))
			throw new NotFoundException("No existe el usuario #" + id);
		usuarioRepository.deleteById(id);
		log.info("Usuario {} eliminado", id);
	}

	public UsuarioResponseDTO login(UsuarioLoginRequestDTO login) {
		if (login == null || login.getCorreo() == null || login.getPassword() == null)
			throw new BadRequestException("Las credenciales son obligatorias.");

		String correo = login.getCorreo().trim().toLowerCase();
		Usuario usuario = usuarioRepository.findByCorreo(correo)
			.orElseThrow(() -> new NotFoundException("Correo o contraseña incorrectos."));

		byte[] hash = java.util.HexFormat.of().parseHex(usuario.getPassword());
		byte[] salt = java.util.HexFormat.of().parseHex(usuario.getPasswordSal());
		boolean valido = PasswordHasher.verifyPassword(login.getPassword(), salt, hash);
		if (!valido)
			throw new BadRequestException("Correo o contraseña incorrectos.");

		return mapToDTO(usuario);
	}

}
