package com.dulcecapricho.usuario.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.dulcecapricho.usuario.model.Administrador;

public interface AdministradorRepository extends JpaRepository<Administrador, Long> {
}
