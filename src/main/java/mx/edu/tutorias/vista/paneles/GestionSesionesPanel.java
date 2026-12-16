package mx.edu.tutorias.vista.paneles;

import java.util.List;
import java.util.Optional;
import javax.swing.JComboBox;
import javax.swing.JTable;
import mx.edu.tutorias.modelo.EstadoSesion;
import mx.edu.tutorias.modelo.Sesion;
import mx.edu.tutorias.seguridad.SesionActiva;
import mx.edu.tutorias.servicio.Permiso;
import mx.edu.tutorias.servicio.Permisos;
import mx.edu.tutorias.servicio.SesionServicio;
import mx.edu.tutorias.vista.componentes.Acciones;
import mx.edu.tutorias.vista.componentes.Botones;
import mx.edu.tutorias.vista.componentes.CampoBusqueda;
import mx.edu.tutorias.util.Formatos;
import mx.edu.tutorias.vista.componentes.Mensajes;
import mx.edu.tutorias.vista.componentes.ModeloTabla;
import mx.edu.tutorias.vista.componentes.PanelModulo;
import mx.edu.tutorias.vista.componentes.Tablas;
import mx.edu.tutorias.vista.dialogos.SeguimientoDialog;
import mx.edu.tutorias.vista.dialogos.SesionDialog;

/** Módulo 5: programación y registro de sesiones de tutoría. */
public class GestionSesionesPanel extends PanelModulo {

    private static final String TODAS = "Todas las sesiones";

    private final SesionServicio servicio = new SesionServicio();
    private final ModeloTabla<Sesion> modelo = new ModeloTabla<Sesion>()
            .columna("ID", Integer.class, 45, Sesion::getIdSesion)
            .columna("Fecha", 90, s -> Formatos.fecha(s.getFecha()))
            .columna("Hora", 55, s -> Formatos.hora(s.getHora()))
            .columna("No. control", 85, Sesion::getNumControl)
            .columna("Estudiante", 200, Sesion::getNombreEstudiante)
            .columna("Tutor", 190, Sesion::getNombreTutor)
            .columna("Tema", 260, Sesion::getTema)
            .columna("Estado", EstadoSesion.class, 100, Sesion::getEstado)
            .columna("Seguimientos", Integer.class, 95, Sesion::getTotalSeguimientos);
    private final JTable tabla = Tablas.crear(modelo);
    private final CampoBusqueda txtBuscar = new CampoBusqueda("Buscar por estudiante o tema…", this::refrescar);
    private final JComboBox<Object> cbEstado = new JComboBox<>();

    public GestionSesionesPanel() {
        super(SesionActiva.esTutor() ? "Mis sesiones" : "Sesiones de tutoría",
                SesionActiva.esTutor() ? "Programe, registre y actualice sus sesiones de tutoría."
                        : "Supervisión de las sesiones programadas y realizadas.");
        cbEstado.addItem(TODAS);
        for (EstadoSesion e : EstadoSesion.values()) {
            cbEstado.addItem(e);
        }
        cbEstado.addActionListener(e -> refrescar());
        herramientaIzquierda(txtBuscar, cbEstado);

        if (Permisos.puede(Permiso.EDITAR_SESIONES)) {
            herramientaDerecha(
                    Botones.peligro("Cancelar", "cancelar", e -> cancelar()),
                    Botones.secundario("Marcar realizada", "realizada", e -> marcarRealizada()),
                    Botones.secundario("Seguimiento", "seguimiento", e -> registrarSeguimiento()),
                    Botones.secundario("Modificar", "editar", e -> editar()),
                    Botones.primario("Programar sesión", "nuevo", e -> nueva()));
            Tablas.alDobleClic(tabla, modelo, s -> editar());
            tabla.removeColumn(tabla.getColumnModel().getColumn(5));
        }
        contenido(Tablas.scroll(tabla));
    }

    private Optional<Sesion> seleccionada() {
        Optional<Sesion> sel = Tablas.seleccionado(tabla, modelo);
        if (sel.isEmpty()) {
            Mensajes.info(this, "Seleccione una sesión de la tabla.");
        }
        return sel;
    }

    private void nueva() {
        Acciones.intentar(this, () -> {
            SesionDialog d = new SesionDialog(this, null);
            if (d.mostrar()) {
                refrescar();
                if (d.getEstadoRegistrado() == EstadoSesion.REALIZADA
                        && Mensajes.confirmar(this, "Sesión registrada como realizada.\n¿Desea registrar ahora su seguimiento?")) {
                    abrirSeguimiento(d.getIdGenerado());
                } else {
                    Mensajes.exito(this, "Sesión guardada correctamente.");
                }
            }
        });
    }

    private void editar() {
        seleccionada().ifPresent(s -> Acciones.intentar(this, () -> {
            if (new SesionDialog(this, s).mostrar()) {
                refrescar();
                Mensajes.exito(this, "Sesión actualizada.");
            }
        }));
    }

    private void marcarRealizada() {
        seleccionada().ifPresent(s -> {
            boolean ok = Acciones.intentar(this, () -> servicio.marcarRealizada(s.getIdSesion()));
            if (ok) {
                refrescar();
                if (Mensajes.confirmar(this, "La sesión se marcó como realizada.\n¿Desea registrar ahora su seguimiento?")) {
                    abrirSeguimiento(s.getIdSesion());
                }
            }
        });
    }

    private void cancelar() {
        seleccionada().ifPresent(s -> {
            if (Mensajes.confirmar(this, "¿Cancelar la sesión del " + Formatos.fecha(s.getFecha())
                    + " con " + s.getNombreEstudiante() + "?")) {
                if (Acciones.intentar(this, () -> servicio.cancelar(s.getIdSesion()))) {
                    refrescar();
                }
            }
        });
    }

    private void registrarSeguimiento() {
        seleccionada().ifPresent(s -> {
            if (s.getEstado() != EstadoSesion.REALIZADA) {
                Mensajes.advertencia(this, "Solo se puede registrar seguimiento de sesiones realizadas.\n"
                        + "Primero marque la sesión como realizada.");
                return;
            }
            abrirSeguimiento(s.getIdSesion());
        });
    }

    private void abrirSeguimiento(int idSesion) {
        Acciones.intentar(this, () -> {
            if (new SeguimientoDialog(this, SeguimientoDialog.Modo.NUEVO, null, idSesion).mostrar()) {
                refrescar();
                Mensajes.exito(this, "Seguimiento registrado.");
            }
        });
    }

    @Override
    public void refrescar() {
        Acciones.intentar(this, () -> {
            Object sel = cbEstado.getSelectedItem();
            EstadoSesion estado = sel instanceof EstadoSesion e ? e : null;
            List<Sesion> lista = servicio.listar(txtBuscar.getTexto(), estado, null, null);
            modelo.setDatos(lista);
            setConteo(lista.size(), "sesión", "sesiones");
        });
    }
}
