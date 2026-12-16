package mx.edu.tutorias.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import mx.edu.tutorias.config.ConexionBD;
import mx.edu.tutorias.modelo.Seguimiento;

/** Operaciones SQL sobre la tabla SEGUIMIENTO. */
public class SeguimientoDAO {

    private static final String SELECT =
            "SELECT sg.id_seguimiento, sg.id_sesion, sg.observaciones, sg.acuerdos, sg.avances, "
            + "sg.requiere_atencion, sg.fecha_registro, s.fecha AS fecha_sesion, s.tema, "
            + "a.num_control, a.id_tutor, "
            + "CONCAT(e.nombre, ' ', e.apellidos) AS nombre_estudiante, "
            + "CONCAT(t.nombre, ' ', t.apellidos) AS nombre_tutor "
            + "FROM seguimiento sg "
            + "JOIN sesion s ON s.id_sesion = sg.id_sesion "
            + "JOIN asignacion a ON a.id_asignacion = s.id_asignacion "
            + "JOIN estudiante e ON e.num_control = a.num_control "
            + "JOIN tutor t ON t.id_tutor = a.id_tutor ";

    /**
     * Condición SQL: el seguimiento es el más reciente del estudiante
     * (por fecha de sesión y, en empate, por ID). Se usa para saber qué
     * estudiantes requieren atención según su último seguimiento.
     */
    static final String ES_ULTIMO_DEL_ESTUDIANTE =
            "NOT EXISTS (SELECT 1 FROM seguimiento sg2 "
            + "JOIN sesion s2 ON s2.id_sesion = sg2.id_sesion "
            + "JOIN asignacion a2 ON a2.id_asignacion = s2.id_asignacion "
            + "WHERE a2.num_control = a.num_control "
            + "AND (s2.fecha > s.fecha OR (s2.fecha = s.fecha AND sg2.id_seguimiento > sg.id_seguimiento))) ";

    public int insertar(Seguimiento sg) {
        String sql = "INSERT INTO seguimiento (id_sesion, observaciones, acuerdos, avances, requiere_atencion) "
                + "VALUES (?, ?, ?, ?, ?)";
        try (Connection cn = ConexionBD.obtener();
             PreparedStatement ps = cn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setInt(1, sg.getIdSesion());
            ps.setString(2, sg.getObservaciones());
            ps.setString(3, sg.getAcuerdos());
            ps.setString(4, sg.getAvances());
            ps.setBoolean(5, sg.isRequiereAtencion());
            ps.executeUpdate();
            try (ResultSet rs = ps.getGeneratedKeys()) {
                rs.next();
                sg.setIdSeguimiento(rs.getInt(1));
                return sg.getIdSeguimiento();
            }
        } catch (SQLException ex) {
            throw DatosException.de("registrar el seguimiento", ex);
        }
    }

    public void actualizar(Seguimiento sg) {
        String sql = "UPDATE seguimiento SET observaciones = ?, acuerdos = ?, avances = ?, requiere_atencion = ? "
                + "WHERE id_seguimiento = ?";
        try (Connection cn = ConexionBD.obtener();
             PreparedStatement ps = cn.prepareStatement(sql)) {
            ps.setString(1, sg.getObservaciones());
            ps.setString(2, sg.getAcuerdos());
            ps.setString(3, sg.getAvances());
            ps.setBoolean(4, sg.isRequiereAtencion());
            ps.setInt(5, sg.getIdSeguimiento());
            ps.executeUpdate();
        } catch (SQLException ex) {
            throw DatosException.de("actualizar el seguimiento", ex);
        }
    }

    public Optional<Seguimiento> buscarPorId(int id) {
        try (Connection cn = ConexionBD.obtener();
             PreparedStatement ps = cn.prepareStatement(SELECT + "WHERE sg.id_seguimiento = ?")) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? Optional.of(mapear(rs)) : Optional.empty();
            }
        } catch (SQLException ex) {
            throw DatosException.de("buscar el seguimiento", ex);
        }
    }

    /**
     * Lista seguimientos.
     *
     * @param filtro         texto en número de control, estudiante o tema
     * @param idTutor        solo de este tutor (null = todos)
     * @param soloAtencion   solo los marcados como "requiere atención"
     */
    public List<Seguimiento> listar(String filtro, Integer idTutor, boolean soloAtencion) {
        StringBuilder sql = new StringBuilder(SELECT)
                .append("WHERE (a.num_control LIKE ? OR CONCAT(e.nombre, ' ', e.apellidos) LIKE ? OR s.tema LIKE ?) ");
        if (idTutor != null) {
            sql.append("AND a.id_tutor = ? ");
        }
        if (soloAtencion) {
            sql.append("AND sg.requiere_atencion = TRUE ");
        }
        sql.append("ORDER BY s.fecha DESC, sg.id_seguimiento DESC");
        String patron = "%" + (filtro == null ? "" : filtro.trim()) + "%";
        try (Connection cn = ConexionBD.obtener();
             PreparedStatement ps = cn.prepareStatement(sql.toString())) {
            int i = 1;
            ps.setString(i++, patron);
            ps.setString(i++, patron);
            ps.setString(i++, patron);
            if (idTutor != null) {
                ps.setInt(i, idTutor);
            }
            return lista(ps);
        } catch (SQLException ex) {
            throw DatosException.de("consultar los seguimientos", ex);
        }
    }

    /** Historial de seguimientos de un estudiante, del más reciente al más antiguo. */
    public List<Seguimiento> listarPorEstudiante(String numControl) {
        try (Connection cn = ConexionBD.obtener();
             PreparedStatement ps = cn.prepareStatement(SELECT
                     + "WHERE a.num_control = ? ORDER BY s.fecha DESC, sg.id_seguimiento DESC")) {
            ps.setString(1, numControl);
            return lista(ps);
        } catch (SQLException ex) {
            throw DatosException.de("consultar el historial de seguimientos", ex);
        }
    }

    /**
     * Último seguimiento de cada estudiante que requiere atención adicional.
     * Un estudiante deja de aparecer cuando su seguimiento más reciente ya no lo marca.
     */
    public List<Seguimiento> listarEstudiantesConAtencion(Integer idTutor) {
        String sql = SELECT + "WHERE sg.requiere_atencion = TRUE AND " + ES_ULTIMO_DEL_ESTUDIANTE
                + (idTutor != null ? "AND a.id_tutor = ? " : "")
                + "ORDER BY s.fecha DESC";
        try (Connection cn = ConexionBD.obtener();
             PreparedStatement ps = cn.prepareStatement(sql)) {
            if (idTutor != null) {
                ps.setInt(1, idTutor);
            }
            return lista(ps);
        } catch (SQLException ex) {
            throw DatosException.de("consultar estudiantes que requieren atención", ex);
        }
    }

    private List<Seguimiento> lista(PreparedStatement ps) throws SQLException {
        List<Seguimiento> lista = new ArrayList<>();
        try (ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                lista.add(mapear(rs));
            }
        }
        return lista;
    }

    private Seguimiento mapear(ResultSet rs) throws SQLException {
        Seguimiento sg = new Seguimiento();
        sg.setIdSeguimiento(rs.getInt("id_seguimiento"));
        sg.setIdSesion(rs.getInt("id_sesion"));
        sg.setObservaciones(rs.getString("observaciones"));
        sg.setAcuerdos(rs.getString("acuerdos"));
        sg.setAvances(rs.getString("avances"));
        sg.setRequiereAtencion(rs.getBoolean("requiere_atencion"));
        sg.setFechaRegistro(rs.getTimestamp("fecha_registro").toLocalDateTime());
        sg.setFechaSesion(rs.getDate("fecha_sesion").toLocalDate());
        sg.setTemaSesion(rs.getString("tema"));
        sg.setNumControl(rs.getString("num_control"));
        sg.setIdTutor(rs.getInt("id_tutor"));
        sg.setNombreEstudiante(rs.getString("nombre_estudiante"));
        sg.setNombreTutor(rs.getString("nombre_tutor"));
        return sg;
    }
}
