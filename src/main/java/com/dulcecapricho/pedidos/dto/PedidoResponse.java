package com.dulcecapricho.pedidos.dto;

import com.dulcecapricho.pedidos.model.EstadoPedido;
import lombok.Builder;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Data
@Builder
public class PedidoResponse {
    private Long id;
    private Long usuarioId;
    private String direccionEntrega;
    private String observaciones;
    private EstadoPedido estado;
    private BigDecimal total;
    private LocalDateTime fechaPedido;
    private LocalDateTime fechaActualizacion;
    private List<DetallePedidoResponse> detalles;
}
