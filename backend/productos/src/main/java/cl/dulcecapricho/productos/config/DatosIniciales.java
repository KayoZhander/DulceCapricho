package cl.dulcecapricho.productos.config;

import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

import cl.dulcecapricho.productos.model.Categoria;
import cl.dulcecapricho.productos.model.Producto;
import cl.dulcecapricho.productos.repository.ProductoRepository;
import lombok.RequiredArgsConstructor;

/** Si la tabla está vacía, carga las 3 tortas que hoy vienen "quemadas" en el front (Torta.mjs). */
@Component
@RequiredArgsConstructor
@ConditionalOnProperty(name = "app.seed", havingValue = "true", matchIfMissing = true)
public class DatosIniciales implements ApplicationRunner {
	private final ProductoRepository productos;

	@Override
	public void run(ApplicationArguments args) {
		if (productos.count() > 0)
			return;

		productos.save(producto("Torta Blueberry", Categoria.Frutales, 15000,
			"Deliciosa torta con relleno de arándanos frescos y crema suave de la casa.",
			"/images/torta-blueberry.png"));
		productos.save(producto("Torta Bizcocho Café", Categoria.Especiales, 18000,
			"Esponjoso bizcocho de café artesanal con suave crema estilo tiramisú.",
			"/images/bizcocho-cafe.webp"));
		productos.save(producto("Mini Pastel Capricho", Categoria.Individuales, 8000,
			"Ideal para regalar o disfrutar un capricho personal en cualquier momento.",
			"/images/capricho.webp"));
	}

	private Producto producto(String nombre, Categoria categoria, int precio, String descripcion, String imagen) {
		Producto p = new Producto();
		p.setNombre(nombre);
		p.setCategoria(categoria);
		p.setPrecio(precio);
		p.setDescripcion(descripcion);
		p.setImagen(imagen);
		return p;
	}
}
