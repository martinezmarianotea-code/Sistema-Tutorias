package mx.edu.tutorias.vista.paneles;

import java.util.List;
import java.util.Optional;
import javax.swing.JComboBox;
import javax.swing.JTable;
import mx.edu.tutorias.modelo.Asignacion;
import mx.edu.tutorias.modelo.EstadoAsignacion;
import mx.edu.tutorias.seguridad.SesionActiva;
import mx.edu.tutorias.servicio.AsignacionServicio;
import mx.edu.tutorias.servicio.Permiso;
import mx.edu.tutorias.servicio.Permisos;
import mx.edu.tutorias.vista.Navegador;
import mx.edu.tutorias.vista.componentes.Acciones;
import mx.edu.tutorias.vista.componentes.Botones;
import mx.edu.tutorias.vista.componentes.CampoBusqueda;
import mx.edu.tutorias.util.Formatos;
import mx.edu.tutorias.vista.componentes.Mensajes;
import mx.edu.tutorias.vista.componentes.ModeloTabla;
import mx.edu.tutorias.vista.componentes.PanelModulo;
import mx.edu.tutorias.vista.componentes.Tablas;
import mx.edu.tutorias.vista.dialogos.AsignacionDialog;
import mx.edu.tutorias.vista.dialogos.EstadoAsignacionDialog;

/** Módulo 4: asignación de tutores a estudiantes. */
public class GestionAsignacionesPanel extends PanelModulo {

    private static final String TODOS = "Todos los estados";

    private final AsignacionServicio servicio = new AsignacionServicio();
    private final ModeloTabla<Asignacion> modelo = new ModeloTabla<Asignacion>()
            .columna("ID", Integer.class, 50, Asignacion::getIdAsignacion)
            .columna("No. control", 90, Asignacion::getNumControl)
            .columna("Estudiante", 220, Asignacion::getNombreEstudiante)
            .columna("Grupo", 60, Asignacion::getGrupoEstudiante)
            .columna("Tutor", 210, Asignacion::getNombreTutor)
            .columna("Fecha de asignación", 130, a -> Formatos.fecha(a.getFechaAsignacion()))
            .columna("Estado", EstadoAsignacion.class, 100, Asignacion::getEstado);
    private final JTable tabla = Tablas.crear(modelo);
    private final CampoBusqueda txtBuscar = new CampoBusqueda("Buscar por estudiante o tutor…", this::refrescar);
    private final JComboBox<Object> cbEstado = new JComboBox<>();

    public GestionAsignacionesPanel(Navegador navegador) {
        super(SesionActiva.esTutor() ? "Mis asignaciones" : "Asignaciones",
                SesionActiva.esTutor() ? "Estudiantes que le han sido asignados para tutoría."
                        : "Asignación de tutores a estudiantes.");
        cbEstado.addItem(TODOS);
        for (EstadoAsignacion e : EstadoAsignacion.values()) {
            cbEstado.addItem(e);
        }
        cbEstado.setSelectedItem(EstadoAsignacion.ACTIVA);
        cbEstado.addActionListener(e -> refrescar());
        herramientaIzquierda(txtBuscar, cbEstado);

        if (Permisos.puede(Permiso.VER_HISTORIAL)) {
            herramientaDerecha(Botones.secundario("Ver historial", "historial", e -> seleccionado()
                    .ifPresent(a -> navegador.abrirHistorial(a.getNumControl()))));
        }
        if (Permisos.puede(Permiso.EDITAR_ASIGNACIONES)) {
            herramientaDerecha(
                    Botones.secundario("Cambiar estado", "estado", e -> cambiarEstado()),
                    Botones.secundario("Modificar", "editar", e -> editar()),
                    Botones.primario("Nueva asignación", "nuevo", e -> nueva()));
            Tablas.alDobleClic(tabla, modelo, a -> editar());
        }
        if (SesionActiva.esTutor()) {
            tabla.removeColumn(tabla.getColumnModel().getColumn(4));
        }
        contenido(Tablas.scroll(tabla));
    }

    private Optional<Asignacion> seleccionado() {
        Optional<Asignacion> sel = Tablas.seleccionado(tabla, modelo);
        if (sel.isEmpty()) {
            Mensajes.info(this, "Seleccione una asignación de la tabla.");
        }
        return sel;
    }

    private void nueva() {
        Acciones.intentar(this, () -> {
            if (new AsignacionDialog(this, null).mostrar()) {
                refrescar();
                Mensajes.exito(this, "Asignación registrada. El tutor ya puede consultar a este estudiante.");
            }
        });
    }

    private void editar() {
        seleccionado().ifPresent(a -> Acciones.intentar(this, () -> {
            if (new AsignacionDialog(this, a).mostrar()) {
                refrescar();
                Mensajes.exito(this, "Asignación actualizada.");
            }
        }));
    }

    private void cambiarEstado() {
        seleccionado().ifPresent(a -> Acciones.intentar(this, () -> {
            if (new EstadoAsignacionDialog(this, a).mostrar()) {
                refrescar();
                Mensajes.exito(this, "Estado de la asignación actualizado.");
            }
        }));
    }

    @Override
    public void refrescar() {
        Acciones.intentar(this, () -> {
            Object sel = cbEstado.getSelectedItem();
            EstadoAsignacion estado = sel instanceof EstadoAsignacion e ? e : null;
            List<Asignacion> lista = servicio.listar(txtBuscar.getTexto(), estado);
            modelo.setDatos(lista);
            setConteo(lista.size(), "asignación", "asignaciones");
        });
    }
}
