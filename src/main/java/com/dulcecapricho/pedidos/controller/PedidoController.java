package com.dulcecapricho.pedidos.controller;

import com.dulcecapricho.pedidos.dto.ActualizarEstadoRequest;
import com.dulcecapricho.pedidos.dto.CrearPedidoRequest;
import com.dulcecapricho.pedidos.dto.PedidoResponse;
import com.dulcecapricho.pedidos.model.EstadoPedido;
import com.dulcecapricho.pedidos.service.PedidoService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/pedidos")
@RequiredArgsConstructor
@Tag(name = "Pedidos", description = "Gestión y registro de pedidos desde el carro de compras")
public class PedidoController {

    private final PedidoService pedidoService;

    @PostMapping
    @Operation(summary = "Registrar un pedido accediendo al carro de compras del usuario")
    public ResponseEntity<PedidoResponse> crearPedido(@Valid @RequestBody CrearPedidoRequest request) {
        PedidoResponse nuevoPedido = pedidoService.registrarPedidoDesdeCarrito(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(nuevoPedido);
    }

    @GetMapping
    @Operation(summary = "Listar todos los pedidos (opcionalmente filtrados por estado)")
    public ResponseEntity<List<PedidoResponse>> listarTodos(
            @RequestParam(required = false) EstadoPedido estado) {
        return ResponseEntity.ok(pedidoService.listarTodos(estado));
    }

    @GetMapping("/usuario/{usuarioId}")
    @Operation(summary = "Obtener el historial de pedidos de un usuario específico")
    public ResponseEntity<List<PedidoResponse>> listarPorUsuario(@PathVariable Long usuarioId) {
        return ResponseEntity.ok(pedidoService.listarPorUsuario(usuarioId));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Obtener el detalle completo de un pedido por su ID")
    public ResponseEntity<PedidoResponse> obtenerPorId(@PathVariable Long id) {
        return ResponseEntity.ok(pedidoService.obtenerPorId(id));
    }

    @PatchMapping("/{id}/estado")
    @Operation(summary = "Actualizar el estado de un pedido")
    public ResponseEntity<PedidoResponse> actualizarEstado(
            @PathVariable Long id,
            @Valid @RequestBody ActualizarEstadoRequest request) {
        return ResponseEntity.ok(pedidoService.actualizarEstado(id, request));
    }
}
