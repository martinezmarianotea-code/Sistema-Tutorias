package mx.edu.tutorias.dao;

import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Time;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import mx.edu.tutorias.config.ConexionBD;
import mx.edu.tutorias.modelo.EstadoSesion;
import mx.edu.tutorias.modelo.Sesion;

/** Operaciones SQL sobre la tabla SESION. */
public class SesionDAO {

    private static final String SELECT =
            "SELECT s.id_sesion, s.id_asignacion, s.fecha, s.hora, s.tema, s.estado, "
            + "a.num_control, a.id_tutor, "
            + "CONCAT(e.nombre, ' ', e.apellidos) AS nombre_estudiante, "
            + "CONCAT(t.nombre, ' ', t.apellidos) AS nombre_tutor, "
            + "(SELECT COUNT(*) FROM seguimiento sg WHERE sg.id_sesion = s.id_sesion) AS total_seguimientos "
            + "FROM sesion s "
            + "JOIN asignacion a ON a.id_asignacion = s.id_asignacion "
            + "JOIN estudiante e ON e.num_control = a.num_control "
            + "JOIN tutor t ON t.id_tutor = a.id_tutor ";

    public int insertar(Sesion s) {
        String sql = "INSERT INTO sesion (id_asignacion, fecha, hora, tema, estado) VALUES (?, ?, ?, ?, ?)";
        try (Connection cn = ConexionBD.obtener();
             PreparedStatement ps = cn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setInt(1, s.getIdAsignacion());
            ps.setDate(2, Date.valueOf(s.getFecha()));
            ps.setTime(3, Time.valueOf(s.getHora()));
            ps.setString(4, s.getTema());
            ps.setString(5, s.getEstado().name());
            ps.executeUpdate();
            try (ResultSet rs = ps.getGeneratedKeys()) {
                rs.next();
                s.setIdSesion(rs.getInt(1));
                return s.getIdSesion();
            }
        } catch (SQLException ex) {
            throw DatosException.de("registrar la sesión", ex);
        }
    }

    public void actualizar(Sesion s) {
        String sql = "UPDATE sesion SET id_asignacion = ?, fecha = ?, hora = ?, tema = ?, estado = ? WHERE id_sesion = ?";
        try (Connection cn = ConexionBD.obtener();
             PreparedStatement ps = cn.prepareStatement(sql)) {
            ps.setInt(1, s.getIdAsignacion());
            ps.setDate(2, Date.valueOf(s.getFecha()));
            ps.setTime(3, Time.valueOf(s.getHora()));
            ps.setString(4, s.getTema());
            ps.setString(5, s.getEstado().name());
            ps.setInt(6, s.getIdSesion());
            ps.executeUpdate();
        } catch (SQLException ex) {
            throw DatosException.de("actualizar la sesión", ex);
        }
    }

    public void cambiarEstado(int idSesion, EstadoSesion estado) {
        try (Connection cn = ConexionBD.obtener();
             PreparedStatement ps = cn.prepareStatement("UPDATE sesion SET estado = ? WHERE id_sesion = ?")) {
            ps.setString(1, estado.name());
            ps.setInt(2, idSesion);
            ps.executeUpdate();
        } catch (SQLException ex) {
            throw DatosException.de("cambiar el estado de la sesión", ex);
        }
    }

    public Optional<Sesion> buscarPorId(int idSesion) {
        try (Connection cn = ConexionBD.obtener();
             PreparedStatement ps = cn.prepareStatement(SELECT + "WHERE s.id_sesion = ?")) {
            ps.setInt(1, idSesion);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? Optional.of(mapear(rs)) : Optional.empty();
            }
        } catch (SQLException ex) {
            throw DatosException.de("buscar la sesión", ex);
        }
    }

    /**
     * Lista sesiones con filtros opcionales (null = sin filtro).
     * Orden: pendientes primero (las más próximas arriba), después las demás de la más reciente.
     */
    public List<Sesion> listar(String filtro, EstadoSesion estado, Integer idTutor,
                               LocalDate desde, LocalDate hasta) {
        StringBuilder sql = new StringBuilder(SELECT)
                .append("WHERE (a.num_control LIKE ? OR CONCAT(e.nombre, ' ', e.apellidos) LIKE ? ")
                .append("OR s.tema LIKE ? OR CONCAT(t.nombre, ' ', t.apellidos) LIKE ?) ");
        if (estado != null) {
            sql.append("AND s.estado = ? ");
        }
        if (idTutor != null) {
            sql.append("AND a.id_tutor = ? ");
        }
        if (desde != null) {
            sql.append("AND s.fecha >= ? ");
        }
        if (hasta != null) {
            sql.append("AND s.fecha <= ? ");
        }
        sql.append("ORDER BY (s.estado = 'PENDIENTE') DESC, ")
           .append("CASE WHEN s.estado = 'PENDIENTE' THEN s.fecha END ASC, ")
           .append("CASE WHEN s.estado = 'PENDIENTE' THEN s.hora END ASC, ")
           .append("s.fecha DESC, s.hora DESC");
        String patron = "%" + (filtro == null ? "" : filtro.trim()) + "%";
        try (Connection cn = ConexionBD.obtener();
             PreparedStatement ps = cn.prepareStatement(sql.toString())) {
            int i = 1;
            for (int k = 0; k < 4; k++) {
                ps.setString(i++, patron);
            }
            if (estado != null) {
                ps.setString(i++, estado.name());
            }
            if (idTutor != null) {
                ps.setInt(i++, idTutor);
            }
            if (desde != null) {
                ps.setDate(i++, Date.valueOf(desde));
            }
            if (hasta != null) {
                ps.setDate(i, Date.valueOf(hasta));
            }
            return lista(ps);
        } catch (SQLException ex) {
            throw DatosException.de("consultar las sesiones", ex);
        }
    }

    /** Sesiones de un estudiante (todas sus asignaciones), ordenadas por fecha. */
    public List<Sesion> listarPorEstudiante(String numControl) {
        try (Connection cn = ConexionBD.obtener();
             PreparedStatement ps = cn.prepareStatement(SELECT
                     + "WHERE a.num_control = ? ORDER BY s.fecha DESC, s.hora DESC")) {
            ps.setString(1, numControl);
            return lista(ps);
        } catch (SQLException ex) {
            throw DatosException.de("consultar el historial de sesiones", ex);
        }
    }

    /**
     * Próximas sesiones pendientes (desde hoy), limitadas a {@code limite}.
     * "Hoy" es la fecha de la computadora del usuario, no la del servidor.
     */
    public List<Sesion> proximas(Integer idTutor, int limite) {
        String sql = SELECT + "WHERE s.estado = 'PENDIENTE' AND s.fecha >= ? "
                + (idTutor != null ? "AND a.id_tutor = ? " : "")
                + "ORDER BY s.fecha, s.hora LIMIT ?";
        try (Connection cn = ConexionBD.obtener();
             PreparedStatement ps = cn.prepareStatement(sql)) {
            int i = 1;
            ps.setDate(i++, Date.valueOf(LocalDate.now()));
            if (idTutor != null) {
                ps.setInt(i++, idTutor);
            }
            ps.setInt(i, limite);
            return lista(ps);
        } catch (SQLException ex) {
            throw DatosException.de("consultar las próximas sesiones", ex);
        }
    }

    /**
     * ¿El tutor ya tiene otra sesión (no cancelada) en esa fecha y hora?
     * Evita empalmes en la agenda del tutor.
     */
    public boolean existeEmpalme(int idTutor, LocalDate fecha, LocalTime hora, int excluirIdSesion) {
        String sql = "SELECT 1 FROM sesion s JOIN asignacion a ON a.id_asignacion = s.id_asignacion "
                + "WHERE a.id_tutor = ? AND s.fecha = ? AND s.hora = ? AND s.estado <> 'CANCELADA' "
                + "AND s.id_sesion <> ?";
        try (Connection cn = ConexionBD.obtener();
             PreparedStatement ps = cn.prepareStatement(sql)) {
            ps.setInt(1, idTutor);
            ps.setDate(2, Date.valueOf(fecha));
            ps.setTime(3, Time.valueOf(hora));
            ps.setInt(4, excluirIdSesion);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        } catch (SQLException ex) {
            throw DatosException.de("verificar la agenda del tutor", ex);
        }
    }

    public int contarPendientes(int idAsignacion) {
        String sql = "SELECT COUNT(*) FROM sesion WHERE id_asignacion = ? AND estado = 'PENDIENTE'";
        try (Connection cn = ConexionBD.obtener();
             PreparedStatement ps = cn.prepareStatement(sql)) {
            ps.setInt(1, idAsignacion);
            try (ResultSet rs = ps.executeQuery()) {
                rs.next();
                return rs.getInt(1);
            }
        } catch (SQLException ex) {
            throw DatosException.de("contar sesiones pendientes", ex);
        }
    }

    public int contarPorAsignacion(int idAsignacion) {
        try (Connection cn = ConexionBD.obtener();
             PreparedStatement ps = cn.prepareStatement("SELECT COUNT(*) FROM sesion WHERE id_asignacion = ?")) {
            ps.setInt(1, idAsignacion);
            try (ResultSet rs = ps.executeQuery()) {
                rs.next();
                return rs.getInt(1);
            }
        } catch (SQLException ex) {
            throw DatosException.de("contar sesiones", ex);
        }
    }

    /** Cuenta sesiones por estado, opcionalmente de un solo tutor. */
    public int contar(EstadoSesion estado, Integer idTutor) {
        String sql = "SELECT COUNT(*) FROM sesion s JOIN asignacion a ON a.id_asignacion = s.id_asignacion "
                + "WHERE s.estado = ?" + (idTutor != null ? " AND a.id_tutor = ?" : "");
        try (Connection cn = ConexionBD.obtener();
             PreparedStatement ps = cn.prepareStatement(sql)) {
            ps.setString(1, estado.name());
            if (idTutor != null) {
                ps.setInt(2, idTutor);
            }
            try (ResultSet rs = ps.executeQuery()) {
                rs.next();
                return rs.getInt(1);
            }
        } catch (SQLException ex) {
            throw DatosException.de("contar sesiones", ex);
        }
    }

    private List<Sesion> lista(PreparedStatement ps) throws SQLException {
        List<Sesion> lista = new ArrayList<>();
        try (ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                lista.add(mapear(rs));
            }
        }
        return lista;
    }

    private Sesion mapear(ResultSet rs) throws SQLException {
        Sesion s = new Sesion();
        s.setIdSesion(rs.getInt("id_sesion"));
        s.setIdAsignacion(rs.getInt("id_asignacion"));
        s.setFecha(rs.getDate("fecha").toLocalDate());
        s.setHora(rs.getTime("hora").toLocalTime());
        s.setTema(rs.getString("tema"));
        s.setEstado(EstadoSesion.valueOf(rs.getString("estado")));
        s.setNumControl(rs.getString("num_control"));
        s.setIdTutor(rs.getInt("id_tutor"));
        s.setNombreEstudiante(rs.getString("nombre_estudiante"));
        s.setNombreTutor(rs.getString("nombre_tutor"));
        s.setTotalSeguimientos(rs.getInt("total_seguimientos"));
        return s;
    }
}
