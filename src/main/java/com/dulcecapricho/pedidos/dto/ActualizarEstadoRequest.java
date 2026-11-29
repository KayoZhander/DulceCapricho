package com.dulcecapricho.pedidos.dto;

import com.dulcecapricho.pedidos.model.EstadoPedido;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class ActualizarEstadoRequest {

    @NotNull(message = "El nuevo estado es obligatorio")
    private EstadoPedido estado;
}
