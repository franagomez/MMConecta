package cl.mmconecta.backend.controller;

import cl.mmconecta.backend.model.CambiarRolRequest;
import cl.mmconecta.backend.model.EditarPerfilRequest;
import cl.mmconecta.backend.model.LoginRequest;
import cl.mmconecta.backend.model.LoginResponse;
import cl.mmconecta.backend.model.RecuperarPasswordRequest;
import cl.mmconecta.backend.model.RegistroRequest;
import cl.mmconecta.backend.model.Usuario;
import cl.mmconecta.backend.model.UsuarioResumen;
import cl.mmconecta.backend.service.UsuarioService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/usuarios")
public class UsuarioController {

    private final UsuarioService usuarioService;

    public UsuarioController(UsuarioService usuarioService) {
        this.usuarioService = usuarioService;
    }

    // POST /api/usuarios/login  { "username": "...", "password": "..." }
    @PostMapping("/login")
    public ResponseEntity<LoginResponse> login(@Valid @RequestBody LoginRequest request) {
        return usuarioService.login(request.getUsername(), request.getPassword())
                .map(usuario -> ResponseEntity.ok(
                        new LoginResponse(true, "Inicio de sesion exitoso", usuario.getRol().name())))
                .orElseGet(() -> ResponseEntity.status(401)
                        .body(new LoginResponse(false, "Usuario o contrasena incorrectos")));
    }

    // POST /api/usuarios/registro  { "username": "...", "password": "...", "email": "..." }
    @PostMapping("/registro")
    public ResponseEntity<LoginResponse> registro(@Valid @RequestBody RegistroRequest request) {
        if (usuarioService.existeUsername(request.getUsername())) {
            return ResponseEntity.status(409)
                    .body(new LoginResponse(false, "Ese nombre de usuario ya existe"));
        }
        Usuario creado = usuarioService.registrar(request.getUsername(), request.getPassword(), request.getEmail());
        return ResponseEntity.ok(new LoginResponse(true, "Cuenta creada con exito", creado.getRol().name()));
    }

    // POST /api/usuarios/recuperar  { "username": "...", "email": "...", "nuevaPassword": "..." }
    @PostMapping("/recuperar")
    public ResponseEntity<LoginResponse> recuperar(@Valid @RequestBody RecuperarPasswordRequest request) {
        boolean ok = usuarioService.recuperarPassword(request.getUsername(), request.getEmail(), request.getNuevaPassword());
        if (ok) {
            return ResponseEntity.ok(new LoginResponse(true, "Contrasena actualizada con exito"));
        }
        return ResponseEntity.status(400)
                .body(new LoginResponse(false, "Usuario o correo incorrectos"));
    }

    // PUT /api/usuarios/perfil  { "username": "...", "nuevoEmail": "..." }
    @PutMapping("/perfil")
    public ResponseEntity<LoginResponse> editarPerfil(@Valid @RequestBody EditarPerfilRequest request) {
        return usuarioService.editarPerfil(request.getUsername(), request.getNuevoEmail())
                .map(usuario -> ResponseEntity.ok(new LoginResponse(true, "Perfil actualizado")))
                .orElseGet(() -> ResponseEntity.status(404)
                        .body(new LoginResponse(false, "Usuario no encontrado")));
    }

    // GET /api/usuarios  -> lista de todos los usuarios (sin password) para
    // la pantalla de Gestion de usuarios, que solo ve el rol Administrador.
    @GetMapping
    public List<UsuarioResumen> listar() {
        return usuarioService.listarUsuarios().stream()
                .map(usuario -> new UsuarioResumen(usuario.getUsername(), usuario.getEmail(), usuario.getRol().name()))
                .collect(Collectors.toList());
    }

    // PUT /api/usuarios/{username}/rol  { "rol": "INSTRUCTOR" }
    @PutMapping("/{username}/rol")
    public ResponseEntity<LoginResponse> cambiarRol(@PathVariable String username, @Valid @RequestBody CambiarRolRequest request) {
        boolean ok = usuarioService.cambiarRol(username, request.getRol());
        if (ok) {
            return ResponseEntity.ok(new LoginResponse(true, "Rol actualizado con exito"));
        }
        return ResponseEntity.status(404)
                .body(new LoginResponse(false, "Usuario no encontrado o rol invalido"));
    }
}
