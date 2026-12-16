package mx.edu.tutorias;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import mx.edu.tutorias.seguridad.Contrasenas;
import org.junit.jupiter.api.Test;

class ContrasenasTest {

    @Test
    void hashCoincideConVectorConocidoDeSha256() {
        // SHA-256("abc") — vector oficial de prueba del estándar.
        assertEquals("ba7816bf8f01cfea414140de5dae2223b00361a396177a9cb410ff61f20015ad",
                Contrasenas.hash("a", "bc"));
    }

    @Test
    void verificaContrasenaCorrectaEIncorrecta() {
        String salt = Contrasenas.generarSalt();
        String hash = Contrasenas.hash(salt, "secreta1");
        assertTrue(Contrasenas.verificar("secreta1", salt, hash));
        assertFalse(Contrasenas.verificar("Secreta1", salt, hash));
        assertFalse(Contrasenas.verificar(null, salt, hash));
    }

    @Test
    void saltAleatorioDe32Caracteres() {
        String a = Contrasenas.generarSalt();
        String b = Contrasenas.generarSalt();
        assertEquals(32, a.length());
        assertNotEquals(a, b);
    }
}
