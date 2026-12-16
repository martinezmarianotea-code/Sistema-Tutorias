package mx.edu.tutorias;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assumptions.assumeTrue;

import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import mx.edu.tutorias.modelo.Asignacion;
import mx.edu.tutorias.modelo.EstadoAsignacion;
import mx.edu.tutorias.modelo.EstadoSesion;
import mx.edu.tutorias.modelo.EstadoUsuario;
import mx.edu.tutorias.modelo.Estudiante;
import mx.edu.tutorias.modelo.Rol;
import mx.edu.tutorias.modelo.Seguimiento;
import mx.edu.tutorias.modelo.Sesion;
import mx.edu.tutorias.modelo.Tutor;
import mx.edu.tutorias.modelo.Usuario;
import mx.edu.tutorias.reportes.GeneradorPDF;
import mx.edu.tutorias.seguridad.SesionActiva;
import mx.edu.tutorias.servicio.AccesoDenegadoException;
import mx.edu.tutorias.servicio.AsignacionServicio;
import mx.edu.tutorias.servicio.EstudianteServicio;
import mx.edu.tutorias.servicio.HistorialServicio;
import mx.edu.tutorias.servicio.InicioServicio;
import mx.edu.tutorias.servicio.ReporteServicio;
import mx.edu.tutorias.servicio.SeguimientoServicio;
import mx.edu.tutorias.servicio.SesionServicio;
import mx.edu.tutorias.servicio.TutorServicio;
import mx.edu.tutorias.servicio.UsuarioServicio;
import mx.edu.tutorias.servicio.ValidacionException;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

/**
 * Pruebas de integración: ejecutan los servicios reales contra MySQL,
 * con la base de datos recreada desde los scripts del proyecto antes de cada prueba.
 * Se omiten automáticamente si no hay servidor disponible.
 */
class ReglasNegocioTest {

    private final UsuarioServicio usuarios = new UsuarioServicio();
    private final EstudianteServicio estudiantes = new EstudianteServicio();
    private final TutorServicio tutores = new TutorServicio();
    private final AsignacionServicio asignaciones = new AsignacionServicio();
    private final SesionServicio sesiones = new SesionServicio();
    private final SeguimientoServicio seguimientos = new SeguimientoServicio();
    private final HistorialServicio historial = new HistorialServicio();
    private final ReporteServicio reportes = new ReporteServicio();

    @BeforeAll
    static void requiereServidor() {
        assumeTrue(BaseDatosPrueba.disponible(), "Sin servidor MySQL de pruebas: se omiten las pruebas de integración");
    }

    @BeforeEach
    void prepararBase() throws Exception {
        BaseDatosPrueba.recrear();
        SesionActiva.cerrar();
    }

    @AfterEach
    void salir() {
        SesionActiva.cerrar();
    }

    private void entrar(String usuario, String contrasena) {
        usuarios.iniciarSesion(usuario, contrasena);
    }

    // ================================================================ login
    @Nested
    class InicioDeSesion {

        @Test
        void cadaRolIngresaConSuContrasena() {
            assertEquals(Rol.SERVICIOS_ESCOLARES, usuarios.iniciarSesion("admin", "admin123").getRol());
            assertEquals(Rol.COORDINADOR, usuarios.iniciarSesion("coordinador", "coord123").getRol());
            assertEquals(Rol.DIRECTOR, usuarios.iniciarSesion("director", "director123").getRol());
            Usuario t = usuarios.iniciarSesion("lgarcia", "tutor123");
            assertEquals(Rol.TUTOR, t.getRol());
            assertEquals(1, t.getIdTutor());
        }

        @Test
        void contrasenaIncorrectaOUsuarioInexistenteNoEntran() {
            ValidacionException e = assertThrows(ValidacionException.class, () -> usuarios.iniciarSesion("admin", "mala"));
            assertEquals("Usuario o contraseña incorrectos.", e.getMessage());
            assertThrows(ValidacionException.class, () -> usuarios.iniciarSesion("nadie", "admin123"));
            assertFalse(SesionActiva.hayUsuario());
        }

        @Test
        void cuentaInactivaNoEntra() {
            entrar("admin", "admin123");
            Usuario coord = usuarios.listar("coordinador").get(0);
            usuarios.cambiarEstado(coord.getIdUsuario(), EstadoUsuario.INACTIVO);
            SesionActiva.cerrar();
            ValidacionException e = assertThrows(ValidacionException.class, () -> usuarios.iniciarSesion("coordinador", "coord123"));
            assertTrue(e.getMessage().contains("inactiva"));
        }

        @Test
        void cambiarMiContrasena() {
            entrar("director", "director123");
            assertThrows(ValidacionException.class, () -> usuarios.cambiarMiContrasena("incorrecta", "nueva123", "nueva123"));
            usuarios.cambiarMiContrasena("director123", "nueva123", "nueva123");
            SesionActiva.cerrar();
            assertThrows(ValidacionException.class, () -> usuarios.iniciarSesion("director", "director123"));
            assertEquals(Rol.DIRECTOR, usuarios.iniciarSesion("director", "nueva123").getRol());
        }
    }

    // ========================================================= estudiantes
    @Nested
    class Estudiantes {

        @Test
        void serviciosEscolaresRegistraYModifica() {
            entrar("admin", "admin123");
            estudiantes.registrar(new Estudiante("26001", "  Luis ", "Pérez  Gómez", 1, "a", "971-555-0000"));
            Estudiante e = estudiantes.buscar("26001");
            assertEquals("Luis", e.getNombre());
            assertEquals("Pérez Gómez", e.getApellidos());
            assertEquals("A", e.getGrupo());
            assertEquals("9715550000", e.getTelefono());
            e.setTelefono("9710000000");
            estudiantes.actualizar(e);
            assertEquals("9710000000", estudiantes.buscar("26001").getTelefono());
        }

        @Test
        void numeroDeControlDuplicadoSeRechaza() {
            entrar("admin", "admin123");
            ValidacionException ex = assertThrows(ValidacionException.class, () ->
                    estudiantes.registrar(new Estudiante("25001", "Otro", "Alumno", 1, "A", "9710000000")));
            assertTrue(ex.getMessage().contains("Ya existe"));
        }

        @Test
        void registroIncompletoSeRechaza() {
            entrar("admin", "admin123");
            assertThrows(ValidacionException.class, () ->
                    estudiantes.registrar(new Estudiante("26002", "", "Apellido", 1, "A", "9710000000")));
            assertThrows(ValidacionException.class, () ->
                    estudiantes.registrar(new Estudiante("26002", "Ana", "Ruiz", 1, "A", "123")));
        }

        @Test
        void directorNoPuedeRegistrar() {
            entrar("director", "director123");
            assertThrows(AccesoDenegadoException.class, () ->
                    estudiantes.registrar(new Estudiante("26003", "Ana", "Ruiz", 1, "A", "9710000000")));
        }

        @Test
        void tutorSoloVeASusEstudiantes() {
            entrar("lgarcia", "tutor123");
            List<Estudiante> mios = estudiantes.listar("");
            assertEquals(3, mios.size());
            assertThrows(AccesoDenegadoException.class, () -> estudiantes.buscar("25003"));
        }
    }

    // ============================================================ tutores
    @Nested
    class Tutores {

        @Test
        void correoDuplicadoSeRechaza() {
            entrar("admin", "admin123");
            Tutor t = new Tutor(0, "Nuevo", "Tutor", "9710000000", "LAURA.GARCIA@esg3.edu.mx", "Artes");
            assertThrows(ValidacionException.class, () -> tutores.registrar(t));
        }

        @Test
        void registraYDevuelveId() {
            entrar("admin", "admin123");
            int id = tutores.registrar(new Tutor(0, "Rosa", "Vera", "9710000000", "rosa@esg3.edu.mx", "Artes"));
            assertEquals("rosa@esg3.edu.mx", tutores.buscar(id).getCorreo());
        }
    }

    // ======================================================= asignaciones
    @Nested
    class Asignaciones {

        @Test
        void estudianteConTutorActivoNoSePuedeReasignar() {
            entrar("coordinador", "coord123");
            ValidacionException ex = assertThrows(ValidacionException.class,
                    () -> asignaciones.registrar("25001", 2, LocalDate.now()));
            assertTrue(ex.getMessage().contains("ya tiene un tutor"));
        }

        @Test
        void estudianteOTutorInexistenteSeRechaza() {
            entrar("coordinador", "coord123");
            assertThrows(ValidacionException.class, () -> asignaciones.registrar("99999", 1, LocalDate.now()));
            assertThrows(ValidacionException.class, () -> asignaciones.registrar("24004", 999, LocalDate.now()));
        }

        @Test
        void asignaEstudianteSinTutorYElTutorLoVe() {
            entrar("coordinador", "coord123");
            int id = asignaciones.registrar("24004", 4, LocalDate.now());
            assertEquals(EstadoAsignacion.ACTIVA, asignaciones.buscar(id).getEstado());
            SesionActiva.cerrar();
            entrar("acruz", "tutor123");
            assertTrue(estudiantes.listar("").stream().anyMatch(e -> e.getNumControl().equals("24004")));
        }

        @Test
        void fechaFuturaSeRechaza() {
            entrar("coordinador", "coord123");
            assertThrows(ValidacionException.class, () -> asignaciones.registrar("24004", 4, LocalDate.now().plusDays(1)));
        }

        @Test
        void finalizarCancelaSesionesPendientes() {
            entrar("coordinador", "coord123");
            assertEquals(1, asignaciones.sesionesPendientes(1));
            asignaciones.cambiarEstado(1, EstadoAsignacion.FINALIZADA, true);
            assertEquals(0, asignaciones.sesionesPendientes(1));
            assertEquals(EstadoAsignacion.FINALIZADA, asignaciones.buscar(1).getEstado());
            // Ahora el estudiante puede recibir un nuevo tutor.
            asignaciones.registrar("25001", 2, LocalDate.now());
        }

        @Test
        void noSeReactivaSiYaHayOtraActiva() {
            entrar("coordinador", "coord123");
            // La asignación 10 (FINALIZADA) es del mismo estudiante que la 11 (ACTIVA).
            assertThrows(ValidacionException.class, () -> asignaciones.cambiarEstado(10, EstadoAsignacion.ACTIVA, false));
        }

        @Test
        void conSesionesNoSeCambiaElTutor() {
            entrar("coordinador", "coord123");
            Asignacion a = asignaciones.buscar(1);
            a.setIdTutor(2);
            assertThrows(ValidacionException.class, () -> asignaciones.actualizar(a));
        }

        @Test
        void tutorSoloVeSusAsignaciones() {
            entrar("mlopez", "tutor123");
            assertTrue(asignaciones.listar("", null).stream().allMatch(a -> a.getIdTutor() == 2));
            assertThrows(AccesoDenegadoException.class, () -> asignaciones.buscar(1));
            assertThrows(AccesoDenegadoException.class, () -> asignaciones.registrar("24004", 2, LocalDate.now()));
        }
    }

    // ============================================================ sesiones
    @Nested
    class Sesiones {

        private Sesion nueva(int idAsignacion, LocalDate fecha, LocalTime hora, EstadoSesion estado) {
            Sesion s = new Sesion();
            s.setIdAsignacion(idAsignacion);
            s.setFecha(fecha);
            s.setHora(hora);
            s.setTema("Tema de prueba");
            s.setEstado(estado);
            return s;
        }

        @Test
        void tutorProgramaYRealizaUnaSesion() {
            entrar("lgarcia", "tutor123");
            int id = sesiones.registrar(nueva(1, LocalDate.now(), LocalTime.of(12, 0), EstadoSesion.PENDIENTE));
            sesiones.marcarRealizada(id);
            assertEquals(EstadoSesion.REALIZADA, sesiones.buscar(id).getEstado());
        }

        @Test
        void pendienteEnElPasadoORealizadaEnElFuturoSeRechazan() {
            entrar("lgarcia", "tutor123");
            assertThrows(ValidacionException.class, () ->
                    sesiones.registrar(nueva(1, LocalDate.now().minusDays(1), LocalTime.of(12, 0), EstadoSesion.PENDIENTE)));
            assertThrows(ValidacionException.class, () ->
                    sesiones.registrar(nueva(1, LocalDate.now().plusDays(1), LocalTime.of(12, 0), EstadoSesion.REALIZADA)));
        }

        @Test
        void noSePuedeMarcarRealizadaUnaSesionFutura() {
            entrar("lgarcia", "tutor123");
            assertThrows(ValidacionException.class, () -> sesiones.marcarRealizada(3));
        }

        @Test
        void empalmeDeHorarioSeRechaza() {
            entrar("lgarcia", "tutor123");
            Sesion s3 = sesiones.buscar(3);
            ValidacionException ex = assertThrows(ValidacionException.class, () ->
                    sesiones.registrar(nueva(2, s3.getFecha(), s3.getHora(), EstadoSesion.PENDIENTE)));
            assertTrue(ex.getMessage().contains("otra sesión"));
        }

        @Test
        void tutorNoModificaSesionesAjenas() {
            entrar("mlopez", "tutor123");
            assertThrows(AccesoDenegadoException.class, () -> sesiones.cancelar(3));
            assertThrows(AccesoDenegadoException.class, () ->
                    sesiones.registrar(nueva(1, LocalDate.now(), LocalTime.of(12, 0), EstadoSesion.PENDIENTE)));
        }

        @Test
        void soloAsignacionesActivas() {
            entrar("mlopez", "tutor123");
            // La asignación 10 está FINALIZADA.
            assertThrows(ValidacionException.class, () ->
                    sesiones.registrar(nueva(10, LocalDate.now(), LocalTime.of(12, 0), EstadoSesion.PENDIENTE)));
        }

        @Test
        void cancelarSoloPendientes() {
            entrar("lgarcia", "tutor123");
            sesiones.cancelar(3);
            assertEquals(EstadoSesion.CANCELADA, sesiones.buscar(3).getEstado());
            assertThrows(ValidacionException.class, () -> sesiones.cancelar(3));
            assertThrows(ValidacionException.class, () -> sesiones.cancelar(1));
        }

        @Test
        void coordinadorConsultaPeroNoProgramaSesiones() {
            entrar("coordinador", "coord123");
            assertEquals(15, sesiones.listar("", null, null, null).size());
            assertThrows(AccesoDenegadoException.class, () ->
                    sesiones.registrar(nueva(1, LocalDate.now(), LocalTime.of(12, 0), EstadoSesion.PENDIENTE)));
        }
    }

    // ========================================================= seguimiento
    @Nested
    class SeguimientoEHistorial {

        private Seguimiento seg(int idSesion, boolean atencion) {
            Seguimiento sg = new Seguimiento();
            sg.setIdSesion(idSesion);
            sg.setObservaciones("Observación");
            sg.setAcuerdos("Acuerdo");
            sg.setAvances("Avance");
            sg.setRequiereAtencion(atencion);
            return sg;
        }

        @Test
        void soloEnSesionesRealizadas() {
            entrar("lgarcia", "tutor123");
            assertThrows(ValidacionException.class, () -> seguimientos.registrar(seg(3, false)));
            int id = seguimientos.registrar(seg(1, false));
            assertEquals("Observación", seguimientos.buscar(id).getObservaciones());
        }

        @Test
        void fechaDeRegistroEnHoraLocalSinImportarLaZonaDelServidor() {
            entrar("lgarcia", "tutor123");
            int id = seguimientos.registrar(seg(1, false));
            java.time.LocalDateTime registro = seguimientos.buscar(id).getFechaRegistro();
            long minutos = Math.abs(java.time.Duration.between(registro, java.time.LocalDateTime.now()).toMinutes());
            assertTrue(minutos <= 2, "Hora de registro desfasada: " + registro);
        }

        @Test
        void proximasSesionesSegunLaFechaLocal() {
            entrar("lgarcia", "tutor123");
            assertTrue(sesiones.proximas(50).stream().noneMatch(s -> s.getFecha().isBefore(LocalDate.now())));
            assertTrue(sesiones.proximas(50).stream().anyMatch(s -> s.getIdSesion() == 3));
        }

        @Test
        void camposObligatorios() {
            entrar("lgarcia", "tutor123");
            Seguimiento sg = seg(1, false);
            sg.setAcuerdos("   ");
            assertThrows(ValidacionException.class, () -> seguimientos.registrar(sg));
        }

        @Test
        void atencionSegunElUltimoSeguimiento() {
            entrar("mlopez", "tutor123");
            // 25004 (asignación 4) requiere atención según su último seguimiento (sesión 7).
            assertTrue(seguimientos.estudiantesConAtencion().stream().anyMatch(s -> s.getNumControl().equals("25004")));
            Sesion s = new Sesion();
            s.setIdAsignacion(4);
            s.setFecha(LocalDate.now());
            s.setHora(LocalTime.of(13, 0));
            s.setTema("Seguimiento de asistencia");
            s.setEstado(EstadoSesion.REALIZADA);
            int idSesion = sesiones.registrar(s);
            seguimientos.registrar(seg(idSesion, false));
            assertFalse(seguimientos.estudiantesConAtencion().stream().anyMatch(x -> x.getNumControl().equals("25004")));
        }

        @Test
        void historialOrdenadoPorFechaYConTutorActual() {
            entrar("coordinador", "coord123");
            HistorialServicio.Historial h = historial.consultar("23003");
            assertEquals("Josefina Ramírez Toledo", h.asignacionActual().orElseThrow().getNombreTutor());
            assertEquals(2, h.asignaciones().size());
            assertEquals(2, h.seguimientos().size());
            assertTrue(h.sesiones().get(0).getFecha().isAfter(h.sesiones().get(1).getFecha()));
        }

        @Test
        void tutorNoConsultaHistorialDeOtrosEstudiantes() {
            entrar("lgarcia", "tutor123");
            historial.consultar("25001");
            assertThrows(AccesoDenegadoException.class, () -> historial.consultar("25003"));
        }

        @Test
        void serviciosEscolaresNoConsultaHistorial() {
            entrar("admin", "admin123");
            assertThrows(AccesoDenegadoException.class, () -> historial.consultar("25001"));
        }
    }

    // ============================================================ informes
    @Nested
    class Informes {

        @Test
        void resumenCoincideConLosDatos() {
            entrar("director", "director123");
            ReporteServicio.Informe inf = reportes.generar(null, null, null);
            assertEquals(14, inf.resumen().getEstudiantes());
            assertEquals(5, inf.resumen().getTutores());
            assertEquals(10, inf.resumen().getAsignacionesActivas());
            assertEquals(10, inf.resumen().getSesionesRealizadas());
            assertEquals(4, inf.resumen().getSesionesPendientes());
            assertEquals(1, inf.resumen().getSesionesCanceladas());
            assertEquals(4, inf.resumen().getEstudiantesConAtencion());
            assertEquals(5, inf.actividad().size());
            int realizadasPorTutor = inf.actividad().stream().mapToInt(a -> a.getSesionesRealizadas()).sum();
            assertEquals(10, realizadasPorTutor);
        }

        @Test
        void periodoFiltraSesiones() {
            entrar("coordinador", "coord123");
            ReporteServicio.Informe inf = reportes.generar(LocalDate.now().minusDays(30), LocalDate.now(), null);
            assertTrue(inf.sesiones().stream().allMatch(s -> !s.getFecha().isBefore(LocalDate.now().minusDays(30))
                    && !s.getFecha().isAfter(LocalDate.now())));
            assertThrows(ValidacionException.class, () -> reportes.generar(LocalDate.now(), LocalDate.now().minusDays(1), null));
        }

        @Test
        void tutorNoGeneraInformes() {
            entrar("lgarcia", "tutor123");
            assertThrows(AccesoDenegadoException.class, () -> reportes.generar(null, null, null));
        }

        @Test
        void indicadoresDeInicioPorRol() {
            entrar("lgarcia", "tutor123");
            List<InicioServicio.Indicador> ind = new InicioServicio().indicadores();
            assertEquals(3, ind.get(0).valor());
            SesionActiva.cerrar();
            entrar("admin", "admin123");
            assertEquals(14, new InicioServicio().indicadores().get(0).valor());
        }

        @Test
        void generaPdfsValidos(@TempDir Path dir) throws Exception {
            entrar("director", "director123");
            Path informe = dir.resolve("informe.pdf");
            new GeneradorPDF("director").informe(reportes.generar(null, null, null), informe);
            Path hist = dir.resolve("historial.pdf");
            new GeneradorPDF("director").historial(historial.consultar("25001"), hist);
            for (Path p : new Path[] {informe, hist}) {
                byte[] bytes = Files.readAllBytes(p);
                assertTrue(bytes.length > 1500, p + " demasiado pequeño");
                assertEquals("%PDF", new String(bytes, 0, 4));
            }
        }
    }

    // ===================================================== instalador de BD
    @Nested
    class CrearBaseDeDatos {

        @Test
        void creaLaBaseDesdeElProgramaYNoPisaUnaExistente() throws Exception {
            mx.edu.tutorias.config.ConfigBD c = BaseDatosPrueba.config();
            c.setBaseDatos("tutorias_instalador");
            String url = "jdbc:mysql://" + c.getHost() + ":" + c.getPuerto() + "/?useSSL=false&allowPublicKeyRetrieval=true";
            try (java.sql.Connection cn = java.sql.DriverManager.getConnection(url, c.getUsuario(), c.getContrasena());
                 java.sql.Statement st = cn.createStatement()) {
                st.execute("DROP DATABASE IF EXISTS tutorias_instalador");
                try {
                    mx.edu.tutorias.config.InstaladorBD.crear(c, true);
                    java.sql.ResultSet rs = st.executeQuery(
                            "SELECT COUNT(*), MAX(apellidos LIKE '%García%') FROM tutorias_instalador.tutor");
                    rs.next();
                    assertEquals(5, rs.getInt(1));
                    assertEquals(1, rs.getInt(2), "Acentos mal guardados");
                    rs = st.executeQuery("SELECT COUNT(*) FROM tutorias_instalador.usuario");
                    rs.next();
                    assertEquals(7, rs.getInt(1));
                    mx.edu.tutorias.dao.DatosException e = assertThrows(mx.edu.tutorias.dao.DatosException.class,
                            () -> mx.edu.tutorias.config.InstaladorBD.crear(c, false));
                    assertTrue(e.getMessage().contains("ya existe"));
                    rs = st.executeQuery("SELECT COUNT(*) FROM tutorias_instalador.estudiante");
                    rs.next();
                    assertEquals(14, rs.getInt(1), "No debe borrar datos existentes");
                } finally {
                    st.execute("DROP DATABASE IF EXISTS tutorias_instalador");
                }
            }
        }

        @Test
        void sinDatosDePruebaSoloCreaLasCuentasIniciales() throws Exception {
            mx.edu.tutorias.config.ConfigBD c = BaseDatosPrueba.config();
            c.setBaseDatos("tutorias_instalador2");
            String url = "jdbc:mysql://" + c.getHost() + ":" + c.getPuerto() + "/?useSSL=false&allowPublicKeyRetrieval=true";
            try (java.sql.Connection cn = java.sql.DriverManager.getConnection(url, c.getUsuario(), c.getContrasena());
                 java.sql.Statement st = cn.createStatement()) {
                st.execute("DROP DATABASE IF EXISTS tutorias_instalador2");
                try {
                    mx.edu.tutorias.config.InstaladorBD.crear(c, false);
                    mx.edu.tutorias.config.ConexionBD.configurar(c);
                    assertEquals(Rol.SERVICIOS_ESCOLARES, usuarios.iniciarSesion("admin", "admin123").getRol());
                    java.sql.ResultSet rs = st.executeQuery("SELECT COUNT(*) FROM tutorias_instalador2.estudiante");
                    rs.next();
                    assertEquals(0, rs.getInt(1));
                } finally {
                    st.execute("DROP DATABASE IF EXISTS tutorias_instalador2");
                }
            }
        }
    }

    // ============================================================ usuarios
    @Nested
    class Usuarios {

        @Test
        void creaCuentaDeTutorYPuedeEntrar() {
            entrar("admin", "admin123");
            usuarios.crear("pjimenez", "clave123", "clave123", Rol.TUTOR, 5);
            assertThrows(ValidacionException.class, () -> usuarios.crear("otra", "clave123", "clave123", Rol.TUTOR, 5));
            assertThrows(ValidacionException.class, () -> usuarios.crear("pjimenez", "clave123", "clave123", Rol.DIRECTOR, null));
            SesionActiva.cerrar();
            assertEquals(5, usuarios.iniciarSesion("pjimenez", "clave123").getIdTutor());
        }

        @Test
        void rolTutorExigeTutorVinculado() {
            entrar("admin", "admin123");
            assertThrows(ValidacionException.class, () -> usuarios.crear("sintutor", "clave123", "clave123", Rol.TUTOR, null));
        }

        @Test
        void noSePuedeDesactivarASiMismoNiAlUltimoAdministrador() {
            entrar("admin", "admin123");
            Usuario yo = SesionActiva.getUsuario();
            assertThrows(ValidacionException.class, () -> usuarios.cambiarEstado(yo.getIdUsuario(), EstadoUsuario.INACTIVO));
            assertThrows(ValidacionException.class, () -> usuarios.actualizar(yo.getIdUsuario(), "admin", Rol.DIRECTOR, null));
        }

        @Test
        void restablecerContrasena() {
            entrar("admin", "admin123");
            Usuario coord = usuarios.listar("coordinador").get(0);
            usuarios.restablecerContrasena(coord.getIdUsuario(), "nueva456", "nueva456");
            SesionActiva.cerrar();
            assertEquals(Rol.COORDINADOR, usuarios.iniciarSesion("coordinador", "nueva456").getRol());
        }

        @Test
        void soloServiciosEscolaresAdministraCuentas() {
            entrar("coordinador", "coord123");
            assertThrows(AccesoDenegadoException.class, () -> usuarios.listar(""));
        }
    }
}
