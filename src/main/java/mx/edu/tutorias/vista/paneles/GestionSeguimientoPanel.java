package mx.edu.tutorias.vista.paneles;

import java.util.List;
import java.util.Optional;
import javax.swing.JCheckBox;
import javax.swing.JTable;
import mx.edu.tutorias.modelo.Seguimiento;
import mx.edu.tutorias.seguridad.SesionActiva;
import mx.edu.tutorias.servicio.Permiso;
import mx.edu.tutorias.servicio.Permisos;
import mx.edu.tutorias.servicio.SeguimientoServicio;
import mx.edu.tutorias.vista.componentes.Acciones;
import mx.edu.tutorias.vista.componentes.Botones;
import mx.edu.tutorias.vista.componentes.CampoBusqueda;
import mx.edu.tutorias.util.Formatos;
import mx.edu.tutorias.vista.componentes.Mensajes;
import mx.edu.tutorias.vista.componentes.ModeloTabla;
import mx.edu.tutorias.vista.componentes.PanelModulo;
import mx.edu.tutorias.vista.componentes.Tablas;
import mx.edu.tutorias.vista.dialogos.SeguimientoDialog;

/** Módulo 6: seguimiento de estudiantes (observaciones, acuerdos y avances). */
public class GestionSeguimientoPanel extends PanelModulo {

    private final SeguimientoServicio servicio = new SeguimientoServicio();
    private final ModeloTabla<Seguimiento> modelo = new ModeloTabla<Seguimiento>()
            .columna("Fecha sesión", 95, s -> Formatos.fecha(s.getFechaSesion()))
            .columna("No. control", 85, Seguimiento::getNumControl)
            .columna("Estudiante", 190, Seguimiento::getNombreEstudiante)
            .columna("Tutor", 180, Seguimiento::getNombreTutor)
            .columna("Tema", 190, Seguimiento::getTemaSesion)
            .columna("Observaciones", 260, Seguimiento::getObservaciones)
            .columna("Atención", Boolean.class, 80, Seguimiento::isRequiereAtencion);
    private final JTable tabla = Tablas.crear(modelo);
    private final CampoBusqueda txtBuscar = new CampoBusqueda("Buscar por estudiante o tema…", this::refrescar);
    private final JCheckBox chkAtencion = new JCheckBox("Solo los que requieren atención");
    private final boolean puedeEditar = Permisos.puede(Permiso.EDITAR_SEGUIMIENTOS);

    public GestionSeguimientoPanel() {
        super("Seguimiento de estudiantes",
                SesionActiva.esTutor() ? "Observaciones, acuerdos y avances registrados en sus sesiones."
                        : "Observaciones, acuerdos y avances registrados por los tutores.");
        chkAtencion.setOpaque(false);
        chkAtencion.addActionListener(e -> refrescar());
        herramientaIzquierda(txtBuscar, chkAtencion);
        herramientaDerecha(Botones.secundario("Ver detalle", "ver", e -> seleccionado().ifPresent(this::verDetalle)));
        if (puedeEditar) {
            herramientaDerecha(
                    Botones.secundario("Modificar", "editar", e -> editar()),
                    Botones.primario("Registrar seguimiento", "nuevo", e -> nuevo()));
            tabla.removeColumn(tabla.getColumnModel().getColumn(3));
        }
        Tablas.alDobleClic(tabla, modelo, sg -> {
            if (puedeEditar) {
                editar();
            } else {
                verDetalle(sg);
            }
        });
        contenido(Tablas.scroll(tabla));
    }

    private Optional<Seguimiento> seleccionado() {
        Optional<Seguimiento> sel = Tablas.seleccionado(tabla, modelo);
        if (sel.isEmpty()) {
            Mensajes.info(this, "Seleccione un seguimiento de la tabla.");
        }
        return sel;
    }

    private void verDetalle(Seguimiento sg) {
        Acciones.intentar(this, () -> new SeguimientoDialog(this, SeguimientoDialog.Modo.CONSULTAR, sg, 0).mostrar());
    }

    private void nuevo() {
        Acciones.intentar(this, () -> {
            if (new SeguimientoDialog(this, SeguimientoDialog.Modo.NUEVO, null, 0).mostrar()) {
                refrescar();
                Mensajes.exito(this, "Seguimiento registrado.");
            }
        });
    }

    private void editar() {
        seleccionado().ifPresent(sg -> Acciones.intentar(this, () -> {
            if (new SeguimientoDialog(this, SeguimientoDialog.Modo.EDITAR, sg, 0).mostrar()) {
                refrescar();
                Mensajes.exito(this, "Seguimiento actualizado.");
            }
        }));
    }

    @Override
    public void refrescar() {
        Acciones.intentar(this, () -> {
            List<Seguimiento> lista = servicio.listar(txtBuscar.getTexto(), chkAtencion.isSelected());
            modelo.setDatos(lista);
            setConteo(lista.size(), "seguimiento", "seguimientos");
        });
    }
}
