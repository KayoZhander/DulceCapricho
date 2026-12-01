package com.dulcecapricho.usuario.services;

import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.ThreadLocalRandom;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;

import com.dulcecapricho.usuario.dto.CodigoRecuperacionResponseDTO;
import com.dulcecapricho.usuario.exception.BadRequestException;
import com.dulcecapricho.usuario.exception.NotFoundException;
import com.dulcecapricho.usuario.model.CodigoRecuperacion;
import com.dulcecapricho.usuario.model.Usuario;
import com.dulcecapricho.usuario.repository.CodigoRecuperacionRepository;
import com.dulcecapricho.usuario.repository.UsuarioRepository;
import com.dulcecapricho.usuario.utils.PasswordHasher;
import com.dulcecapricho.usuario.utils.PasswordHasher.HashedPassword;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Service
@RequiredArgsConstructor
public class CodigoRecuperacionService {

	private final CodigoRecuperacionRepository codigoRecuperacionRepository;
	private final UsuarioRepository usuarioRepository;

	private LocalDateTime utcNow() {
		return LocalDateTime.now(ZoneId.of("UTC"));
	}

	private String generarCodigoPlano() {
		int codigo = ThreadLocalRandom.current().nextInt(1, 1_000_000);
		return String.format("%06d", codigo);
	}

	private byte[] hexToBytes(String hex) {
		if (hex == null || hex.isBlank())
			return new byte[0];
		int length = hex.length() / 2;
		byte[] bytes = new byte[length];
		for (int i = 0; i < length; i++) {
			bytes[i] = (byte) Integer.parseInt(hex.substring(i * 2, i * 2 + 2), 16);
		}
		return bytes;
	}

	private CodigoRecuperacionResponseDTO mapToDTO(CodigoRecuperacion codigoRecuperacion) {
		CodigoRecuperacionResponseDTO dto = new CodigoRecuperacionResponseDTO();
		dto.setIdCodigo(codigoRecuperacion.getIdCodigo());
		dto.setIdUsuario(codigoRecuperacion.getIdUsuario());
		dto.setVencimiento(codigoRecuperacion.getVencimiento());
		return dto;
	}

	public List<CodigoRecuperacionResponseDTO> listarCodigosRecuperacion() {
		return codigoRecuperacionRepository.findAll().stream().map(this::mapToDTO).collect(Collectors.toList());
	}

	public Optional<CodigoRecuperacionResponseDTO> obtenerCodigoRecuperacionPorId(Long idCodigo) {
		return codigoRecuperacionRepository.findById(idCodigo).map(this::mapToDTO);
	}

	public Optional<CodigoRecuperacionResponseDTO> obtenerCodigoRecuperacionPorUsuario(Long idUsuario) {
		return codigoRecuperacionRepository.findByUsuario_IdUsuario(idUsuario).map(this::mapToDTO);
	}

	public CodigoRecuperacionResponseDTO generarCodigoRecuperacion(Long idUsuario) {
		Usuario usuario = usuarioRepository.findById(idUsuario)
			.orElseThrow(() -> new NotFoundException("No existe el usuario " + idUsuario));

		String codigoPlano = generarCodigoPlano();
		HashedPassword hashed = PasswordHasher.hashAndBuildPassword(codigoPlano);
		LocalDateTime vencimiento = utcNow().plusMinutes(30);

		CodigoRecuperacion codigoRecuperacion = codigoRecuperacionRepository.findByUsuario_IdUsuario(idUsuario)
			.orElse(new CodigoRecuperacion());
		codigoRecuperacion.setIdCodigo(idUsuario);
		codigoRecuperacion.setUsuario(usuario);
		codigoRecuperacion.setCodigo(hashed.hashBytesString());
		codigoRecuperacion.setCodigoSal(hashed.saltBytesString());
		codigoRecuperacion.setVencimiento(vencimiento);

		log.info("Código de recuperación generado para el usuario {} con vencimiento {}", idUsuario, vencimiento);
		return mapToDTO(codigoRecuperacionRepository.save(codigoRecuperacion));
	}

	public boolean validarCodigoRecuperacion(Long idUsuario, String codigoIngresado) {
		CodigoRecuperacion codigoRecuperacion = codigoRecuperacionRepository.findByUsuario_IdUsuario(idUsuario)
			.orElseThrow(() -> new NotFoundException("No existe un código de recuperación activo para el usuario " + idUsuario));

		if (codigoRecuperacion.getVencimiento().isBefore(utcNow())) {
			throw new BadRequestException("El código de recuperación ha expirado.");
		}

		boolean valido = PasswordHasher.verifyPassword(
			codigoIngresado,
			hexToBytes(codigoRecuperacion.getCodigoSal()),
			hexToBytes(codigoRecuperacion.getCodigo())
		);
		if (valido) {
			log.info("Código de recuperación validado correctamente para el usuario {}", idUsuario);
		}
		return valido;
	}

	public Optional<CodigoRecuperacionResponseDTO> actualizarCodigoRecuperacion(Long idUsuario) {
		return Optional.of(generarCodigoRecuperacion(idUsuario));
	}

	public void eliminarCodigoRecuperacion(Long idUsuario) {
		CodigoRecuperacion codigoRecuperacion = codigoRecuperacionRepository.findByUsuario_IdUsuario(idUsuario)
			.orElseThrow(() -> new NotFoundException("No existe un código de recuperación para el usuario " + idUsuario));
		codigoRecuperacionRepository.delete(codigoRecuperacion);
		log.info("Código de recuperación eliminado para el usuario {}", idUsuario);
	}

}
