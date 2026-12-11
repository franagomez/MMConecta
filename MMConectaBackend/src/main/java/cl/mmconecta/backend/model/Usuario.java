package cl.mmconecta.backend.model;

import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

// Representa una cuenta de usuario real, guardada en la base de datos H2
// (tabla "usuario"), con su contrasena ya convertida en hash (nunca en
// texto plano) y su rol (ADMINISTRADOR, VENDEDOR, CLIENTE o INVITADO).
@Entity
@Table(name = "usuario")
public class Usuario {

    @Id
    private String id;

    private String username;

    private String passwordHash;

    private String email;

    @Enumerated(EnumType.STRING)
    private Rol rol;

    public Usuario() {
    }

    public Usuario(String id, String username, String passwordHash, String email, Rol rol) {
        this.id = id;
        this.username = username;
        this.passwordHash = passwordHash;
        this.email = email;
        this.rol = rol;
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getPasswordHash() {
        return passwordHash;
    }

    public void setPasswordHash(String passwordHash) {
        this.passwordHash = passwordHash;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public Rol getRol() {
        return rol;
    }

    public void setRol(Rol rol) {
        this.rol = rol;
    }
}
