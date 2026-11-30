package com.dulcecapricho.usuario.model;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(name = "usuarios")
public class Usuario {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long idUsuario;

	@Column(nullable = false)
	private String primerNombre;

	@Column
	private String segundoNombre;

	@Column(nullable = false)
	private String apellidoPaterno;

	@Column(nullable = false)
	private String apellidoMaterno;

	@Column(nullable = false, unique = true)
	private String correo;

	@Column(nullable = false)
	private String password;

	@Column(nullable = false)
	private String passwordSal;

	@Column(nullable = false)
	private String direccion;

	@Column(nullable = false)
	private LocalDate fechaNacimiento;

	@Column(nullable = false)
	private LocalDateTime fechaRegistro;

	@OneToMany(mappedBy = "usuario")
	private List<CarroItem> carroItems;

}
