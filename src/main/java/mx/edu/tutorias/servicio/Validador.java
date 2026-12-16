package mx.edu.tutorias.servicio;

import java.util.regex.Pattern;

/** Validaciones reutilizables de los datos capturados. */
public final class Validador {

    private static final Pattern TELEFONO = Pattern.compile("\\d{10}");
    private static final Pattern CORREO = Pattern.compile("^[\\w.+-]+@[\\w-]+(\\.[\\w-]+)*\\.[A-Za-z]{2,}$");
    private static final Pattern NUM_CONTROL = Pattern.compile("[A-Za-z0-9-]{1,20}");
    private static final Pattern GRUPO = Pattern.compile("[A-Za-z0-9]{1,5}");
    private static final Pattern USUARIO = Pattern.compile("[A-Za-z0-9._-]{3,40}");
    private static final Pattern NOMBRE = Pattern.compile("[\\p{L} .'-]+");

    private Validador() {
    }

    /** Quita espacios sobrantes; regresa cadena vacía si es null. */
    public static String limpiar(String valor) {
        return valor == null ? "" : valor.trim().replaceAll("\\s+", " ");
    }

    public static String requerido(String valor, String campo, int maximo) {
        String v = limpiar(valor);
        if (v.isEmpty()) {
            throw new ValidacionException("El campo \"" + campo + "\" es obligatorio.");
        }
        if (v.length() > maximo) {
            throw new ValidacionException("El campo \"" + campo + "\" admite máximo " + maximo + " caracteres.");
        }
        return v;
    }

    /** Texto largo (observaciones, acuerdos…): obligatorio, conserva saltos de línea. */
    public static String textoLargo(String valor, String campo, int maximo) {
        String v = valor == null ? "" : valor.strip();
        if (v.isEmpty()) {
            throw new ValidacionException("El campo \"" + campo + "\" es obligatorio.");
        }
        if (v.length() > maximo) {
            throw new ValidacionException("El campo \"" + campo + "\" admite máximo " + maximo + " caracteres.");
        }
        return v;
    }

    public static String nombre(String valor, String campo, int maximo) {
        String v = requerido(valor, campo, maximo);
        if (!NOMBRE.matcher(v).matches()) {
            throw new ValidacionException("El campo \"" + campo + "\" solo admite letras y espacios.");
        }
        return v;
    }

    public static String telefono(String valor) {
        String v = limpiar(valor).replaceAll("[\\s-]", "");
        if (!TELEFONO.matcher(v).matches()) {
            throw new ValidacionException("El teléfono debe tener exactamente 10 dígitos.");
        }
        return v;
    }

    public static String correo(String valor) {
        String v = requerido(valor, "Correo", 100).toLowerCase();
        if (!CORREO.matcher(v).matches()) {
            throw new ValidacionException("El correo electrónico no tiene un formato válido.");
        }
        return v;
    }

    public static String numControl(String valor) {
        String v = requerido(valor, "Número de control", 20).toUpperCase();
        if (!NUM_CONTROL.matcher(v).matches()) {
            throw new ValidacionException("El número de control solo admite letras, números y guiones.");
        }
        return v;
    }

    public static String grupo(String valor) {
        String v = requerido(valor, "Grupo", 5).toUpperCase();
        if (!GRUPO.matcher(v).matches()) {
            throw new ValidacionException("El grupo solo admite letras y números (máximo 5).");
        }
        return v;
    }

    public static int rango(int valor, int minimo, int maximo, String campo) {
        if (valor < minimo || valor > maximo) {
            throw new ValidacionException("El campo \"" + campo + "\" debe estar entre " + minimo + " y " + maximo + ".");
        }
        return valor;
    }

    public static String nombreUsuario(String valor) {
        String v = limpiar(valor);
        if (!USUARIO.matcher(v).matches()) {
            throw new ValidacionException("El nombre de usuario debe tener de 3 a 40 caracteres "
                    + "(letras, números, punto, guion o guion bajo, sin espacios).");
        }
        return v;
    }

    public static void contrasenaNueva(String contrasena, String confirmacion) {
        if (contrasena == null || contrasena.length() < 6) {
            throw new ValidacionException("La contraseña debe tener al menos 6 caracteres.");
        }
        if (contrasena.length() > 64) {
            throw new ValidacionException("La contraseña admite máximo 64 caracteres.");
        }
        if (!contrasena.equals(confirmacion)) {
            throw new ValidacionException("La contraseña y su confirmación no coinciden.");
        }
    }

    public static <T> T noNulo(T valor, String campo) {
        if (valor == null) {
            throw new ValidacionException("Seleccione un valor para \"" + campo + "\".");
        }
        return valor;
    }
}
