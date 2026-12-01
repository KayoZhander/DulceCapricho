package cl.dulcecapricho.productos.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "productos")
@Getter
@Setter
@NoArgsConstructor
public class Producto {
	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long idProducto;

	@Column(nullable = false, length = 120)
	private String nombre;

	@Column(nullable = false, length = 1000)
	private String descripcion;

	/** Precio en pesos chilenos (sin decimales). */
	@Column(nullable = false)
	private Integer precio;

	@Enumerated(EnumType.STRING)
	@Column(nullable = false, length = 30)
	private Categoria categoria;

	/**
	 * Link de la imagen. Puede ser un link externo o una ruta propia ("/imagenes/xxxx.jpg")
	 * cuando la imagen se subió por los endpoints de imagen. Puede ser null.
	 */
	@Column(length = 500)
	private String imagen;
}
