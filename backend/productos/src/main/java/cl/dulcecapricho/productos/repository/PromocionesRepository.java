package cl.dulcecapricho.productos.repository;

import java.time.LocalDateTime;
import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import cl.dulcecapricho.productos.model.Promociones;

public interface PromocionesRepository extends JpaRepository<Promociones, Long> {
	List<Promociones> findAllByOrderByFechaInicioDesc();

	@Query("""
		select p from Promociones p
		where p.fechaInicio <= :ahora and p.fechaFin >= :ahora
		order by p.fechaFin
		""")
	List<Promociones> findVigentes(@Param("ahora") LocalDateTime ahora);
}
