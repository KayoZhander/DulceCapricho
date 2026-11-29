package cl.dulcecapricho.productos.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(
	name = "promocion_producto",
	// un producto no puede estar dos veces en la misma promoción
	uniqueConstraints = @UniqueConstraint(columnNames = { "id_promocion", "id_producto" })
)
@Getter
@Setter
@NoArgsConstructor
public class PromocionProducto {
	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long idPromocionProducto;

	@ManyToOne(optional = false, fetch = FetchType.LAZY)
	@JoinColumn(name = "id_promocion", nullable = false)
	private Promociones promocion;

	@ManyToOne(optional = false, fetch = FetchType.LAZY)
	@JoinColumn(name = "id_producto", nullable = false)
	private Producto producto;

	/** Porcentaje de descuento (1 a 100). */
	@Min(1)
	@Max(100)
	@Column(nullable = false)
	private Integer descuento;
}
