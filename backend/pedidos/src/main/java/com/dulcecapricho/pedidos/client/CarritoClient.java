package com.dulcecapricho.pedidos.client;

import com.dulcecapricho.pedidos.dto.CarritoResponse;
import com.dulcecapricho.pedidos.exception.BadRequestException;
import com.dulcecapricho.pedidos.exception.RecursoNoEncontradoException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

import java.util.List;

@Slf4j
@Component
@RequiredArgsConstructor
public class CarritoClient {

    private final RestClient carritoRestClient;

    public CarritoResponse obtenerCarritoPorUsuario(Long usuarioId) {
        List<CarritoResponse.ItemCarritoDTO> items = carritoRestClient.get()
                .uri("/usuarios/{usuarioId}", usuarioId)
                .retrieve()
                .onStatus(status -> status.value() == 404, (req, res) -> {
                    throw new RecursoNoEncontradoException("No se encontró un carro de compras activo para el usuario ID: " + usuarioId);
                })
                .onStatus(status -> status.isError(), (req, res) -> {
                    throw new BadRequestException("Error al comunicarse con el servicio de Carro de Compras");
                })
                .body(new ParameterizedTypeReference<List<CarritoResponse.ItemCarritoDTO>>() {});

        CarritoResponse carrito = new CarritoResponse();
        carrito.setItems(items);
        return carrito;
    }

    public void vaciarCarrito(Long usuarioId) {
        try {
            carritoRestClient.delete()
                    .uri("/usuarios/{usuarioId}", usuarioId)
                    .retrieve()
                    .toBodilessEntity();
        } catch (Exception e) {
            log.warn("No se pudo vaciar el carrito del usuario {}: {}", usuarioId, e.getMessage());
        }
    }
}
