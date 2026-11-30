package com.dulcecapricho.usuario.services;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.dulcecapricho.usuario.client.ProductoClient;
import com.dulcecapricho.usuario.dto.ProductoClientResponseDTO;
import com.dulcecapricho.usuario.dto.ProductoResponseDTO;
import com.dulcecapricho.usuario.model.CarroItem;
import com.dulcecapricho.usuario.model.Usuario;
import com.dulcecapricho.usuario.repository.CarroItemRepository;
import com.dulcecapricho.usuario.repository.UsuarioRepository;

@ExtendWith(MockitoExtension.class)
class CarroItemServiceTest {

    @Mock
    private UsuarioRepository usuarioRepository;

    @Mock
    private CarroItemRepository carroItemRepository;

    @Mock
    private ProductoClient productoClient;

    @InjectMocks
    private CarroItemService carroItemService;

    @Test
    void agregarProductoAlCarrito_debeGuardarYDevolverProducto() {
        Usuario usuario = new Usuario();
        usuario.setIdUsuario(5L);

        ProductoClientResponseDTO producto = new ProductoClientResponseDTO();
        producto.setIdProducto(12L);
        producto.setNombreProducto("Camiseta");

        when(usuarioRepository.findById(5L)).thenReturn(Optional.of(usuario));
        when(carroItemRepository.findByUsuario_IdUsuarioAndIdProducto(5L, 12L)).thenReturn(Optional.empty());
        when(productoClient.obtenerProductoPorId(12L)).thenReturn(producto);
        when(carroItemRepository.save(any(CarroItem.class))).thenAnswer(invocation -> invocation.getArgument(0));

        ProductoResponseDTO response = carroItemService.agregarProductoAlCarrito(5L, 12L);

        assertNotNull(response);
        assertEquals(12L, response.getIdProducto());
        assertEquals("Camiseta", response.getNombreProducto());
    }

    @Test
    void listarProductosEnCarrito_debeMapearCadaItemALaRespuestaDelMicroservicio() {
        Usuario usuario = new Usuario();
        usuario.setIdUsuario(7L);

        CarroItem item1 = new CarroItem();
        item1.setIdItem(1L);
        item1.setIdProducto(10L);
        item1.setUsuario(usuario);

        CarroItem item2 = new CarroItem();
        item2.setIdItem(2L);
        item2.setIdProducto(20L);
        item2.setUsuario(usuario);

        ProductoClientResponseDTO producto1 = new ProductoClientResponseDTO();
        producto1.setIdProducto(10L);
        producto1.setNombreProducto("Zapatos");

        ProductoClientResponseDTO producto2 = new ProductoClientResponseDTO();
        producto2.setIdProducto(20L);
        producto2.setNombreProducto("Gorra");

        when(usuarioRepository.findById(7L)).thenReturn(Optional.of(usuario));
        when(carroItemRepository.findByUsuario_IdUsuario(7L)).thenReturn(List.of(item1, item2));
        when(productoClient.obtenerProductoPorId(10L)).thenReturn(producto1);
        when(productoClient.obtenerProductoPorId(20L)).thenReturn(producto2);

        List<ProductoResponseDTO> response = carroItemService.listarProductosEnCarrito(7L);

        assertEquals(2, response.size());
        assertEquals("Zapatos", response.get(0).getNombreProducto());
        assertEquals("Gorra", response.get(1).getNombreProducto());
    }
}
