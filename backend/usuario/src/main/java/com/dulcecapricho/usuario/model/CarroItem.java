package com.dulcecapricho.usuario.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(name = "carro_item")
public class CarroItem {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long idItem;

	@Column(nullable = false)
	private Long idProducto;

	@ManyToOne
	@JoinColumn(name = "usuario_id_usuario", nullable = false)
	private Usuario usuario;

	public Usuario getIdUsuario() {
		return usuario;
	}

	public void setIdUsuario(Usuario usuario) {
		this.usuario = usuario;
	}

}
