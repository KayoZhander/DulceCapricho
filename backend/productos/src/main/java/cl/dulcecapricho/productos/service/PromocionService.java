package cl.dulcecapricho.productos.service;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import cl.dulcecapricho.productos.dto.DescuentoRequest;
import cl.dulcecapricho.productos.dto.PromocionActualizarRequest;
import cl.dulcecapricho.productos.dto.PromocionProductoRequest;
import cl.dulcecapricho.productos.dto.PromocionProductoResponse;
import cl.dulcecapricho.productos.dto.PromocionRequest;
import cl.dulcecapricho.productos.dto.PromocionResponse;
import cl.dulcecapricho.productos.exception.ConflictoException;
import cl.dulcecapricho.productos.exception.RecursoNoEncontradoException;
import cl.dulcecapricho.productos.exception.SolicitudInvalidaException;
import cl.dulcecapricho.productos.model.Producto;
import cl.dulcecapricho.productos.model.PromocionProducto;
import cl.dulcecapricho.productos.model.Promociones;
import cl.dulcecapricho.productos.repository.ProductoRepository;
import cl.dulcecapricho.productos.repository.PromocionProductoRepository;
import cl.dulcecapricho.productos.repository.PromocionesRepository;
import cl.dulcecapricho.productos.util.Precios;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
@Transactional
public class PromocionService {
	private final PromocionesRepository promociones;
	private final PromocionProductoRepository promocionProductos;
	private final ProductoRepository productos;

	// ---------- promociones ----------

	@Transactional(readOnly = true)
	public List<PromocionResponse> listar(boolean soloVigentes) {
		List<Promociones> lista = soloVigentes
			? promociones.findVigentes(LocalDateTime.now())
			: promociones.findAllByOrderByFechaInicioDesc();
		if (lista.isEmpty())
			return List.of();

		// una sola consulta para los productos de todas las promociones
		Map<Long, List<PromocionProducto>> itemsPorPromocion = promocionProductos
			.findByPromocionIds(lista.stream().map(Promociones::getIdPromocion).toList())
			.stream()
			.collect(Collectors.groupingBy(pp -> pp.getPromocion().getIdPromocion()));

		return lista.stream()
			.map(p -> aRespuesta(p, itemsPorPromocion.getOrDefault(p.getIdPromocion(), List.of())))
			.toList();
	}

	@Transactional(readOnly = true)
	public PromocionResponse obtener(Long id) {
		return respuesta(buscar(id));
	}

	public PromocionResponse crear(PromocionRequest req) {
		validarFechas(req.fechaInicio(), req.fechaFin());
		if (!req.fechaFin().isAfter(LocalDateTime.now()))
			throw new SolicitudInvalidaException("fechaFin debe ser una fecha futura");

		List<PromocionProductoRequest> pedidos = req.productos() == null ? List.of() : req.productos();
		Map<Long, Producto> existentes = cargarProductos(pedidos);

		Promociones promo = new Promociones();
		promo.setNombrePromocion(req.nombrePromocion().trim());
		promo.setFechaInicio(req.fechaInicio());
		promo.setFechaFin(req.fechaFin());
		promo = promociones.save(promo);

		List<PromocionProducto> items = new ArrayList<>();
		for (PromocionProductoRequest pedido : pedidos)
			items.add(nuevoItem(promo, existentes.get(pedido.idProducto()), pedido.descuento()));
		promocionProductos.saveAll(items);

		return aRespuesta(promo, items);
	}

	public PromocionResponse actualizar(Long id, PromocionActualizarRequest req) {
		validarFechas(req.fechaInicio(), req.fechaFin());
		Promociones promo = buscar(id);
		promo.setNombrePromocion(req.nombrePromocion().trim());
		promo.setFechaInicio(req.fechaInicio());
		promo.setFechaFin(req.fechaFin());
		return respuesta(promo);
	}

	public void eliminar(Long id) {
		Promociones promo = buscar(id);
		promocionProductos.eliminarPorPromocion(id);
		promociones.delete(promo);
	}

	// ---------- productos de una promoción ----------

	public PromocionResponse agregarProducto(Long idPromocion, PromocionProductoRequest req) {
		Promociones promo = buscar(idPromocion);
		Producto producto = productos.findById(req.idProducto()).orElseThrow(
			() -> new RecursoNoEncontradoException("No existe el producto con id " + req.idProducto()));

		if (promocionProductos.existsByPromocion_IdPromocionAndProducto_IdProducto(idPromocion, req.idProducto()))
			throw new ConflictoException(
				"El producto ya participa en esta promoción. Usa PUT para cambiar su descuento");

		promocionProductos.save(nuevoItem(promo, producto, req.descuento()));
		return respuesta(promo);
	}

	public PromocionResponse cambiarDescuento(Long idPromocion, Long idProducto, DescuentoRequest req) {
		Promociones promo = buscar(idPromocion);
		PromocionProducto item = buscarItem(idPromocion, idProducto);
		item.setDescuento(req.descuento());
		return respuesta(promo);
	}

	public PromocionResponse quitarProducto(Long idPromocion, Long idProducto) {
		Promociones promo = buscar(idPromocion);
		promocionProductos.delete(buscarItem(idPromocion, idProducto));
		return respuesta(promo);
	}

	// ---------- helpers ----------

	private Promociones buscar(Long id) {
		return promociones.findById(id)
			.orElseThrow(() -> new RecursoNoEncontradoException("No existe la promoción con id " + id));
	}

	private PromocionProducto buscarItem(Long idPromocion, Long idProducto) {
		return promocionProductos
			.findByPromocion_IdPromocionAndProducto_IdProducto(idPromocion, idProducto)
			.orElseThrow(() -> new RecursoNoEncontradoException(
				"El producto " + idProducto + " no participa en la promoción " + idPromocion));
	}

	private void validarFechas(LocalDateTime inicio, LocalDateTime fin) {
		if (!fin.isAfter(inicio))
			throw new SolicitudInvalidaException("fechaFin debe ser posterior a fechaInicio");
	}

	private PromocionProducto nuevoItem(Promociones promo, Producto producto, Integer descuento) {
		PromocionProducto pp = new PromocionProducto();
		pp.setPromocion(promo);
		pp.setProducto(producto);
		pp.setDescuento(descuento);
		return pp;
	}

	/** Verifica que no haya productos repetidos ni inexistentes en la lista pedida. */
	private Map<Long, Producto> cargarProductos(List<PromocionProductoRequest> pedidos) {
		Set<Long> ids = new HashSet<>();
		for (PromocionProductoRequest pedido : pedidos)
			if (!ids.add(pedido.idProducto()))
				throw new SolicitudInvalidaException("El producto " + pedido.idProducto() + " está repetido");

		Map<Long, Producto> encontrados = new LinkedHashMap<>();
		productos.findAllById(ids).forEach(p -> encontrados.put(p.getIdProducto(), p));

		List<Long> faltantes = ids.stream().filter(id -> !encontrados.containsKey(id)).sorted().toList();
		if (!faltantes.isEmpty())
			throw new RecursoNoEncontradoException("No existen productos con id: " + faltantes);
		return encontrados;
	}

	private PromocionResponse respuesta(Promociones promo) {
		// la consulta fuerza el flush de los cambios pendientes, así la respuesta ya los incluye
		return aRespuesta(promo, promocionProductos.findByPromocionIds(List.of(promo.getIdPromocion())));
	}

	private PromocionResponse aRespuesta(Promociones promo, List<PromocionProducto> items) {
		LocalDateTime ahora = LocalDateTime.now();
		boolean vigente = !ahora.isBefore(promo.getFechaInicio()) && !ahora.isAfter(promo.getFechaFin());

		List<PromocionProductoResponse> productosResp = items.stream()
			.map(pp -> new PromocionProductoResponse(
				pp.getIdPromocionProducto(),
				pp.getProducto().getIdProducto(),
				pp.getProducto().getNombre(),
				pp.getProducto().getPrecio(),
				pp.getDescuento(),
				Precios.conDescuento(pp.getProducto().getPrecio(), pp.getDescuento())))
			.toList();

		return new PromocionResponse(
			promo.getIdPromocion(),
			promo.getNombrePromocion(),
			promo.getFechaInicio(),
			promo.getFechaFin(),
			vigente,
			productosResp);
	}
}
