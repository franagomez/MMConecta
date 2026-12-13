package cl.mmconecta.backend.service;

import cl.mmconecta.backend.model.Rol;
import cl.mmconecta.backend.model.Usuario;
import cl.mmconecta.backend.repository.UsuarioRepository;
import cl.mmconecta.backend.util.PasswordHasher;
import jakarta.annotation.PostConstruct;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * Logica de usuarios: login real contra la base de datos, registro,
 * recuperacion de contrasena, edicion de perfil, y (solo para el rol
 * Administrador) listar y cambiar el rol de otros usuarios.
 */
@Service
public class UsuarioService {

    private final UsuarioRepository usuarioRepository;

    public UsuarioService(UsuarioRepository usuarioRepository) {
        this.usuarioRepository = usuarioRepository;
    }

    // Crea una cuenta administradora de ejemplo la primera vez que arranca
    // el backend (si la tabla esta vacia), para poder probar sin tener que
    // registrarse antes. Usuario: admin / Contrasena: admin123
    @PostConstruct
    public void sembrarUsuarioInicial() {
        if (usuarioRepository.count() == 0) {
            Usuario admin = new Usuario(
                    UUID.randomUUID().toString(),
                    "admin",
                    PasswordHasher.hash("admin123"),
                    "admin@mmconecta.cl",
                    Rol.ADMINISTRADOR
            );
            usuarioRepository.save(admin);
        }
    }

    /**
     * Validacion antigua (usuario no vacio + password >= 4 caracteres), sin
     * tocar la base de datos. Se deja solo por compatibilidad; el login real
     * ahora es login(username, password).
     */
    public boolean validar(String username, String password) {
        if (username == null || password == null) {
            return false;
        }
        return !username.isBlank() && password.length() >= 4;
    }

    public Optional<Usuario> login(String username, String password) {
        return usuarioRepository.findByUsername(username)
                .filter(usuario -> PasswordHasher.coincide(password, usuario.getPasswordHash()));
    }

    public boolean existeUsername(String username) {
        return usuarioRepository.existsByUsername(username);
    }

    public Usuario registrar(String username, String password, String email) {
        Usuario nuevo = new Usuario(
                UUID.randomUUID().toString(),
                username,
                PasswordHasher.hash(password),
                email,
                Rol.CLIENTE
        );
        return usuarioRepository.save(nuevo);
    }

    // Version simplificada de "recuperar contrasena": si el usuario y el
    // correo coinciden con lo guardado, se deja poner la contrasena nueva
    // directo (sin mandar un correo real, ver explicacion en el chat).
    public boolean recuperarPassword(String username, String email, String nuevaPassword) {
        Optional<Usuario> usuarioOpt = usuarioRepository.findByUsername(username);
        if (usuarioOpt.isEmpty()) {
            return false;
        }
        Usuario usuario = usuarioOpt.get();
        if (!usuario.getEmail().equalsIgnoreCase(email)) {
            return false;
        }
        usuario.setPasswordHash(PasswordHasher.hash(nuevaPassword));
        usuarioRepository.save(usuario);
        return true;
    }

    public Optional<Usuario> editarPerfil(String username, String nuevoEmail) {
        Optional<Usuario> usuarioOpt = usuarioRepository.findByUsername(username);
        if (usuarioOpt.isEmpty()) {
            return Optional.empty();
        }
        Usuario usuario = usuarioOpt.get();
        usuario.setEmail(nuevoEmail);
        usuarioRepository.save(usuario);
        return Optional.of(usuario);
    }

    // --- Gestion de usuarios (solo para el rol Administrador) ---

    public List<Usuario> listarUsuarios() {
        return usuarioRepository.findAll();
    }

    // Cambia el rol de un usuario (ej: de Cliente a Instructor). Devuelve
    // false si el usuario no existe o si el texto de rol no es uno valido
    // (ADMINISTRADOR, INSTRUCTOR, CLIENTE o INVITADO).
    public boolean cambiarRol(String username, String nuevoRolTexto) {
        Optional<Usuario> usuarioOpt = usuarioRepository.findByUsername(username);
        if (usuarioOpt.isEmpty()) {
            return false;
        }
        try {
            Rol nuevoRol = Rol.valueOf(nuevoRolTexto);
            Usuario usuario = usuarioOpt.get();
            usuario.setRol(nuevoRol);
            usuarioRepository.save(usuario);
            return true;
        } catch (IllegalArgumentException error) {
            return false;
        }
    }
}
