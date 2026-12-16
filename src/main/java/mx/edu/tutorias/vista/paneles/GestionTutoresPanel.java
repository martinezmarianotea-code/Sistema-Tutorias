package mx.edu.tutorias.vista.paneles;

import java.util.List;
import java.util.Optional;
import javax.swing.JTable;
import mx.edu.tutorias.modelo.Tutor;
import mx.edu.tutorias.servicio.Permiso;
import mx.edu.tutorias.servicio.Permisos;
import mx.edu.tutorias.servicio.TutorServicio;
import mx.edu.tutorias.vista.componentes.Acciones;
import mx.edu.tutorias.vista.componentes.Botones;
import mx.edu.tutorias.vista.componentes.CampoBusqueda;
import mx.edu.tutorias.vista.componentes.Mensajes;
import mx.edu.tutorias.vista.componentes.ModeloTabla;
import mx.edu.tutorias.vista.componentes.PanelModulo;
import mx.edu.tutorias.vista.componentes.Tablas;
import mx.edu.tutorias.vista.dialogos.TutorDialog;

/** Módulo 3: registro y consulta de tutores. */
public class GestionTutoresPanel extends PanelModulo {

    private final TutorServicio servicio = new TutorServicio();
    private final ModeloTabla<Tutor> modelo = new ModeloTabla<Tutor>()
            .columna("ID", Integer.class, 50, Tutor::getIdTutor)
            .columna("Nombre(s)", 150, Tutor::getNombre)
            .columna("Apellidos", 180, Tutor::getApellidos)
            .columna("Especialidad", 180, Tutor::getEspecialidad)
            .columna("Teléfono", 110, Tutor::getTelefono)
            .columna("Correo", 230, Tutor::getCorreo);
    private final JTable tabla = Tablas.crear(modelo);
    private final CampoBusqueda txtBuscar = new CampoBusqueda("Buscar por ID, nombre, especialidad o correo…", this::refrescar);

    public GestionTutoresPanel() {
        super("Tutores", "Docentes responsables de brindar tutoría.");
        herramientaIzquierda(txtBuscar);
        if (Permisos.puede(Permiso.EDITAR_TUTORES)) {
            herramientaDerecha(
                    Botones.secundario("Modificar", "editar", e -> editar()),
                    Botones.primario("Registrar tutor", "nuevo", e -> nuevo()));
            Tablas.alDobleClic(tabla, modelo, t -> editar());
        }
        contenido(Tablas.scroll(tabla));
    }

    private void nuevo() {
        Acciones.intentar(this, () -> {
            if (new TutorDialog(this, null).mostrar()) {
                refrescar();
                Mensajes.exito(this, "Tutor registrado correctamente.\n"
                        + "Para que pueda ingresar al sistema, créele una cuenta en el módulo Usuarios.");
            }
        });
    }

    private void editar() {
        Optional<Tutor> sel = Tablas.seleccionado(tabla, modelo);
        if (sel.isEmpty()) {
            Mensajes.info(this, "Seleccione un tutor de la tabla.");
            return;
        }
        Acciones.intentar(this, () -> {
            if (new TutorDialog(this, sel.get()).mostrar()) {
                refrescar();
                Mensajes.exito(this, "Datos del tutor actualizados.");
            }
        });
    }

    @Override
    public void refrescar() {
        Acciones.intentar(this, () -> {
            List<Tutor> lista = servicio.listar(txtBuscar.getTexto());
            modelo.setDatos(lista);
            setConteo(lista.size(), "tutor", "tutores");
        });
    }
}
