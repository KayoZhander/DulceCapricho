package cl.dulcecapricho.productos.service;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import cl.dulcecapricho.productos.dto.ProductoRequest;
import cl.dulcecapricho.productos.dto.ProductoResponse;
import cl.dulcecapricho.productos.exception.ConflictoException;
import cl.dulcecapricho.productos.exception.RecursoNoEncontradoException;
import cl.dulcecapricho.productos.model.Categoria;
import cl.dulcecapricho.productos.model.Producto;
import cl.dulcecapricho.productos.repository.ProductoRepository;
import cl.dulcecapricho.productos.repository.PromocionProductoRepository;
import cl.dulcecapricho.productos.util.Precios;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
@Transactional
public class ProductoService {
	private final ProductoRepository productos;
	private final PromocionProductoRepository promocionProductos;
	private final ImagenService imagenes;

	// ---------- catálogo ----------

	@Transactional(readOnly = true)
	public List<ProductoResponse> listar(Categoria categoria) {
		List<Producto> lista = categoria == null
			? productos.findAll(Sort.by("idProducto"))
			: productos.findByCategoriaOrderByIdProducto(categoria);
		return aRespuestas(lista);
	}

	@Transactional(readOnly = true)
	public ProductoResponse obtener(Long id) {
		return aRespuesta(buscar(id));
	}

	public ProductoResponse crear(ProductoRequest req) {
		Producto p = new Producto();
		copiarDatos(p, req);
		p.setImagen(normalizar(req.imagen()));
		return aRespuesta(productos.save(p));
	}

	public ProductoResponse actualizar(Long id, ProductoRequest req) {
		Producto p = buscar(id);
		copiarDatos(p, req);

		// imagen == null -> no se toca; "" -> se quita; otro valor -> se cambia el link
		if (req.imagen() != null) {
			String anterior = p.getImagen();
			String nueva = normalizar(req.imagen());
			if (anterior != null && !anterior.equals(nueva))
				imagenes.eliminarTrasCommit(anterior);
			p.setImagen(nueva);
		}
		return aRespuesta(p);
	}

	public void eliminar(Long id) {
		Producto p = buscar(id);
		promocionProductos.eliminarPorProducto(id); // saca el producto de todas las promociones
		productos.delete(p);
		imagenes.eliminarTrasCommit(p.getImagen());
	}

	// ---------- imágenes ----------

	/** POST: agrega la imagen. Falla (409) si el producto ya tiene una. */
	public ProductoResponse agregarImagen(Long id, MultipartFile archivo) {
		Producto p = buscar(id);
		if (p.getImagen() != null && !p.getImagen().isBlank())
			throw new ConflictoException(
				"El producto ya tiene una imagen. Usa PUT para reemplazarla o DELETE para quitarla");
		p.setImagen(imagenes.guardar(archivo));
		return aRespuesta(p);
	}

	/** PUT: reemplaza la imagen (o la establece si no tenía) y borra el archivo anterior. */
	public ProductoResponse reemplazarImagen(Long id, MultipartFile archivo) {
		Producto p = buscar(id);
		String anterior = p.getImagen();
		p.setImagen(imagenes.guardar(archivo));
		imagenes.eliminarTrasCommit(anterior);
		return aRespuesta(p);
	}

	/** DELETE: quita la imagen del producto y borra el archivo si era una imagen subida. */
	public ProductoResponse eliminarImagen(Long id) {
		Producto p = buscar(id);
		if (p.getImagen() == null || p.getImagen().isBlank())
			throw new RecursoNoEncontradoException("El producto " + id + " no tiene imagen");
		imagenes.eliminarTrasCommit(p.getImagen());
		p.setImagen(null);
		return aRespuesta(p);
	}

	// ---------- helpers ----------

	private Producto buscar(Long id) {
		return productos.findById(id)
			.orElseThrow(() -> new RecursoNoEncontradoException("No existe el producto con id " + id));
	}

	private void copiarDatos(Producto p, ProductoRequest req) {
		p.setNombre(req.nombre().trim());
		p.setDescripcion(req.descripcion().trim());
		p.setPrecio(req.precio());
		p.setCategoria(req.categoria());
	}

	private String normalizar(String imagen) {
		return imagen == null || imagen.isBlank() ? null : imagen.trim();
	}

	private ProductoResponse aRespuesta(Producto p) {
		return aRespuestas(List.of(p)).get(0);
	}

	/** Una sola consulta trae el descuento vigente de todos los productos de la lista. */
	private List<ProductoResponse> aRespuestas(List<Producto> lista) {
		if (lista.isEmpty())
			return List.of();

		List<Long> ids = lista.stream().map(Producto::getIdProducto).toList();
		Map<Long, Integer> descuentos = new HashMap<>();
		promocionProductos.descuentosVigentes(LocalDateTime.now(), ids)
			.forEach(d -> descuentos.put(d.getIdProducto(), d.getDescuento()));

		return lista.stream().map(p -> {
			int descuento = descuentos.getOrDefault(p.getIdProducto(), 0);
			return new ProductoResponse(
				p.getIdProducto(),
				p.getNombre(),
				p.getDescripcion(),
				p.getPrecio(),
				p.getCategoria(),
				imagenes.resolverUrl(p.getImagen()),
				descuento,
				Precios.conDescuento(p.getPrecio(), descuento));
		}).toList();
	}
}
