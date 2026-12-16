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
import mx.edu.tutorias.modelo.Tutor;

/** Operaciones SQL sobre la tabla TUTOR. */
public class TutorDAO {

    private static final String COLUMNAS =
            "t.id_tutor, t.nombre, t.apellidos, t.telefono, t.correo, t.especialidad";

    /** Inserta el tutor y regresa el ID generado. */
    public int insertar(Tutor t) {
        String sql = "INSERT INTO tutor (nombre, apellidos, telefono, correo, especialidad) VALUES (?, ?, ?, ?, ?)";
        try (Connection cn = ConexionBD.obtener();
             PreparedStatement ps = cn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, t.getNombre());
            ps.setString(2, t.getApellidos());
            ps.setString(3, t.getTelefono());
            ps.setString(4, t.getCorreo());
            ps.setString(5, t.getEspecialidad());
            ps.executeUpdate();
            try (ResultSet rs = ps.getGeneratedKeys()) {
                rs.next();
                int id = rs.getInt(1);
                t.setIdTutor(id);
                return id;
            }
        } catch (SQLException ex) {
            throw DatosException.de("registrar el tutor", ex);
        }
    }

    public void actualizar(Tutor t) {
        String sql = "UPDATE tutor SET nombre = ?, apellidos = ?, telefono = ?, correo = ?, especialidad = ? "
                + "WHERE id_tutor = ?";
        try (Connection cn = ConexionBD.obtener();
             PreparedStatement ps = cn.prepareStatement(sql)) {
            ps.setString(1, t.getNombre());
            ps.setString(2, t.getApellidos());
            ps.setString(3, t.getTelefono());
            ps.setString(4, t.getCorreo());
            ps.setString(5, t.getEspecialidad());
            ps.setInt(6, t.getIdTutor());
            ps.executeUpdate();
        } catch (SQLException ex) {
            throw DatosException.de("actualizar el tutor", ex);
        }
    }

    public Optional<Tutor> buscarPorId(int idTutor) {
        String sql = "SELECT " + COLUMNAS + " FROM tutor t WHERE t.id_tutor = ?";
        try (Connection cn = ConexionBD.obtener();
             PreparedStatement ps = cn.prepareStatement(sql)) {
            ps.setInt(1, idTutor);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? Optional.of(mapear(rs)) : Optional.empty();
            }
        } catch (SQLException ex) {
            throw DatosException.de("buscar el tutor", ex);
        }
    }

    /** ¿Existe otro tutor con este correo? (excluyendo el ID indicado; 0 = ninguno). */
    public boolean existeCorreo(String correo, int excluirId) {
        String sql = "SELECT 1 FROM tutor WHERE LOWER(correo) = LOWER(?) AND id_tutor <> ?";
        try (Connection cn = ConexionBD.obtener();
             PreparedStatement ps = cn.prepareStatement(sql)) {
            ps.setString(1, correo);
            ps.setInt(2, excluirId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        } catch (SQLException ex) {
            throw DatosException.de("verificar el correo", ex);
        }
    }

    /** Lista tutores filtrando por ID, nombre, especialidad o correo. */
    public List<Tutor> listar(String filtro) {
        String sql = "SELECT " + COLUMNAS + " FROM tutor t "
                + "WHERE CAST(t.id_tutor AS CHAR) = ? OR CONCAT(t.nombre, ' ', t.apellidos) LIKE ? "
                + "OR t.especialidad LIKE ? OR t.correo LIKE ? "
                + "ORDER BY t.apellidos, t.nombre";
        String texto = filtro == null ? "" : filtro.trim();
        String patron = "%" + texto + "%";
        try (Connection cn = ConexionBD.obtener();
             PreparedStatement ps = cn.prepareStatement(sql)) {
            ps.setString(1, texto);
            ps.setString(2, patron);
            ps.setString(3, patron);
            ps.setString(4, patron);
            List<Tutor> lista = new ArrayList<>();
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    lista.add(mapear(rs));
                }
            }
            return lista;
        } catch (SQLException ex) {
            throw DatosException.de("consultar los tutores", ex);
        }
    }

    /** Tutores que todavía no tienen una cuenta de usuario. */
    public List<Tutor> listarSinCuenta() {
        String sql = "SELECT " + COLUMNAS + " FROM tutor t "
                + "WHERE NOT EXISTS (SELECT 1 FROM usuario u WHERE u.id_tutor = t.id_tutor) "
                + "ORDER BY t.apellidos, t.nombre";
        try (Connection cn = ConexionBD.obtener();
             PreparedStatement ps = cn.prepareStatement(sql)) {
            List<Tutor> lista = new ArrayList<>();
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    lista.add(mapear(rs));
                }
            }
            return lista;
        } catch (SQLException ex) {
            throw DatosException.de("consultar los tutores sin cuenta", ex);
        }
    }

    private Tutor mapear(ResultSet rs) throws SQLException {
        return new Tutor(
                rs.getInt("id_tutor"),
                rs.getString("nombre"),
                rs.getString("apellidos"),
                rs.getString("telefono"),
                rs.getString("correo"),
                rs.getString("especialidad"));
    }
}
