package mx.edu.tutorias.dao;

import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import mx.edu.tutorias.config.ConexionBD;
import mx.edu.tutorias.modelo.ActividadTutor;
import mx.edu.tutorias.modelo.ResumenGeneral;

/**
 * Consultas de agregación para los informes.
 * Toda la información proviene exclusivamente de la base de datos.
 */
public class ReporteDAO {

    /**
     * Resumen general. El periodo (desde/hasta, pueden ser null) aplica
     * únicamente a los conteos de sesiones.
     */
    public ResumenGeneral resumen(LocalDate desde, LocalDate hasta) {
        String filtroFecha = (desde != null ? " AND fecha >= ?" : "") + (hasta != null ? " AND fecha <= ?" : "");
        String sql = "SELECT "
                + "(SELECT COUNT(*) FROM estudiante) AS estudiantes, "
                + "(SELECT COUNT(*) FROM tutor) AS tutores, "
                + "(SELECT COUNT(*) FROM asignacion WHERE estado = 'ACTIVA') AS asig_activas, "
                + "(SELECT COUNT(*) FROM asignacion) AS asig_totales, "
                + "(SELECT COUNT(*) FROM sesion WHERE estado = 'REALIZADA'" + filtroFecha + ") AS realizadas, "
                + "(SELECT COUNT(*) FROM sesion WHERE estado = 'PENDIENTE'" + filtroFecha + ") AS pendientes, "
                + "(SELECT COUNT(*) FROM sesion WHERE estado = 'CANCELADA'" + filtroFecha + ") AS canceladas, "
                + "(SELECT COUNT(*) FROM seguimiento) AS seguimientos, "
                + "(SELECT COUNT(DISTINCT a.num_control) FROM seguimiento sg "
                + "   JOIN sesion s ON s.id_sesion = sg.id_sesion "
                + "   JOIN asignacion a ON a.id_asignacion = s.id_asignacion "
                + "   WHERE sg.requiere_atencion = TRUE AND " + SeguimientoDAO.ES_ULTIMO_DEL_ESTUDIANTE + ") AS atencion";
        try (Connection cn = ConexionBD.obtener();
             PreparedStatement ps = cn.prepareStatement(sql)) {
            int i = 1;
            for (int k = 0; k < 3; k++) {
                if (desde != null) {
                    ps.setDate(i++, Date.valueOf(desde));
                }
                if (hasta != null) {
                    ps.setDate(i++, Date.valueOf(hasta));
                }
            }
            try (ResultSet rs = ps.executeQuery()) {
                rs.next();
                ResumenGeneral r = new ResumenGeneral();
                r.setEstudiantes(rs.getInt("estudiantes"));
                r.setTutores(rs.getInt("tutores"));
                r.setAsignacionesActivas(rs.getInt("asig_activas"));
                r.setAsignacionesTotales(rs.getInt("asig_totales"));
                r.setSesionesRealizadas(rs.getInt("realizadas"));
                r.setSesionesPendientes(rs.getInt("pendientes"));
                r.setSesionesCanceladas(rs.getInt("canceladas"));
                r.setSeguimientos(rs.getInt("seguimientos"));
                r.setEstudiantesConAtencion(rs.getInt("atencion"));
                return r;
            }
        } catch (SQLException ex) {
            throw DatosException.de("generar el resumen", ex);
        }
    }

    /** Actividad de cada tutor en el periodo indicado (fechas opcionales). */
    public List<ActividadTutor> actividadPorTutor(LocalDate desde, LocalDate hasta) {
        String filtroFecha = (desde != null ? " AND s.fecha >= ?" : "") + (hasta != null ? " AND s.fecha <= ?" : "");
        String sql = "SELECT t.id_tutor, CONCAT(t.nombre, ' ', t.apellidos) AS nombre, t.especialidad, "
                + "(SELECT COUNT(*) FROM asignacion a WHERE a.id_tutor = t.id_tutor AND a.estado = 'ACTIVA') AS asignados, "
                + subconteo("REALIZADA", filtroFecha) + " AS realizadas, "
                + subconteo("PENDIENTE", filtroFecha) + " AS pendientes, "
                + subconteo("CANCELADA", filtroFecha) + " AS canceladas, "
                + "(SELECT COUNT(*) FROM seguimiento sg JOIN sesion s ON s.id_sesion = sg.id_sesion "
                + "   JOIN asignacion a ON a.id_asignacion = s.id_asignacion "
                + "   WHERE a.id_tutor = t.id_tutor" + filtroFecha + ") AS seguimientos "
                + "FROM tutor t ORDER BY t.apellidos, t.nombre";
        try (Connection cn = ConexionBD.obtener();
             PreparedStatement ps = cn.prepareStatement(sql)) {
            int i = 1;
            for (int k = 0; k < 4; k++) {
                if (desde != null) {
                    ps.setDate(i++, Date.valueOf(desde));
                }
                if (hasta != null) {
                    ps.setDate(i++, Date.valueOf(hasta));
                }
            }
            List<ActividadTutor> lista = new ArrayList<>();
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    ActividadTutor a = new ActividadTutor();
                    a.setIdTutor(rs.getInt("id_tutor"));
                    a.setNombreTutor(rs.getString("nombre"));
                    a.setEspecialidad(rs.getString("especialidad"));
                    a.setEstudiantesAsignados(rs.getInt("asignados"));
                    a.setSesionesRealizadas(rs.getInt("realizadas"));
                    a.setSesionesPendientes(rs.getInt("pendientes"));
                    a.setSesionesCanceladas(rs.getInt("canceladas"));
                    a.setSeguimientos(rs.getInt("seguimientos"));
                    lista.add(a);
                }
            }
            return lista;
        } catch (SQLException ex) {
            throw DatosException.de("generar la actividad por tutor", ex);
        }
    }

    private String subconteo(String estado, String filtroFecha) {
        return "(SELECT COUNT(*) FROM sesion s JOIN asignacion a ON a.id_asignacion = s.id_asignacion "
                + "WHERE a.id_tutor = t.id_tutor AND s.estado = '" + estado + "'" + filtroFecha + ")";
    }
}
