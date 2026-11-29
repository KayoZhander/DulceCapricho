package com.dulcecapricho.pedidos.dto;

import lombok.Data;
import java.math.BigDecimal;
import java.util.List;

@Data
public class CarritoResponse {
    private Long id;
    private Long usuarioId;
    private List<ItemCarritoDTO> items;

    @Data
    public static class ItemCarritoDTO {
        private Long productoId;
        private String nombreProducto;
        private Integer cantidad;
        private BigDecimal precioUnitario;
    }
}
