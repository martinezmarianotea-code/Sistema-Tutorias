package mx.edu.tutorias.vista.paneles;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Font;
import java.awt.GridLayout;
import java.time.LocalDate;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.BoxLayout;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTable;
import mx.edu.tutorias.modelo.EstadoSesion;
import mx.edu.tutorias.modelo.Sesion;
import mx.edu.tutorias.modelo.Usuario;
import mx.edu.tutorias.seguridad.SesionActiva;
import mx.edu.tutorias.servicio.InicioServicio;
import mx.edu.tutorias.servicio.Permiso;
import mx.edu.tutorias.servicio.Permisos;
import mx.edu.tutorias.vista.componentes.Acciones;
import mx.edu.tutorias.util.Formatos;
import mx.edu.tutorias.vista.componentes.ModeloTabla;
import mx.edu.tutorias.vista.componentes.PanelModulo;
import mx.edu.tutorias.vista.componentes.Tablas;
import mx.edu.tutorias.vista.componentes.TarjetaIndicador;
import mx.edu.tutorias.vista.componentes.Tema;

/** Pantalla de inicio: saludo, indicadores del rol y próximas sesiones. */
public class InicioPanel extends PanelModulo {

    private static final Color[] COLORES = {Tema.PRIMARIO, Tema.INFO, Tema.EXITO, Tema.ADVERTENCIA, Tema.PELIGRO};

    private final InicioServicio servicio = new InicioServicio();
    private final JPanel tarjetas = new JPanel(new GridLayout(1, 0, 14, 0));
    private final ModeloTabla<Sesion> modelo = new ModeloTabla<Sesion>()
            .columna("Fecha", 90, s -> Formatos.fecha(s.getFecha()))
            .columna("Hora", 60, s -> Formatos.hora(s.getHora()))
            .columna("Estudiante", 220, Sesion::getNombreEstudiante)
            .columna("Tutor", 200, Sesion::getNombreTutor)
            .columna("Tema", 280, Sesion::getTema)
            .columna("Estado", EstadoSesion.class, 100, Sesion::getEstado);
    private final JLabel lblSinSesiones = new JLabel("No hay sesiones pendientes próximas.");

    public InicioPanel() {
        super(saludo(), Formatos.fechaLarga(LocalDate.now()) + "  ·  " + SesionActiva.getRol().getEtiqueta());
        tarjetas.setOpaque(false);

        JPanel cuerpo = new JPanel();
        cuerpo.setOpaque(false);
        cuerpo.setLayout(new BorderLayout(0, 18));
        cuerpo.add(tarjetas, BorderLayout.NORTH);

        if (Permisos.puede(Permiso.VER_SESIONES)) {
            JTable tabla = Tablas.crear(modelo);
            if (SesionActiva.esTutor()) {
                tabla.removeColumn(tabla.getColumnModel().getColumn(3));
            }
            JPanel bloque = new JPanel(new BorderLayout(0, 8));
            bloque.setOpaque(false);
            JLabel titulo = new JLabel("Próximas sesiones programadas");
            titulo.setFont(Tema.fuente(Font.BOLD, 15f));
            bloque.add(titulo, BorderLayout.NORTH);
            bloque.add(Tablas.scroll(tabla), BorderLayout.CENTER);
            lblSinSesiones.setForeground(Tema.TEXTO_SECUNDARIO);
            bloque.add(lblSinSesiones, BorderLayout.SOUTH);
            cuerpo.add(bloque, BorderLayout.CENTER);
        } else {
            cuerpo.add(ayudaServiciosEscolares(), BorderLayout.CENTER);
        }
        contenido(cuerpo);
    }

    private static String saludo() {
        Usuario u = SesionActiva.getUsuario();
        String nombre = u.getNombreTutor() != null ? u.getNombreTutor() : u.getNombreUsuario();
        return "Bienvenido(a), " + nombre;
    }

    private JPanel ayudaServiciosEscolares() {
        JPanel p = new JPanel();
        p.setLayout(new BoxLayout(p, BoxLayout.Y_AXIS));
        p.setBackground(Tema.SUPERFICIE);
        p.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(Tema.BORDE), BorderFactory.createEmptyBorder(18, 20, 18, 20)));
        JLabel t = new JLabel("¿Qué puede hacer desde aquí?");
        t.setFont(Tema.fuente(Font.BOLD, 15f));
        p.add(t);
        for (String linea : new String[] {
                "•  Estudiantes: registrar, consultar y modificar los datos de los estudiantes.",
                "•  Tutores: registrar a los docentes que darán tutoría y actualizar su información.",
                "•  Usuarios: crear las cuentas de acceso del Director, Coordinador y Tutores."}) {
            JLabel l = new JLabel(linea);
            l.setBorder(BorderFactory.createEmptyBorder(8, 0, 0, 0));
            l.setForeground(Tema.TEXTO_SECUNDARIO);
            p.add(l);
        }
        JPanel envoltura = new JPanel(new BorderLayout());
        envoltura.setOpaque(false);
        envoltura.add(p, BorderLayout.NORTH);
        return envoltura;
    }

    @Override
    public void refrescar() {
        Acciones.intentar(this, () -> {
            List<InicioServicio.Indicador> indicadores = servicio.indicadores();
            tarjetas.removeAll();
            for (int i = 0; i < indicadores.size(); i++) {
                InicioServicio.Indicador ind = indicadores.get(i);
                tarjetas.add(new TarjetaIndicador(ind.titulo(), ind.valor(), ind.detalle(), COLORES[i % COLORES.length]));
            }
            tarjetas.revalidate();
            tarjetas.repaint();
            List<Sesion> proximas = servicio.proximasSesiones(15);
            modelo.setDatos(proximas);
            lblSinSesiones.setVisible(proximas.isEmpty());
        });
    }
}
