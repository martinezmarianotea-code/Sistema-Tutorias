package mx.edu.tutorias.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import mx.edu.tutorias.config.ConexionBD;
import mx.edu.tutorias.modelo.Estudiante;

/** Operaciones SQL sobre la tabla ESTUDIANTE. */
public class EstudianteDAO {

    private static final String COLUMNAS =
            "e.num_control, e.nombre, e.apellidos, e.semestre, e.grupo, e.telefono";

    public void insertar(Estudiante e) {
        String sql = "INSERT INTO estudiante (num_control, nombre, apellidos, semestre, grupo, telefono) "
                + "VALUES (?, ?, ?, ?, ?, ?)";
        try (Connection cn = ConexionBD.obtener();
             PreparedStatement ps = cn.prepareStatement(sql)) {
            ps.setString(1, e.getNumControl());
            ps.setString(2, e.getNombre());
            ps.setString(3, e.getApellidos());
            ps.setInt(4, e.getSemestre());
            ps.setString(5, e.getGrupo());
            ps.setString(6, e.getTelefono());
            ps.executeUpdate();
        } catch (SQLException ex) {
            throw DatosException.de("registrar el estudiante", ex);
        }
    }

    public void actualizar(Estudiante e) {
        String sql = "UPDATE estudiante SET nombre = ?, apellidos = ?, semestre = ?, grupo = ?, telefono = ? "
                + "WHERE num_control = ?";
        try (Connection cn = ConexionBD.obtener();
             PreparedStatement ps = cn.prepareStatement(sql)) {
            ps.setString(1, e.getNombre());
            ps.setString(2, e.getApellidos());
            ps.setInt(3, e.getSemestre());
            ps.setString(4, e.getGrupo());
            ps.setString(5, e.getTelefono());
            ps.setString(6, e.getNumControl());
            ps.executeUpdate();
        } catch (SQLException ex) {
            throw DatosException.de("actualizar el estudiante", ex);
        }
    }

    public Optional<Estudiante> buscarPorNumControl(String numControl) {
        String sql = "SELECT " + COLUMNAS + " FROM estudiante e WHERE e.num_control = ?";
        try (Connection cn = ConexionBD.obtener();
             PreparedStatement ps = cn.prepareStatement(sql)) {
            ps.setString(1, numControl);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? Optional.of(mapear(rs)) : Optional.empty();
            }
        } catch (SQLException ex) {
            throw DatosException.de("buscar el estudiante", ex);
        }
    }

    public boolean existe(String numControl) {
        return buscarPorNumControl(numControl).isPresent();
    }

    /**
     * Lista estudiantes cuyo número de control, nombre, apellidos o grupo
     * contengan el texto indicado (vacío = todos).
     */
    public List<Estudiante> listar(String filtro) {
        String sql = "SELECT " + COLUMNAS + " FROM estudiante e "
                + "WHERE e.num_control LIKE ? OR CONCAT(e.nombre, ' ', e.apellidos) LIKE ? "
                + "OR CONCAT(e.semestre, e.grupo) LIKE ? "
                + "ORDER BY e.apellidos, e.nombre";
        String patron = "%" + (filtro == null ? "" : filtro.trim()) + "%";
        try (Connection cn = ConexionBD.obtener();
             PreparedStatement ps = cn.prepareStatement(sql)) {
            ps.setString(1, patron);
            ps.setString(2, patron);
            ps.setString(3, patron);
            return lista(ps);
        } catch (SQLException ex) {
            throw DatosException.de("consultar los estudiantes", ex);
        }
    }

    /** Estudiantes que tienen o tuvieron una asignación con el tutor indicado. */
    public List<Estudiante> listarPorTutor(int idTutor, String filtro, boolean soloActivas) {
        String sql = "SELECT DISTINCT " + COLUMNAS + " FROM estudiante e "
                + "JOIN asignacion a ON a.num_control = e.num_control "
                + "WHERE a.id_tutor = ? " + (soloActivas ? "AND a.estado = 'ACTIVA' " : "")
                + "AND (e.num_control LIKE ? OR CONCAT(e.nombre, ' ', e.apellidos) LIKE ?) "
                + "ORDER BY e.apellidos, e.nombre";
        String patron = "%" + (filtro == null ? "" : filtro.trim()) + "%";
        try (Connection cn = ConexionBD.obtener();
             PreparedStatement ps = cn.prepareStatement(sql)) {
            ps.setInt(1, idTutor);
            ps.setString(2, patron);
            ps.setString(3, patron);
            return lista(ps);
        } catch (SQLException ex) {
            throw DatosException.de("consultar los estudiantes del tutor", ex);
        }
    }

    /** Estudiantes sin una asignación ACTIVA (candidatos a asignar). */
    public List<Estudiante> listarSinAsignacionActiva(String filtro) {
        String sql = "SELECT " + COLUMNAS + " FROM estudiante e "
                + "WHERE NOT EXISTS (SELECT 1 FROM asignacion a "
                + "                  WHERE a.num_control = e.num_control AND a.estado = 'ACTIVA') "
                + "AND (e.num_control LIKE ? OR CONCAT(e.nombre, ' ', e.apellidos) LIKE ?) "
                + "ORDER BY e.apellidos, e.nombre";
        String patron = "%" + (filtro == null ? "" : filtro.trim()) + "%";
        try (Connection cn = ConexionBD.obtener();
             PreparedStatement ps = cn.prepareStatement(sql)) {
            ps.setString(1, patron);
            ps.setString(2, patron);
            return lista(ps);
        } catch (SQLException ex) {
            throw DatosException.de("consultar los estudiantes sin tutor", ex);
        }
    }

    private List<Estudiante> lista(PreparedStatement ps) throws SQLException {
        List<Estudiante> lista = new ArrayList<>();
        try (ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                lista.add(mapear(rs));
            }
        }
        return lista;
    }

    private Estudiante mapear(ResultSet rs) throws SQLException {
        return new Estudiante(
                rs.getString("num_control"),
                rs.getString("nombre"),
                rs.getString("apellidos"),
                rs.getInt("semestre"),
                rs.getString("grupo"),
                rs.getString("telefono"));
    }
}
