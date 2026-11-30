package com.dulcecapricho.usuario.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.dulcecapricho.usuario.model.CodigoRecuperacion;

public interface CodigoRecuperacionRepository extends JpaRepository<CodigoRecuperacion, Long> {
	Optional<CodigoRecuperacion> findByUsuario_IdUsuario(Long idUsuario);
	boolean existsByUsuario_IdUsuario(Long idUsuario);
}
