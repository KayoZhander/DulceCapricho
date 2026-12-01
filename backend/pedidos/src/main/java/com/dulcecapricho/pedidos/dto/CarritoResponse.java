package com.dulcecapricho.pedidos.dto;

import com.fasterxml.jackson.annotation.JsonAlias;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.Data;
import java.math.BigDecimal;
import java.util.List;

@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class CarritoResponse {
    private Long id;
    private Long usuarioId;
    private List<ItemCarritoDTO> items;

    @Data
    @JsonIgnoreProperties(ignoreUnknown = true)
    public static class ItemCarritoDTO {
        @JsonAlias("idProducto")
        private Long productoId;

        private String nombreProducto;
        private Integer cantidad;

        @JsonAlias("precioFinal")
        private BigDecimal precioUnitario;
    }
}
