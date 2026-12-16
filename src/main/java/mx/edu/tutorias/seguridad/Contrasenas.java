package mx.edu.tutorias.seguridad;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;

/**
 * Manejo seguro de contraseñas.
 * <p>
 * Nunca se guarda la contraseña: se guarda {@code SHA-256(salt + contraseña)}
 * en hexadecimal, donde el salt es un valor aleatorio distinto por usuario.
 * Es el mismo cálculo que hace MySQL con {@code SHA2(CONCAT(salt, pass), 256)},
 * por eso el script SQL puede crear los usuarios iniciales.
 */
public final class Contrasenas {

    private static final SecureRandom RANDOM = new SecureRandom();

    private Contrasenas() {
    }

    /** Genera un salt aleatorio de 16 bytes (32 caracteres hexadecimales). */
    public static String generarSalt() {
        byte[] bytes = new byte[16];
        RANDOM.nextBytes(bytes);
        return hex(bytes);
    }

    /** Calcula el hash SHA-256 (64 caracteres hexadecimales) de salt + contraseña. */
    public static String hash(String salt, String contrasena) {
        try {
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            byte[] digest = md.digest((salt + contrasena).getBytes(StandardCharsets.UTF_8));
            return hex(digest);
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException("SHA-256 no disponible", e);
        }
    }

    /** Compara en tiempo constante la contraseña escrita contra el hash guardado. */
    public static boolean verificar(String contrasena, String salt, String hashGuardado) {
        if (contrasena == null || salt == null || hashGuardado == null) {
            return false;
        }
        byte[] calculado = hash(salt, contrasena).getBytes(StandardCharsets.US_ASCII);
        byte[] guardado = hashGuardado.toLowerCase().getBytes(StandardCharsets.US_ASCII);
        return MessageDigest.isEqual(calculado, guardado);
    }

    private static String hex(byte[] bytes) {
        StringBuilder sb = new StringBuilder(bytes.length * 2);
        for (byte b : bytes) {
            sb.append(String.format("%02x", b));
        }
        return sb.toString();
    }
}
