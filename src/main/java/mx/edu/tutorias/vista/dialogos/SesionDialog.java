package mx.edu.tutorias.vista.dialogos;

import java.awt.Component;
import java.time.LocalTime;
import java.util.List;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JTextField;
import mx.edu.tutorias.modelo.Asignacion;
import mx.edu.tutorias.modelo.EstadoSesion;
import mx.edu.tutorias.modelo.Sesion;
import mx.edu.tutorias.servicio.AsignacionServicio;
import mx.edu.tutorias.servicio.SesionServicio;
import mx.edu.tutorias.servicio.ValidacionException;
import mx.edu.tutorias.vista.componentes.CampoFecha;
import mx.edu.tutorias.vista.componentes.CampoHora;
import mx.edu.tutorias.vista.componentes.DialogoFormulario;
import mx.edu.tutorias.vista.componentes.Formulario;

/** Programación (o registro directo) y modificación de una sesión de tutoría. */
public class SesionDialog extends DialogoFormulario {

    private final JComboBox<Asignacion> cbAsignacion = new JComboBox<>();
    private final CampoFecha fecha = new CampoFecha();
    private final CampoHora hora = new CampoHora(LocalTime.of(10, 0));
    private final JTextField txtTema = new JTextField(28);
    private final JComboBox<EstadoSesion> cbEstado =
            new JComboBox<>(new EstadoSesion[] {EstadoSesion.PENDIENTE, EstadoSesion.REALIZADA});

    private final SesionServicio servicio = new SesionServicio();
    private final Sesion original;
    private int idGenerado;

    /** @param sesion null para programar una nueva */
    public SesionDialog(Component padre, Sesion sesion) {
        super(padre, sesion == null ? "Programar sesión" : "Modificar sesión",
                sesion == null ? "Guardar sesión" : "Guardar cambios");
        this.original = sesion;
        txtTema.putClientProperty("JTextField.placeholderText", "Tema que se tratará");

        Formulario f = new Formulario();
        if (sesion == null) {
            List<Asignacion> activas = new AsignacionServicio().listarActivasDelTutor();
            activas.forEach(cbAsignacion::addItem);
            cbAsignacion.setSelectedIndex(-1);
            f.campo("Estudiante", true, cbAsignacion);
        } else {
            f.campo("Estudiante", false, new JLabel(sesion.getNumControl() + " - " + sesion.getNombreEstudiante()));
            fecha.setFecha(sesion.getFecha());
            hora.setHora(sesion.getHora());
            txtTema.setText(sesion.getTema());
        }
        f.campo("Fecha", true, fecha)
         .campo("Hora", true, hora)
         .campo("Tema", true, txtTema);
        if (sesion == null) {
            f.campo("Estado", true, cbEstado);
            f.completo(Formulario.nota("Pendiente: sesión programada (hoy o después). "
                    + "Realizada: sesión que ya se llevó a cabo (hoy o antes)."));
        } else {
            f.campo("Estado", false, new JLabel(sesion.getEstado().getEtiqueta()));
        }
        setFormulario(f);
    }

    @Override
    protected void guardar() {
        Sesion s = new Sesion();
        s.setFecha(fecha.getFecha());
        s.setHora(hora.getHora());
        s.setTema(txtTema.getText());
        if (original == null) {
            Asignacion a = (Asignacion) cbAsignacion.getSelectedItem();
            if (a == null) {
                throw new ValidacionException("Seleccione el estudiante (asignación).");
            }
            s.setIdAsignacion(a.getIdAsignacion());
            s.setEstado((EstadoSesion) cbEstado.getSelectedItem());
            idGenerado = servicio.registrar(s);
        } else {
            s.setIdSesion(original.getIdSesion());
            servicio.actualizar(s);
        }
    }

    /** Estado elegido al registrar (para ofrecer capturar el seguimiento). */
    public EstadoSesion getEstadoRegistrado() {
        return (EstadoSesion) cbEstado.getSelectedItem();
    }

    public int getIdGenerado() {
        return idGenerado;
    }
}
