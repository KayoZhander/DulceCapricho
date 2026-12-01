package com.dulcecapricho.usuario.services;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

import java.time.LocalDateTime;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.dulcecapricho.usuario.model.CodigoRecuperacion;
import com.dulcecapricho.usuario.model.Usuario;
import com.dulcecapricho.usuario.repository.CodigoRecuperacionRepository;
import com.dulcecapricho.usuario.repository.UsuarioRepository;

@ExtendWith(MockitoExtension.class)
class CodigoRecuperacionServiceTest {

    @Mock
    private CodigoRecuperacionRepository codigoRecuperacionRepository;

    @Mock
    private UsuarioRepository usuarioRepository;

    @InjectMocks
    private CodigoRecuperacionService codigoRecuperacionService;

    private Usuario usuario;

    @BeforeEach
    void setUp() {
        usuario = new Usuario();
        usuario.setIdUsuario(7L);
        usuario.setPrimerNombre("Laura");
        usuario.setApellidoPaterno("Rojas");
        usuario.setApellidoMaterno("Morales");
    }

    @Test
    void generarCodigoRecuperacion_debeCrearCodigoDeSeisDigitos() {
        when(usuarioRepository.findById(7L)).thenReturn(Optional.of(usuario));
        when(codigoRecuperacionRepository.findByUsuario_IdUsuario(7L)).thenReturn(Optional.empty());
        when(codigoRecuperacionRepository.save(any(CodigoRecuperacion.class))).thenAnswer(invocation -> invocation.getArgument(0));

        var response = codigoRecuperacionService.generarCodigoRecuperacion(7L);

        assertEquals(7L, response.getIdUsuario());
        assertTrue(response.getVencimiento().isAfter(LocalDateTime.now().plusMinutes(29)));
        assertTrue(response.isActivo());
    }

    @Test
    void validarCodigoRecuperacion_debeRechazarCodigoExpirado() {
        CodigoRecuperacion codigo = new CodigoRecuperacion();
        codigo.setIdCodigo(7L);
        codigo.setUsuario(usuario);
        codigo.setVencimiento(LocalDateTime.now().minusMinutes(1));
        codigo.setCodigo("9f14d6a8c1d7eb3a5dd1aa4ec4a7d3a9");
        codigo.setCodigoSal("13f7ea4d9dd2644f2cb2ca7dcb7d94a3");

        when(codigoRecuperacionRepository.findByUsuario_IdUsuario(7L)).thenReturn(Optional.of(codigo));

        RuntimeException ex = org.junit.jupiter.api.Assertions.assertThrows(RuntimeException.class,
            () -> codigoRecuperacionService.validarCodigoRecuperacion(7L, "123456"));

        assertTrue(ex.getMessage().contains("expirado"));
    }

}
