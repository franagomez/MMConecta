package cl.mmconecta.backend.controller;

import cl.mmconecta.backend.model.EditarPerfilRequest;
import cl.mmconecta.backend.model.LoginRequest;
import cl.mmconecta.backend.model.LoginResponse;
import cl.mmconecta.backend.model.RecuperarPasswordRequest;
import cl.mmconecta.backend.model.RegistroRequest;
import cl.mmconecta.backend.model.Usuario;
import cl.mmconecta.backend.service.UsuarioService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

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
}
