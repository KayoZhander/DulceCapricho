package com.dulcecapricho.usuario.services;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import org.springframework.stereotype.Service;

import feign.FeignException;

import com.dulcecapricho.usuario.client.ProductoClient;
import com.dulcecapricho.usuario.dto.ProductoClientResponseDTO;
import com.dulcecapricho.usuario.dto.ProductoResponseDTO;
import com.dulcecapricho.usuario.exception.BadRequestException;
import com.dulcecapricho.usuario.exception.NotFoundException;
import com.dulcecapricho.usuario.model.CarroItem;
import com.dulcecapricho.usuario.model.Usuario;
import com.dulcecapricho.usuario.repository.CarroItemRepository;
import com.dulcecapricho.usuario.repository.UsuarioRepository;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Service
@RequiredArgsConstructor
public class CarroItemService {

	private final CarroItemRepository carroItemRepository;
	private final UsuarioRepository usuarioRepository;
	private final ProductoClient productoClient;

	private Usuario obtenerUsuario(Long idUsuario) {
		if (idUsuario == null || idUsuario <= 0)
			throw new BadRequestException("El identificador del usuario es inválido.");

		return usuarioRepository.findById(idUsuario)
			.orElseThrow(() -> new NotFoundException("No existe el usuario " + idUsuario));
	}

	private void validarProducto(Long idProducto) {
		if (idProducto == null || idProducto <= 0)
			throw new BadRequestException("El identificador del producto es inválido.");
	}

	private ProductoClientResponseDTO obtenerProductoDesdeClient(Long idProducto) {
		validarProducto(idProducto);
		try {
			ProductoClientResponseDTO origen = productoClient.obtenerProductoPorId(idProducto);
			if (origen == null)
				throw new NotFoundException("No existe el producto " + idProducto);
			return origen;
		} catch (FeignException.NotFound e) {
			throw new NotFoundException("No existe el producto " + idProducto);
		} catch (FeignException e) {
			throw new BadRequestException("No fue posible comunicarse con el microservicio de productos.");
		}
	}

	private ProductoResponseDTO mapProductoClientToProductoDTO(ProductoClientResponseDTO origen) {
		ProductoResponseDTO producto = new ProductoResponseDTO();
		producto.setIdProducto(origen.getIdProducto());
		producto.setLinkImagen(origen.getLinkImagen());
		producto.setNombreProducto(origen.getNombreProducto());
		producto.setDescripcionProducto(origen.getDescripcionProducto());
		producto.setCategoria(origen.getCategoria());
		producto.setCantidad(1);
		producto.setDescuento(origen.getDescuento() != null ? origen.getDescuento() : 0);
		Integer precioBase = origen.getPrecio() != null ? origen.getPrecio() : 0;
		Integer precioFinal = origen.getPrecioFinal() != null ? origen.getPrecioFinal() : precioBase;
		producto.setPrecioBase(precioBase);
		producto.setPrecioFinal(precioFinal);
		producto.setPrecioSumatoria(precioFinal);
		return producto;
	}

	private ProductoResponseDTO obtenerYMapearProductoDesdeClient(Long idProducto) {
		return mapProductoClientToProductoDTO(obtenerProductoDesdeClient(idProducto));
	}

	public ProductoResponseDTO agregarProductoAlCarrito(Long idUsuario, Long idProducto) {
		Usuario usuario = obtenerUsuario(idUsuario);
		ProductoResponseDTO producto = obtenerYMapearProductoDesdeClient(idProducto);

		CarroItem carroItem = new CarroItem();
		carroItem.setUsuario(usuario);
		carroItem.setIdProducto(producto.getIdProducto());
		carroItemRepository.save(carroItem);

		int cantidad = carroItemRepository.findAllByUsuario_IdUsuarioAndIdProducto(idUsuario, idProducto).size();
		producto.setCantidad(cantidad);
		producto.setPrecioSumatoria(producto.getPrecioFinal() * cantidad);

		log.info("Producto {} agregado al carrito del usuario {}", idProducto, idUsuario);
		return producto;
	}

	public ProductoResponseDTO guardarProductoEnCarrito(Long idUsuario, Long idProducto) {
		return agregarProductoAlCarrito(idUsuario, idProducto);
	}

	public List<ProductoResponseDTO> listarProductosEnCarrito(Long idUsuario) {
		obtenerUsuario(idUsuario);

		Map<Long, ProductoResponseDTO> productosAgrupados = new LinkedHashMap<>();
		for (CarroItem item : carroItemRepository.findByUsuario_IdUsuario(idUsuario)) {
			ProductoResponseDTO producto = productosAgrupados.get(item.getIdProducto());
			if (producto == null) {
				producto = obtenerYMapearProductoDesdeClient(item.getIdProducto());
				producto.setCantidad(1);
				producto.setPrecioSumatoria(producto.getPrecioFinal());
				productosAgrupados.put(item.getIdProducto(), producto);
			} else {
				int cantidad = producto.getCantidad() + 1;
				producto.setCantidad(cantidad);
				producto.setPrecioSumatoria(producto.getPrecioFinal() * cantidad);
			}
		}

		return List.copyOf(productosAgrupados.values());
	}

	public boolean eliminarProductoDelCarrito(Long idUsuario, Long idProducto) {
		obtenerUsuario(idUsuario);
		validarProducto(idProducto);

		CarroItem carroItem = carroItemRepository.findByUsuario_IdUsuarioAndIdProducto(idUsuario, idProducto)
			.orElseThrow(() -> new NotFoundException("El producto " + idProducto + " no está en el carrito del usuario " + idUsuario));

		carroItemRepository.delete(carroItem);
		log.info("Producto {} eliminado del carrito del usuario {}", idProducto, idUsuario);
		return true;
	}

	public ProductoResponseDTO obtenerProductoEnCarrito(Long idUsuario, Long idProducto) {
		obtenerUsuario(idUsuario);
		validarProducto(idProducto);

		carroItemRepository.findByUsuario_IdUsuarioAndIdProducto(idUsuario, idProducto)
			.orElseThrow(() -> new NotFoundException("El producto " + idProducto + " no está en el carrito del usuario " + idUsuario));

		ProductoResponseDTO producto = obtenerYMapearProductoDesdeClient(idProducto);
		int cantidad = carroItemRepository.findAllByUsuario_IdUsuarioAndIdProducto(idUsuario, idProducto).size();
		producto.setCantidad(cantidad);
		producto.setPrecioSumatoria(producto.getPrecioBase() * cantidad);
		return producto;
	}

	public List<ProductoResponseDTO> obtenerProductosEnCarrito(Long idUsuario) {
		return listarProductosEnCarrito(idUsuario);
	}

	public ProductoResponseDTO obtenerProductoDelCarrito(Long idUsuario, Long idProducto) {
		return obtenerProductoEnCarrito(idUsuario, idProducto);
	}

	public boolean eliminarProductoEnCarrito(Long idUsuario, Long idProducto) {
		return eliminarProductoDelCarrito(idUsuario, idProducto);
	}

	public void vaciarCarrito(Long idUsuario) {
		obtenerUsuario(idUsuario);
		carroItemRepository.deleteByUsuario_IdUsuario(idUsuario);
		log.info("Carrito del usuario {} vaciado", idUsuario);
	}

}
