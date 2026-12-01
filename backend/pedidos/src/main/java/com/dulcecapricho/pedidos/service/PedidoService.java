package com.dulcecapricho.pedidos.service;

import com.dulcecapricho.pedidos.client.CarritoClient;
import com.dulcecapricho.pedidos.dto.CarritoResponse;
import com.dulcecapricho.pedidos.dto.*;
import com.dulcecapricho.pedidos.exception.BadRequestException;
import com.dulcecapricho.pedidos.exception.RecursoNoEncontradoException;
import com.dulcecapricho.pedidos.model.DetallePedido;
import com.dulcecapricho.pedidos.model.EstadoPedido;
import com.dulcecapricho.pedidos.model.Pedido;
import com.dulcecapricho.pedidos.repository.PedidoRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class PedidoService {

    private final PedidoRepository pedidoRepository;
    private final CarritoClient carritoClient;

    @Transactional
    public PedidoResponse registrarPedidoDesdeCarrito(CrearPedidoRequest request) {
        // 1. Obtener el carro de compras del usuario
        CarritoResponse carrito = carritoClient.obtenerCarritoPorUsuario(request.getUsuarioId());

        if (carrito == null || carrito.getItems() == null || carrito.getItems().isEmpty()) {
            throw new BadRequestException("El carro de compras está vacío. No se puede generar el pedido.");
        }

        // 2. Construir cabecera del pedido
        Pedido pedido = Pedido.builder()
                .usuarioId(request.getUsuarioId())
                .direccionEntrega(request.getDireccionEntrega().trim())
                .observaciones(request.getObservaciones())
                .estado(EstadoPedido.PENDIENTE)
                .build();

        BigDecimal totalPedido = BigDecimal.ZERO;

        // 3. Transformar cada ítem del carrito en un DetallePedido
        for (CarritoResponse.ItemCarritoDTO item : carrito.getItems()) {
            if (item.getCantidad() == null || item.getCantidad() <= 0) {
                throw new BadRequestException("Cantidad inválida para el producto: " + item.getNombreProducto());
            }

            BigDecimal subtotal = item.getPrecioUnitario()
                    .multiply(BigDecimal.valueOf(item.getCantidad()));

            DetallePedido detalle = DetallePedido.builder()
                    .productoId(item.getProductoId())
                    .nombreProducto(item.getNombreProducto())
                    .cantidad(item.getCantidad())
                    .precioUnitario(item.getPrecioUnitario())
                    .subtotal(subtotal)
                    .build();

            pedido.agregarDetalle(detalle);
            totalPedido = totalPedido.add(subtotal);
        }

        pedido.setTotal(totalPedido);

        // 4. Guardar pedido y detalles en BD
        Pedido pedidoGuardado = pedidoRepository.save(pedido);

        // 5. Vaciar el carrito del usuario
        carritoClient.vaciarCarrito(request.getUsuarioId());

        return mapearAResponse(pedidoGuardado);
    }

    public List<PedidoResponse> listarTodos(EstadoPedido estado) {
        List<Pedido> pedidos = (estado != null)
                ? pedidoRepository.findByEstadoOrderByFechaPedidoDesc(estado)
                : pedidoRepository.findAll();

        return pedidos.stream().map(this::mapearAResponse).toList();
    }

    public List<PedidoResponse> listarPorUsuario(Long usuarioId) {
        return pedidoRepository.findByUsuarioIdOrderByFechaPedidoDesc(usuarioId)
                .stream()
                .map(this::mapearAResponse)
                .toList();
    }

    public PedidoResponse obtenerPorId(Long id) {
        Pedido pedido = pedidoRepository.findById(id)
                .orElseThrow(() -> new RecursoNoEncontradoException("Pedido no encontrado con ID: " + id));
        return mapearAResponse(pedido);
    }

    @Transactional
    public PedidoResponse actualizarEstado(Long id, ActualizarEstadoRequest request) {
        Pedido pedido = pedidoRepository.findById(id)
                .orElseThrow(() -> new RecursoNoEncontradoException("Pedido no encontrado con ID: " + id));

        if (pedido.getEstado() == EstadoPedido.CANCELADO || pedido.getEstado() == EstadoPedido.ENTREGADO) {
            throw new BadRequestException("No se puede modificar un pedido en estado " + pedido.getEstado());
        }

        pedido.setEstado(request.getEstado());
        return mapearAResponse(pedidoRepository.save(pedido));
    }

    private PedidoResponse mapearAResponse(Pedido pedido) {
        List<DetallePedidoResponse> detallesDto = pedido.getDetalles().stream()
                .map(d -> DetallePedidoResponse.builder()
                        .id(d.getId())
                        .productoId(d.getProductoId())
                        .nombreProducto(d.getNombreProducto())
                        .cantidad(d.getCantidad())
                        .precioUnitario(d.getPrecioUnitario())
                        .subtotal(d.getSubtotal())
                        .build())
                .toList();

        return PedidoResponse.builder()
                .id(pedido.getId())
                .usuarioId(pedido.getUsuarioId())
                .direccionEntrega(pedido.getDireccionEntrega())
                .observaciones(pedido.getObservaciones())
                .estado(pedido.getEstado())
                .total(pedido.getTotal())
                .fechaPedido(pedido.getFechaPedido())
                .fechaActualizacion(pedido.getFechaActualizacion())
                .detalles(detallesDto)
                .build();
    }
}
