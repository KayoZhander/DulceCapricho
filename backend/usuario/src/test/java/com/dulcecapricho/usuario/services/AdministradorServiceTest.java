package com.dulcecapricho.usuario.services;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.dulcecapricho.usuario.dto.AdministradorRegistroRequestDTO;
import com.dulcecapricho.usuario.dto.AdministradorResponseDTO;
import com.dulcecapricho.usuario.model.Administrador;
import com.dulcecapricho.usuario.model.Usuario;
import com.dulcecapricho.usuario.repository.AdministradorRepository;
import com.dulcecapricho.usuario.repository.UsuarioRepository;

@ExtendWith(MockitoExtension.class)
class AdministradorServiceTest {

    @Mock
    private UsuarioRepository usuarioRepository;

    @Mock
    private AdministradorRepository administradorRepository;

    @InjectMocks
    private AdministradorService administradorService;

    private Usuario usuario;

    @BeforeEach
    void setUp() {
        usuario = new Usuario();
        usuario.setIdUsuario(10L);
        usuario.setPrimerNombre("Ana");
        usuario.setSegundoNombre("María");
        usuario.setApellidoPaterno("Pérez");
        usuario.setApellidoMaterno("López");
        usuario.setCorreo("ana.perez@old.com");
        usuario.setPassword("hashedPass");
        usuario.setPasswordSal("salt");
        usuario.setDireccion("Calle 1");
        usuario.setFechaNacimiento(LocalDate.of(1990, 1, 15));
        usuario.setFechaRegistro(LocalDateTime.now());
    }

    @Test
    void registrarAdministrador_debeGenerarCorreoYGuardarPermisos() {
        AdministradorRegistroRequestDTO request = new AdministradorRegistroRequestDTO();
        request.setPuedeGestionarProductos(true);
        request.setPuedeGestionarUsuarios(true);
        request.setPuedeGestionarAdministradores(false);
        request.setPuedeGestionarPedidos(true);

        when(usuarioRepository.findById(10L)).thenReturn(Optional.of(usuario));
        when(administradorRepository.existsById(10L)).thenReturn(false);
        when(usuarioRepository.save(any(Usuario.class))).thenAnswer(invocation -> invocation.getArgument(0));
        when(administradorRepository.save(any(Administrador.class))).thenAnswer(invocation -> invocation.getArgument(0));

        AdministradorResponseDTO response = administradorService.registrarAdministrador(10L, request);

        assertEquals("ana.perez@dulcecapricho.cl", response.getCorreo());
        assertTrue(response.getPuedeGestionarProductos());
        assertTrue(response.getPuedeGestionarUsuarios());
        assertTrue(response.getPuedeGestionarPedidos());
    }

}
