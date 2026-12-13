package cl.mmconecta.backend.model;

import jakarta.validation.constraints.NotBlank;

// Cuerpo del PUT /api/usuarios/{username}/rol: solo trae el nuevo rol
// (ADMINISTRADOR, INSTRUCTOR, CLIENTE o INVITADO) que el administrador
// le quiere asignar a ese usuario.
public class CambiarRolRequest {

    @NotBlank
    private String rol;

    public CambiarRolRequest() {
    }

    public CambiarRolRequest(String rol) {
        this.rol = rol;
    }

    public String getRol() {
        return rol;
    }

    public void setRol(String rol) {
        this.rol = rol;
    }
}
