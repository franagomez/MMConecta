package cl.mmconecta.backend.util;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.HexFormat;

// Convierte una contrasena en texto plano en un "hash" irreversible
// (como licuar una fruta: no se puede devolver a su forma original,
// pero licuar la misma fruta siempre da el mismo resultado). Asi nunca
// guardamos la contrasena real en la base de datos, solo su "jugo".
public final class PasswordHasher {

    private PasswordHasher() {
    }

    public static String hash(String passwordPlano) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] bytes = digest.digest(passwordPlano.getBytes(StandardCharsets.UTF_8));
            return HexFormat.of().formatHex(bytes);
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException("SHA-256 no disponible en esta maquina", e);
        }
    }

    public static boolean coincide(String passwordPlano, String hashGuardado) {
        return hash(passwordPlano).equals(hashGuardado);
    }
}
