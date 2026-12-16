package mx.edu.tutorias.vista.paneles;

import java.util.List;
import java.util.Optional;
import javax.swing.JTable;
import mx.edu.tutorias.modelo.EstadoUsuario;
import mx.edu.tutorias.modelo.Usuario;
import mx.edu.tutorias.servicio.UsuarioServicio;
import mx.edu.tutorias.vista.componentes.Acciones;
import mx.edu.tutorias.vista.componentes.Botones;
import mx.edu.tutorias.vista.componentes.CampoBusqueda;
import mx.edu.tutorias.vista.componentes.Mensajes;
import mx.edu.tutorias.vista.componentes.ModeloTabla;
import mx.edu.tutorias.vista.componentes.PanelModulo;
import mx.edu.tutorias.vista.componentes.Tablas;
import mx.edu.tutorias.vista.dialogos.RestablecerContrasenaDialog;
import mx.edu.tutorias.vista.dialogos.UsuarioDialog;

/** Administración de cuentas de acceso (Servicios Escolares). */
public class GestionUsuariosPanel extends PanelModulo {

    private final UsuarioServicio servicio = new UsuarioServicio();
    private final ModeloTabla<Usuario> modelo = new ModeloTabla<Usuario>()
            .columna("ID", Integer.class, 50, Usuario::getIdUsuario)
            .columna("Usuario", 160, Usuario::getNombreUsuario)
            .columna("Rol", 190, Usuario::getRol)
            .columna("Tutor vinculado", 240, u -> u.getNombreTutor() == null ? "—" : u.getNombreTutor())
            .columna("Estado", EstadoUsuario.class, 100, Usuario::getEstado);
    private final JTable tabla = Tablas.crear(modelo);
    private final CampoBusqueda txtBuscar = new CampoBusqueda("Buscar por usuario o tutor…", this::refrescar);

    public GestionUsuariosPanel() {
        super("Usuarios", "Cuentas de acceso al sistema y su rol.");
        herramientaIzquierda(txtBuscar);
        herramientaDerecha(
                Botones.secundario("Activar / Desactivar", "estado", e -> alternarEstado()),
                Botones.secundario("Restablecer contraseña", "llave", e -> restablecer()),
                Botones.secundario("Modificar", "editar", e -> editar()),
                Botones.primario("Nueva cuenta", "nuevo", e -> nueva()));
        Tablas.alDobleClic(tabla, modelo, u -> editar());
        contenido(Tablas.scroll(tabla));
    }

    private Optional<Usuario> seleccionado() {
        Optional<Usuario> sel = Tablas.seleccionado(tabla, modelo);
        if (sel.isEmpty()) {
            Mensajes.info(this, "Seleccione una cuenta de la tabla.");
        }
        return sel;
    }

    private void nueva() {
        Acciones.intentar(this, () -> {
            if (new UsuarioDialog(this, null).mostrar()) {
                refrescar();
                Mensajes.exito(this, "Cuenta creada correctamente.");
            }
        });
    }

    private void editar() {
        seleccionado().ifPresent(u -> Acciones.intentar(this, () -> {
            if (new UsuarioDialog(this, u).mostrar()) {
                refrescar();
                Mensajes.exito(this, "Cuenta actualizada.");
            }
        }));
    }

    private void restablecer() {
        seleccionado().ifPresent(u -> Acciones.intentar(this, () -> {
            if (new RestablecerContrasenaDialog(this, u).mostrar()) {
                Mensajes.exito(this, "Contraseña restablecida para " + u.getNombreUsuario() + ".");
            }
        }));
    }

    private void alternarEstado() {
        seleccionado().ifPresent(u -> {
            EstadoUsuario nuevo = u.getEstado() == EstadoUsuario.ACTIVO ? EstadoUsuario.INACTIVO : EstadoUsuario.ACTIVO;
            String accion = nuevo == EstadoUsuario.ACTIVO ? "activar" : "desactivar";
            if (Mensajes.confirmar(this, "¿Desea " + accion + " la cuenta \"" + u.getNombreUsuario() + "\"?")
                    && Acciones.intentar(this, () -> servicio.cambiarEstado(u.getIdUsuario(), nuevo))) {
                refrescar();
            }
        });
    }

    @Override
    public void refrescar() {
        Acciones.intentar(this, () -> {
            List<Usuario> lista = servicio.listar(txtBuscar.getTexto());
            modelo.setDatos(lista);
            setConteo(lista.size(), "cuenta", "cuentas");
        });
    }
}
