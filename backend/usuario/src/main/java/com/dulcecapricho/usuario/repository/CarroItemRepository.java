package com.dulcecapricho.usuario.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.dulcecapricho.usuario.model.CarroItem;

public interface CarroItemRepository extends JpaRepository<CarroItem, Long> {

	List<CarroItem> findByUsuario_IdUsuario(Long idUsuario);

	List<CarroItem> findByIdUsuario_IdUsuario(Long idUsuario);

	Optional<CarroItem> findByUsuario_IdUsuarioAndIdProducto(Long idUsuario, Long idProducto);

	Optional<CarroItem> findByIdUsuario_IdUsuarioAndIdProducto(Long idUsuario, Long idProducto);

	List<CarroItem> findAllByUsuario_IdUsuarioAndIdProducto(Long idUsuario, Long idProducto);

	void deleteByUsuario_IdUsuario(Long idUsuario);
}
