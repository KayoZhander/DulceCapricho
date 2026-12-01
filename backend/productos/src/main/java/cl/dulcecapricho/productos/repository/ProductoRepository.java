package cl.dulcecapricho.productos.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import cl.dulcecapricho.productos.model.Categoria;
import cl.dulcecapricho.productos.model.Producto;

public interface ProductoRepository extends JpaRepository<Producto, Long> {
	List<Producto> findByCategoriaOrderByIdProducto(Categoria categoria);
}
