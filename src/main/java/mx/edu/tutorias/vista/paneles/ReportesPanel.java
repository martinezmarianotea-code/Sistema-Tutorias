package mx.edu.tutorias.vista.paneles;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.GridLayout;
import java.nio.file.Path;
import java.time.LocalDate;
import java.util.Optional;
import javax.swing.JComboBox;
import javax.swing.JPanel;
import javax.swing.JTabbedPane;
import mx.edu.tutorias.modelo.ActividadTutor;
import mx.edu.tutorias.modelo.EstadoSesion;
import mx.edu.tutorias.modelo.ResumenGeneral;
import mx.edu.tutorias.modelo.Seguimiento;
import mx.edu.tutorias.modelo.Sesion;
import mx.edu.tutorias.reportes.GeneradorPDF;
import mx.edu.tutorias.seguridad.SesionActiva;
import mx.edu.tutorias.servicio.ReporteServicio;
import mx.edu.tutorias.servicio.ReporteServicio.Informe;
import mx.edu.tutorias.util.Formatos;
import mx.edu.tutorias.vista.componentes.Acciones;
import mx.edu.tutorias.vista.componentes.Archivos;
import mx.edu.tutorias.vista.componentes.Botones;
import mx.edu.tutorias.vista.componentes.CampoFecha;
import mx.edu.tutorias.vista.componentes.Iconos;
import mx.edu.tutorias.vista.componentes.ModeloTabla;
import mx.edu.tutorias.vista.componentes.PanelModulo;
import mx.edu.tutorias.vista.componentes.Tablas;
import mx.edu.tutorias.vista.componentes.TarjetaIndicador;
import mx.edu.tutorias.vista.componentes.Tema;

/** Módulo 8: informes de las actividades de tutoría, con exportación a PDF. */
public class ReportesPanel extends PanelModulo {

    /** Periodos predefinidos para filtrar el informe. */
    private enum Periodo {
        COMPLETO("Todo el registro"),
        MES("Este mes"),
        ULTIMOS_30("Últimos 30 días"),
        CICLO("Ciclo escolar actual"),
        PERSONALIZADO("Personalizado…");

        private final String etiqueta;

        Periodo(String etiqueta) {
            this.etiqueta = etiqueta;
        }

        @Override
        public String toString() {
            return etiqueta;
        }
    }

    private static final String TODAS = "Todas las sesiones";

    private final ReporteServicio servicio = new ReporteServicio();
    private final JComboBox<Periodo> cbPeriodo = new JComboBox<>(Periodo.values());
    private final CampoFecha desde = new CampoFecha(LocalDate.now().withDayOfMonth(1));
    private final CampoFecha hasta = new CampoFecha(LocalDate.now());
    private final JComboBox<Object> cbEstado = new JComboBox<>();
    private final JPanel tarjetas = new JPanel(new GridLayout(1, 0, 12, 0));
    private Informe informe;

    private final ModeloTabla<ActividadTutor> mActividad = new ModeloTabla<ActividadTutor>()
            .columna("Tutor", 210, ActividadTutor::getNombreTutor)
            .columna("Especialidad", 170, ActividadTutor::getEspecialidad)
            .columna("Estudiantes", Integer.class, 90, ActividadTutor::getEstudiantesAsignados)
            .columna("Realizadas", Integer.class, 90, ActividadTutor::getSesionesRealizadas)
            .columna("Pendientes", Integer.class, 90, ActividadTutor::getSesionesPendientes)
            .columna("Canceladas", Integer.class, 90, ActividadTutor::getSesionesCanceladas)
            .columna("Seguimientos", Integer.class, 100, ActividadTutor::getSeguimientos);

    private final ModeloTabla<Sesion> mSesiones = new ModeloTabla<Sesion>()
            .columna("Fecha", 90, s -> Formatos.fecha(s.getFecha()))
            .columna("Hora", 55, s -> Formatos.hora(s.getHora()))
            .columna("Estudiante", 200, Sesion::getNombreEstudiante)
            .columna("Tutor", 190, Sesion::getNombreTutor)
            .columna("Tema", 260, Sesion::getTema)
            .columna("Estado", EstadoSesion.class, 100, Sesion::getEstado);

    private final ModeloTabla<Seguimiento> mAtencion = new ModeloTabla<Seguimiento>()
            .columna("No. control", 85, Seguimiento::getNumControl)
            .columna("Estudiante", 200, Seguimiento::getNombreEstudiante)
            .columna("Tutor", 180, Seguimiento::getNombreTutor)
            .columna("Último seguimiento", 120, s -> Formatos.fecha(s.getFechaSesion()))
            .columna("Observaciones", 330, Seguimiento::getObservaciones);

    public ReportesPanel() {
        super("Informes", "Indicadores y reportes de las actividades de tutoría, generados con la información registrada.");
        cbEstado.addItem(TODAS);
        for (EstadoSesion e : EstadoSesion.values()) {
            cbEstado.addItem(e);
        }
        cbPeriodo.addActionListener(e -> {
            aplicarPeriodo();
            refrescar();
        });
        cbEstado.addActionListener(e -> refrescar());
        desde.setEnabled(false);
        hasta.setEnabled(false);
        herramientaIzquierda(etiqueta("Periodo:"), cbPeriodo, desde, etiqueta("a"), hasta, cbEstado);
        herramientaDerecha(
                Botones.secundario("Actualizar", "actualizar", e -> refrescar()),
                Botones.primario("Exportar PDF", "pdf", e -> exportar()));

        tarjetas.setOpaque(false);
        JTabbedPane pestanas = new JTabbedPane();
        pestanas.addTab("Actividad por tutor", Iconos.get("tutores", 15), Tablas.scroll(Tablas.crear(mActividad)));
        pestanas.addTab("Sesiones del periodo", Iconos.get("sesiones", 15), Tablas.scroll(Tablas.crear(mSesiones)));
        pestanas.addTab("Requieren atención", Iconos.get("alerta", 15), Tablas.scroll(Tablas.crear(mAtencion)));

        JPanel cuerpo = new JPanel(new BorderLayout(0, 16));
        cuerpo.setOpaque(false);
        cuerpo.add(tarjetas, BorderLayout.NORTH);
        cuerpo.add(pestanas, BorderLayout.CENTER);
        contenido(cuerpo);
    }

    private void aplicarPeriodo() {
        Periodo p = (Periodo) cbPeriodo.getSelectedItem();
        LocalDate hoy = LocalDate.now();
        boolean personalizado = p == Periodo.PERSONALIZADO;
        desde.setEnabled(personalizado);
        hasta.setEnabled(personalizado);
        switch (p) {
            case MES -> {
                desde.setFecha(hoy.withDayOfMonth(1));
                hasta.setFecha(hoy.withDayOfMonth(hoy.lengthOfMonth()));
            }
            case ULTIMOS_30 -> {
                desde.setFecha(hoy.minusDays(30));
                hasta.setFecha(hoy);
            }
            case CICLO -> {
                // El ciclo escolar inicia en agosto y termina en julio.
                int anioInicio = hoy.getMonthValue() >= 8 ? hoy.getYear() : hoy.getYear() - 1;
                desde.setFecha(LocalDate.of(anioInicio, 8, 1));
                hasta.setFecha(LocalDate.of(anioInicio + 1, 7, 31));
            }
            default -> {
                // COMPLETO y PERSONALIZADO: no se cambian las fechas.
            }
        }
    }

    private LocalDate fechaDesde() {
        return cbPeriodo.getSelectedItem() == Periodo.COMPLETO ? null : desde.getFecha();
    }

    private LocalDate fechaHasta() {
        return cbPeriodo.getSelectedItem() == Periodo.COMPLETO ? null : hasta.getFecha();
    }

    @Override
    public void refrescar() {
        Acciones.intentar(this, () -> {
            Object sel = cbEstado.getSelectedItem();
            informe = servicio.generar(fechaDesde(), fechaHasta(), sel instanceof EstadoSesion e ? e : null);
            ResumenGeneral r = informe.resumen();
            tarjetas.removeAll();
            tarjeta("Estudiantes", r.getEstudiantes(), (r.getEstudiantes() - r.getAsignacionesActivas()) + " sin tutor", Tema.PRIMARIO);
            tarjeta("Tutores", r.getTutores(), "registrados", Tema.INFO);
            tarjeta("Asignaciones", r.getAsignacionesActivas(), "activas de " + r.getAsignacionesTotales(), Tema.PRIMARIO_OSCURO);
            tarjeta("Realizadas", r.getSesionesRealizadas(), "sesiones en el periodo", Tema.EXITO);
            tarjeta("Pendientes", r.getSesionesPendientes(), "sesiones en el periodo", Tema.ADVERTENCIA);
            tarjeta("Atención", r.getEstudiantesConAtencion(), "estudiantes", Tema.PELIGRO);
            tarjetas.revalidate();
            tarjetas.repaint();
            mActividad.setDatos(informe.actividad());
            mSesiones.setDatos(informe.sesiones());
            mAtencion.setDatos(informe.atencion());
            String periodo = "  ·  Periodo: " + GeneradorPDF.periodo(fechaDesde(), fechaHasta());
            setConteo(informe.sesiones().size(), "sesión listada" + periodo, "sesiones listadas" + periodo);
        });
    }

    private void tarjeta(String titulo, int valor, String detalle, Color color) {
        tarjetas.add(new TarjetaIndicador(titulo, valor, detalle, color));
    }

    private void exportar() {
        refrescar();
        if (informe == null) {
            return;
        }
        Optional<Path> destino = Archivos.elegirDestinoPDF(this, "Informe_Tutorias_" + LocalDate.now() + ".pdf");
        destino.ifPresent(ruta -> {
            if (Acciones.intentar(this, () -> new GeneradorPDF(SesionActiva.getUsuario().getNombreUsuario())
                    .informe(informe, ruta))) {
                Archivos.ofrecerAbrir(this, ruta);
            }
        });
    }
}
