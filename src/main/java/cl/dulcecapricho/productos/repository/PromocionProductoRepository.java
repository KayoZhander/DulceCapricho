package cl.dulcecapricho.productos.repository;

import java.time.LocalDateTime;
import java.util.Collection;
import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import cl.dulcecapricho.productos.model.PromocionProducto;

public interface PromocionProductoRepository extends JpaRepository<PromocionProducto, Long> {

	/** Mayor descuento vigente de un producto (proyección). */
	interface DescuentoVigente {
		Long getIdProducto();

		Integer getDescuento();
	}

	@Query("""
		select pp.producto.idProducto as idProducto, max(pp.descuento) as descuento
		from PromocionProducto pp
		where pp.promocion.fechaInicio <= :ahora
		  and pp.promocion.fechaFin >= :ahora
		  and pp.producto.idProducto in :ids
		group by pp.producto.idProducto
		""")
	List<DescuentoVigente> descuentosVigentes(@Param("ahora") LocalDateTime ahora, @Param("ids") Collection<Long> ids);

	@Query("""
		select pp from PromocionProducto pp
		join fetch pp.producto
		where pp.promocion.idPromocion in :ids
		order by pp.producto.idProducto
		""")
	List<PromocionProducto> findByPromocionIds(@Param("ids") Collection<Long> ids);

	Optional<PromocionProducto> findByPromocion_IdPromocionAndProducto_IdProducto(Long idPromocion, Long idProducto);

	boolean existsByPromocion_IdPromocionAndProducto_IdProducto(Long idPromocion, Long idProducto);

	@Modifying
	@Query("delete from PromocionProducto pp where pp.promocion.idPromocion = :id")
	void eliminarPorPromocion(@Param("id") Long idPromocion);

	@Modifying
	@Query("delete from PromocionProducto pp where pp.producto.idProducto = :id")
	void eliminarPorProducto(@Param("id") Long idProducto);
}
