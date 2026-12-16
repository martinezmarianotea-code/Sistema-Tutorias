package mx.edu.tutorias.dao;

import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import mx.edu.tutorias.config.ConexionBD;
import mx.edu.tutorias.modelo.Asignacion;
import mx.edu.tutorias.modelo.EstadoAsignacion;

/** Operaciones SQL sobre la tabla ASIGNACION. */
public class AsignacionDAO {

    private static final String SELECT =
            "SELECT a.id_asignacion, a.num_control, a.id_tutor, a.fecha_asignacion, a.estado, "
            + "CONCAT(e.nombre, ' ', e.apellidos) AS nombre_estudiante, "
            + "CONCAT(e.semestre, '° ', e.grupo) AS grupo_estudiante, "
            + "CONCAT(t.nombre, ' ', t.apellidos) AS nombre_tutor "
            + "FROM asignacion a "
            + "JOIN estudiante e ON e.num_control = a.num_control "
            + "JOIN tutor t ON t.id_tutor = a.id_tutor ";

    public int insertar(Asignacion a) {
        String sql = "INSERT INTO asignacion (num_control, id_tutor, fecha_asignacion, estado) VALUES (?, ?, ?, ?)";
        try (Connection cn = ConexionBD.obtener();
             PreparedStatement ps = cn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, a.getNumControl());
            ps.setInt(2, a.getIdTutor());
            ps.setDate(3, Date.valueOf(a.getFechaAsignacion()));
            ps.setString(4, a.getEstado().name());
            ps.executeUpdate();
            try (ResultSet rs = ps.getGeneratedKeys()) {
                rs.next();
                a.setIdAsignacion(rs.getInt(1));
                return a.getIdAsignacion();
            }
        } catch (SQLException ex) {
            throw DatosException.de("registrar la asignación", ex);
        }
    }

    public void actualizar(Asignacion a) {
        String sql = "UPDATE asignacion SET num_control = ?, id_tutor = ?, fecha_asignacion = ? WHERE id_asignacion = ?";
        try (Connection cn = ConexionBD.obtener();
             PreparedStatement ps = cn.prepareStatement(sql)) {
            ps.setString(1, a.getNumControl());
            ps.setInt(2, a.getIdTutor());
            ps.setDate(3, Date.valueOf(a.getFechaAsignacion()));
            ps.setInt(4, a.getIdAsignacion());
            ps.executeUpdate();
        } catch (SQLException ex) {
            throw DatosException.de("actualizar la asignación", ex);
        }
    }

    /**
     * Cambia el estado de la asignación. Si {@code cancelarPendientes} es verdadero,
     * en la misma transacción cancela las sesiones PENDIENTES de esa asignación.
     */
    public void cambiarEstado(int idAsignacion, EstadoAsignacion estado, boolean cancelarPendientes) {
        try (Connection cn = ConexionBD.obtener()) {
            cn.setAutoCommit(false);
            try (PreparedStatement ps = cn.prepareStatement(
                    "UPDATE asignacion SET estado = ? WHERE id_asignacion = ?")) {
                ps.setString(1, estado.name());
                ps.setInt(2, idAsignacion);
                ps.executeUpdate();
                if (cancelarPendientes) {
                    try (PreparedStatement ps2 = cn.prepareStatement(
                            "UPDATE sesion SET estado = 'CANCELADA' WHERE id_asignacion = ? AND estado = 'PENDIENTE'")) {
                        ps2.setInt(1, idAsignacion);
                        ps2.executeUpdate();
                    }
                }
                cn.commit();
            } catch (SQLException ex) {
                cn.rollback();
                throw ex;
            }
        } catch (SQLException ex) {
            throw DatosException.de("cambiar el estado de la asignación", ex);
        }
    }

    public Optional<Asignacion> buscarPorId(int idAsignacion) {
        try (Connection cn = ConexionBD.obtener();
             PreparedStatement ps = cn.prepareStatement(SELECT + "WHERE a.id_asignacion = ?")) {
            ps.setInt(1, idAsignacion);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? Optional.of(mapear(rs)) : Optional.empty();
            }
        } catch (SQLException ex) {
            throw DatosException.de("buscar la asignación", ex);
        }
    }

    /**
     * Lista asignaciones.
     *
     * @param filtro  texto en número de control, estudiante o tutor (vacío = todas)
     * @param estado  estado a filtrar (null = todos)
     * @param idTutor solo las de este tutor (null = todos los tutores)
     */
    public List<Asignacion> listar(String filtro, EstadoAsignacion estado, Integer idTutor) {
        StringBuilder sql = new StringBuilder(SELECT)
                .append("WHERE (a.num_control LIKE ? OR CONCAT(e.nombre, ' ', e.apellidos) LIKE ? ")
                .append("OR CONCAT(t.nombre, ' ', t.apellidos) LIKE ?) ");
        if (estado != null) {
            sql.append("AND a.estado = ? ");
        }
        if (idTutor != null) {
            sql.append("AND a.id_tutor = ? ");
        }
        sql.append("ORDER BY FIELD(a.estado, 'ACTIVA', 'INACTIVA', 'FINALIZADA'), a.fecha_asignacion DESC, a.id_asignacion DESC");
        String patron = "%" + (filtro == null ? "" : filtro.trim()) + "%";
        try (Connection cn = ConexionBD.obtener();
             PreparedStatement ps = cn.prepareStatement(sql.toString())) {
            int i = 1;
            ps.setString(i++, patron);
            ps.setString(i++, patron);
            ps.setString(i++, patron);
            if (estado != null) {
                ps.setString(i++, estado.name());
            }
            if (idTutor != null) {
                ps.setInt(i, idTutor);
            }
            return lista(ps);
        } catch (SQLException ex) {
            throw DatosException.de("consultar las asignaciones", ex);
        }
    }

    /** Todas las asignaciones de un estudiante, de la más reciente a la más antigua. */
    public List<Asignacion> listarPorEstudiante(String numControl) {
        try (Connection cn = ConexionBD.obtener();
             PreparedStatement ps = cn.prepareStatement(SELECT
                     + "WHERE a.num_control = ? ORDER BY a.fecha_asignacion DESC, a.id_asignacion DESC")) {
            ps.setString(1, numControl);
            return lista(ps);
        } catch (SQLException ex) {
            throw DatosException.de("consultar las asignaciones del estudiante", ex);
        }
    }

    /** ¿El estudiante ya tiene otra asignación ACTIVA? (excluyendo el ID indicado; 0 = ninguno). */
    public boolean tieneAsignacionActiva(String numControl, int excluirId) {
        String sql = "SELECT 1 FROM asignacion WHERE num_control = ? AND estado = 'ACTIVA' AND id_asignacion <> ?";
        try (Connection cn = ConexionBD.obtener();
             PreparedStatement ps = cn.prepareStatement(sql)) {
            ps.setString(1, numControl);
            ps.setInt(2, excluirId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        } catch (SQLException ex) {
            throw DatosException.de("verificar asignaciones activas", ex);
        }
    }

    /** ¿El tutor tiene o tuvo asignado a este estudiante? */
    public boolean tutorAtiendeEstudiante(int idTutor, String numControl) {
        String sql = "SELECT 1 FROM asignacion WHERE id_tutor = ? AND num_control = ?";
        try (Connection cn = ConexionBD.obtener();
             PreparedStatement ps = cn.prepareStatement(sql)) {
            ps.setInt(1, idTutor);
            ps.setString(2, numControl);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        } catch (SQLException ex) {
            throw DatosException.de("verificar la asignación", ex);
        }
    }

    private List<Asignacion> lista(PreparedStatement ps) throws SQLException {
        List<Asignacion> lista = new ArrayList<>();
        try (ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                lista.add(mapear(rs));
            }
        }
        return lista;
    }

    private Asignacion mapear(ResultSet rs) throws SQLException {
        Asignacion a = new Asignacion();
        a.setIdAsignacion(rs.getInt("id_asignacion"));
        a.setNumControl(rs.getString("num_control"));
        a.setIdTutor(rs.getInt("id_tutor"));
        a.setFechaAsignacion(rs.getDate("fecha_asignacion").toLocalDate());
        a.setEstado(EstadoAsignacion.valueOf(rs.getString("estado")));
        a.setNombreEstudiante(rs.getString("nombre_estudiante"));
        a.setGrupoEstudiante(rs.getString("grupo_estudiante"));
        a.setNombreTutor(rs.getString("nombre_tutor"));
        return a;
    }
}
