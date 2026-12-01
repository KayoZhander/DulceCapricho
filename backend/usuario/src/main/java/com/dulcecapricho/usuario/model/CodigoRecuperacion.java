package com.dulcecapricho.usuario.model;

import java.time.LocalDateTime;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.MapsId;
import jakarta.persistence.OneToOne;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(name = "codigo_recuperacion")
public class CodigoRecuperacion {

	@Id
	private Long idCodigo;

	@OneToOne(fetch = FetchType.LAZY)
	@MapsId
	@JoinColumn(name = "id_codigo")
	private Usuario usuario;

	@Column(nullable = false)
	private String codigo;

	@Column(nullable = false)
	private String codigoSal;

	@Column(nullable = false)
	private LocalDateTime vencimiento;

	public Long getIdUsuario() {
		return usuario != null ? usuario.getIdUsuario() : null;
	}

}
