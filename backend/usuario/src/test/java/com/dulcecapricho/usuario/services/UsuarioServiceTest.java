package com.dulcecapricho.usuario.services;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

import java.time.LocalDate;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.dulcecapricho.usuario.dto.UsuarioRegistroRequestDTO;
import com.dulcecapricho.usuario.exception.ValidationException;
import com.dulcecapricho.usuario.model.Usuario;
import com.dulcecapricho.usuario.repository.UsuarioRepository;

@ExtendWith(MockitoExtension.class)
class UsuarioServiceTest {

    @Mock
    private UsuarioRepository usuarioRepository;

    @InjectMocks
    private UsuarioService usuarioService;

    private UsuarioRegistroRequestDTO dtoValido;

    @BeforeEach
    void setUp() {
        dtoValido = new UsuarioRegistroRequestDTO();
        dtoValido.setPrimerNombre("Juan");
        dtoValido.setSegundoNombre("Carlos");
        dtoValido.setApellidoPaterno("Pérez");
        dtoValido.setApellidoMaterno("García");
        dtoValido.setCorreo("juan@example.com");
        dtoValido.setPassword("12345678");
        dtoValido.setDireccion("Calle 123");
        dtoValido.setFechaNacimiento(LocalDate.of(2000, 5, 20));
    }

    @Test
    void registrarUsuario_debeRechazarNombresCortos() {
        dtoValido.setPrimerNombre("Jo");

        ValidationException ex = assertThrows(ValidationException.class, () -> usuarioService.registrarUsuario(dtoValido));
        assertTrue(ex.getSubErrors().size() > 0);
    }

    @Test
    void registrarUsuario_debeGuardarUsuarioValido() {
        when(usuarioRepository.findByCorreo("juan@example.com")).thenReturn(Optional.empty());
        when(usuarioRepository.save(any(Usuario.class))).thenAnswer(invocation -> {
            Usuario usuario = invocation.getArgument(0);
            usuario.setIdUsuario(1L);
            return usuario;
        });

        var response = usuarioService.registrarUsuario(dtoValido);

        assertEquals("Juan", response.getPrimerNombre());
        assertEquals("juan@example.com", response.getCorreo());
    }

}
