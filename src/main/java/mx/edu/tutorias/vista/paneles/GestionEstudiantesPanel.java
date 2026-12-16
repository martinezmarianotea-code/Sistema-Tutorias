package mx.edu.tutorias.vista.paneles;

import java.util.List;
import javax.swing.JButton;
import javax.swing.JTable;
import mx.edu.tutorias.modelo.Estudiante;
import mx.edu.tutorias.seguridad.SesionActiva;
import mx.edu.tutorias.servicio.EstudianteServicio;
import mx.edu.tutorias.servicio.Permiso;
import mx.edu.tutorias.servicio.Permisos;
import mx.edu.tutorias.vista.Navegador;
import mx.edu.tutorias.vista.componentes.Acciones;
import mx.edu.tutorias.vista.componentes.Botones;
import mx.edu.tutorias.vista.componentes.CampoBusqueda;
import mx.edu.tutorias.vista.componentes.Mensajes;
import mx.edu.tutorias.vista.componentes.ModeloTabla;
import mx.edu.tutorias.vista.componentes.PanelModulo;
import mx.edu.tutorias.vista.componentes.Tablas;
import mx.edu.tutorias.vista.dialogos.EstudianteDialog;

/** Módulo 2: registro y consulta de estudiantes. */
public class GestionEstudiantesPanel extends PanelModulo {

    private final EstudianteServicio servicio = new EstudianteServicio();
    private final ModeloTabla<Estudiante> modelo = new ModeloTabla<Estudiante>()
            .columna("No. control", 100, Estudiante::getNumControl)
            .columna("Nombre(s)", 170, Estudiante::getNombre)
            .columna("Apellidos", 200, Estudiante::getApellidos)
            .columna("Semestre", Integer.class, 80, Estudiante::getSemestre)
            .columna("Grupo", 70, Estudiante::getGrupo)
            .columna("Teléfono", 120, Estudiante::getTelefono);
    private final JTable tabla = Tablas.crear(modelo);
    private final CampoBusqueda txtBuscar = new CampoBusqueda("Buscar por número de control, nombre o grupo…", this::refrescar);
    private final boolean puedeEditar = Permisos.puede(Permiso.EDITAR_ESTUDIANTES);

    public GestionEstudiantesPanel(Navegador navegador) {
        super(SesionActiva.esTutor() ? "Mis estudiantes" : "Estudiantes",
                SesionActiva.esTutor() ? "Estudiantes que tiene asignados actualmente."
                        : "Registro y consulta de los estudiantes de la escuela.");
        herramientaIzquierda(txtBuscar);
        if (Permisos.puede(Permiso.VER_HISTORIAL)) {
            herramientaDerecha(Botones.secundario("Ver historial", "historial", e -> seleccionado()
                    .ifPresent(est -> navegador.abrirHistorial(est.getNumControl()))));
        }
        if (puedeEditar) {
            JButton editar = Botones.secundario("Modificar", "editar", e -> editar());
            JButton nuevo = Botones.primario("Registrar estudiante", "nuevo", e -> nuevo());
            herramientaDerecha(editar, nuevo);
            Tablas.alDobleClic(tabla, modelo, est -> editar());
        }
        contenido(Tablas.scroll(tabla));
    }

    private java.util.Optional<Estudiante> seleccionado() {
        java.util.Optional<Estudiante> sel = Tablas.seleccionado(tabla, modelo);
        if (sel.isEmpty()) {
            Mensajes.info(this, "Seleccione un estudiante de la tabla.");
        }
        return sel;
    }

    private void nuevo() {
        Acciones.intentar(this, () -> {
            if (new EstudianteDialog(this, null).mostrar()) {
                refrescar();
                Mensajes.exito(this, "Estudiante registrado correctamente.");
            }
        });
    }

    private void editar() {
        seleccionado().ifPresent(est -> Acciones.intentar(this, () -> {
            if (new EstudianteDialog(this, est).mostrar()) {
                refrescar();
                Mensajes.exito(this, "Datos del estudiante actualizados.");
            }
        }));
    }

    @Override
    public void refrescar() {
        Acciones.intentar(this, () -> {
            List<Estudiante> lista = servicio.listar(txtBuscar.getTexto());
            modelo.setDatos(lista);
            setConteo(lista.size(), "estudiante", "estudiantes");
        });
    }
}
