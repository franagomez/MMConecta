package cl.mmconecta.backend.service;

import cl.mmconecta.backend.model.Rol;
import cl.mmconecta.backend.model.Usuario;
import cl.mmconecta.backend.repository.UsuarioRepository;
import cl.mmconecta.backend.util.PasswordHasher;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class UsuarioServiceTest {

    @Mock
    private UsuarioRepository usuarioRepository;

    private UsuarioService usuarioService;

    @BeforeEach
    void setUp() {
        usuarioService = new UsuarioService(usuarioRepository);
    }

    @Test
    void login_credencialesCorrectas_devuelveElUsuario() {
        String hash = PasswordHasher.hash("clave1234");
        Usuario guardado = new Usuario("1", "fran", hash, "fran@correo.cl", Rol.CLIENTE);
        when(usuarioRepository.findByUsername("fran")).thenReturn(Optional.of(guardado));

        Optional<Usuario> resultado = usuarioService.login("fran", "clave1234");

        assertTrue(resultado.isPresent());
        assertEquals("fran", resultado.get().getUsername());
    }

    @Test
    void login_passwordIncorrecta_devuelveVacio() {
        String hash = PasswordHasher.hash("clave1234");
        Usuario guardado = new Usuario("1", "fran", hash, "fran@correo.cl", Rol.CLIENTE);
        when(usuarioRepository.findByUsername("fran")).thenReturn(Optional.of(guardado));

        Optional<Usuario> resultado = usuarioService.login("fran", "otraClave");

        assertTrue(resultado.isEmpty());
    }

    @Test
    void login_usuarioInexistente_devuelveVacio() {
        when(usuarioRepository.findByUsername("nadie")).thenReturn(Optional.empty());

        Optional<Usuario> resultado = usuarioService.login("nadie", "clave1234");

        assertTrue(resultado.isEmpty());
    }

    @Test
    void existeUsername_delegaEnElRepositorio() {
        when(usuarioRepository.existsByUsername("fran")).thenReturn(true);

        assertTrue(usuarioService.existeUsername("fran"));
        verify(usuarioRepository).existsByUsername("fran");
    }

    @Test
    void registrar_guardaConRolClienteYPasswordHasheada() {
        when(usuarioRepository.save(any(Usuario.class))).thenAnswer(inv -> inv.getArgument(0));

        Usuario creado = usuarioService.registrar("nueva", "clave1234", "nueva@correo.cl");

        assertEquals(Rol.CLIENTE, creado.getRol());
        assertNotEquals("clave1234", creado.getPasswordHash());
        verify(usuarioRepository).save(any(Usuario.class));
    }

    @Test
    void recuperarPassword_usuarioYCorreoCorrectos_actualizaYDevuelveTrue() {
        Usuario guardado = new Usuario("1", "fran", "hashViejo", "fran@correo.cl", Rol.CLIENTE);
        when(usuarioRepository.findByUsername("fran")).thenReturn(Optional.of(guardado));

        boolean ok = usuarioService.recuperarPassword("fran", "fran@correo.cl", "clavenueva");

        assertTrue(ok);
        verify(usuarioRepository).save(guardado);
        assertNotEquals("hashViejo", guardado.getPasswordHash());
    }

    @Test
    void recuperarPassword_correoNoCoincide_devuelveFalseYNoGuarda() {
        Usuario guardado = new Usuario("1", "fran", "hashViejo", "fran@correo.cl", Rol.CLIENTE);
        when(usuarioRepository.findByUsername("fran")).thenReturn(Optional.of(guardado));

        boolean ok = usuarioService.recuperarPassword("fran", "otro@correo.cl", "clavenueva");

        assertFalse(ok);
        verify(usuarioRepository, never()).save(any());
    }

    @Test
    void recuperarPassword_usuarioInexistente_devuelveFalse() {
        when(usuarioRepository.findByUsername("nadie")).thenReturn(Optional.empty());

        boolean ok = usuarioService.recuperarPassword("nadie", "x@x.cl", "clavenueva");

        assertFalse(ok);
    }

    @Test
    void editarPerfil_usuarioExistente_cambiaElCorreo() {
        Usuario guardado = new Usuario("1", "fran", "hash", "viejo@correo.cl", Rol.CLIENTE);
        when(usuarioRepository.findByUsername("fran")).thenReturn(Optional.of(guardado));

        Optional<Usuario> resultado = usuarioService.editarPerfil("fran", "nuevo@correo.cl");

        assertTrue(resultado.isPresent());
        assertEquals("nuevo@correo.cl", resultado.get().getEmail());
        verify(usuarioRepository).save(guardado);
    }

    @Test
    void editarPerfil_usuarioInexistente_devuelveVacio() {
        when(usuarioRepository.findByUsername("nadie")).thenReturn(Optional.empty());

        Optional<Usuario> resultado = usuarioService.editarPerfil("nadie", "nuevo@correo.cl");

        assertTrue(resultado.isEmpty());
    }
}
