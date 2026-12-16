package mx.edu.tutorias;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import mx.edu.tutorias.servicio.ValidacionException;
import mx.edu.tutorias.servicio.Validador;
import org.junit.jupiter.api.Test;

class ValidadorTest {

    @Test
    void telefonoAceptaDiezDigitosConEspaciosOGuiones() {
        assertEquals("9711234567", Validador.telefono(" 971-123 4567 "));
        assertThrows(ValidacionException.class, () -> Validador.telefono("12345"));
        assertThrows(ValidacionException.class, () -> Validador.telefono("97112345ab"));
    }

    @Test
    void correoValidoSeNormalizaEnMinusculas() {
        assertEquals("ana.lopez@esg3.edu.mx", Validador.correo("Ana.Lopez@ESG3.edu.mx"));
        assertThrows(ValidacionException.class, () -> Validador.correo("ana@"));
        assertThrows(ValidacionException.class, () -> Validador.correo("sin-arroba.com"));
    }

    @Test
    void requeridoRechazaVacioYLimpiaEspacios() {
        assertEquals("Juan Pablo", Validador.requerido("  Juan   Pablo ", "Nombre", 60));
        assertThrows(ValidacionException.class, () -> Validador.requerido("   ", "Nombre", 60));
        assertThrows(ValidacionException.class, () -> Validador.requerido("abcdef", "Nombre", 5));
    }

    @Test
    void nombreSoloLetras() {
        assertEquals("José María", Validador.nombre("José María", "Nombre", 60));
        assertThrows(ValidacionException.class, () -> Validador.nombre("Juan123", "Nombre", 60));
    }

    @Test
    void numeroDeControlYGrupoEnMayusculas() {
        assertEquals("A25-001", Validador.numControl("a25-001"));
        assertEquals("B", Validador.grupo("b"));
        assertThrows(ValidacionException.class, () -> Validador.numControl("25 001"));
    }

    @Test
    void contrasenaNuevaMinimoSeisYConfirmacion() {
        Validador.contrasenaNueva("abc123", "abc123");
        assertThrows(ValidacionException.class, () -> Validador.contrasenaNueva("abc", "abc"));
        assertThrows(ValidacionException.class, () -> Validador.contrasenaNueva("abc123", "abc124"));
    }

    @Test
    void nombreUsuarioSinEspacios() {
        assertEquals("j.perez", Validador.nombreUsuario(" j.perez "));
        assertThrows(ValidacionException.class, () -> Validador.nombreUsuario("j perez"));
        assertThrows(ValidacionException.class, () -> Validador.nombreUsuario("ab"));
    }
}
