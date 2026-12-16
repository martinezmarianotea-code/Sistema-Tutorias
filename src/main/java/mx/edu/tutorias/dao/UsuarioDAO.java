package mx.edu.tutorias.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Types;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import mx.edu.tutorias.config.ConexionBD;
import mx.edu.tutorias.modelo.EstadoUsuario;
import mx.edu.tutorias.modelo.Rol;
import mx.edu.tutorias.modelo.Usuario;

/** Operaciones SQL sobre la tabla USUARIO. */
public class UsuarioDAO {

    private static final String SELECT =
            "SELECT u.id_usuario, u.nombre_usuario, u.contrasena, u.salt, u.rol, u.estado, u.id_tutor, "
            + "CONCAT(t.nombre, ' ', t.apellidos) AS nombre_tutor "
            + "FROM usuario u LEFT JOIN tutor t ON t.id_tutor = u.id_tutor ";

    public Optional<Usuario> buscarPorNombre(String nombreUsuario) {
        try (Connection cn = ConexionBD.obtener();
             PreparedStatement ps = cn.prepareStatement(SELECT + "WHERE u.nombre_usuario = ?")) {
            ps.setString(1, nombreUsuario);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? Optional.of(mapear(rs)) : Optional.empty();
            }
        } catch (SQLException ex) {
            throw DatosException.de("buscar el usuario", ex);
        }
    }

    public Optional<Usuario> buscarPorId(int idUsuario) {
        try (Connection cn = ConexionBD.obtener();
             PreparedStatement ps = cn.prepareStatement(SELECT + "WHERE u.id_usuario = ?")) {
            ps.setInt(1, idUsuario);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? Optional.of(mapear(rs)) : Optional.empty();
            }
        } catch (SQLException ex) {
            throw DatosException.de("buscar el usuario", ex);
        }
    }

    public int insertar(Usuario u) {
        String sql = "INSERT INTO usuario (nombre_usuario, contrasena, salt, rol, estado, id_tutor) VALUES (?, ?, ?, ?, ?, ?)";
        try (Connection cn = ConexionBD.obtener();
             PreparedStatement ps = cn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, u.getNombreUsuario());
            ps.setString(2, u.getHashContrasena());
            ps.setString(3, u.getSalt());
            ps.setString(4, u.getRol().name());
            ps.setString(5, u.getEstado().name());
            setTutor(ps, 6, u.getIdTutor());
            ps.executeUpdate();
            try (ResultSet rs = ps.getGeneratedKeys()) {
                rs.next();
                u.setIdUsuario(rs.getInt(1));
                return u.getIdUsuario();
            }
        } catch (SQLException ex) {
            throw DatosException.de("registrar el usuario", ex);
        }
    }

    /** Actualiza nombre, rol y tutor vinculado (no la contraseña ni el estado). */
    public void actualizar(Usuario u) {
        String sql = "UPDATE usuario SET nombre_usuario = ?, rol = ?, id_tutor = ? WHERE id_usuario = ?";
        try (Connection cn = ConexionBD.obtener();
             PreparedStatement ps = cn.prepareStatement(sql)) {
            ps.setString(1, u.getNombreUsuario());
            ps.setString(2, u.getRol().name());
            setTutor(ps, 3, u.getIdTutor());
            ps.setInt(4, u.getIdUsuario());
            ps.executeUpdate();
        } catch (SQLException ex) {
            throw DatosException.de("actualizar el usuario", ex);
        }
    }

    public void cambiarContrasena(int idUsuario, String hash, String salt) {
        try (Connection cn = ConexionBD.obtener();
             PreparedStatement ps = cn.prepareStatement(
                     "UPDATE usuario SET contrasena = ?, salt = ? WHERE id_usuario = ?")) {
            ps.setString(1, hash);
            ps.setString(2, salt);
            ps.setInt(3, idUsuario);
            ps.executeUpdate();
        } catch (SQLException ex) {
            throw DatosException.de("cambiar la contraseña", ex);
        }
    }

    public void cambiarEstado(int idUsuario, EstadoUsuario estado) {
        try (Connection cn = ConexionBD.obtener();
             PreparedStatement ps = cn.prepareStatement("UPDATE usuario SET estado = ? WHERE id_usuario = ?")) {
            ps.setString(1, estado.name());
            ps.setInt(2, idUsuario);
            ps.executeUpdate();
        } catch (SQLException ex) {
            throw DatosException.de("cambiar el estado del usuario", ex);
        }
    }

    public List<Usuario> listar(String filtro) {
        String sql = SELECT + "WHERE u.nombre_usuario LIKE ? OR CONCAT(t.nombre, ' ', t.apellidos) LIKE ? "
                + "ORDER BY u.rol, u.nombre_usuario";
        String patron = "%" + (filtro == null ? "" : filtro.trim()) + "%";
        try (Connection cn = ConexionBD.obtener();
             PreparedStatement ps = cn.prepareStatement(sql)) {
            ps.setString(1, patron);
            ps.setString(2, patron);
            List<Usuario> lista = new ArrayList<>();
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    lista.add(mapear(rs));
                }
            }
            return lista;
        } catch (SQLException ex) {
            throw DatosException.de("consultar los usuarios", ex);
        }
    }

    public boolean existeNombre(String nombreUsuario, int excluirId) {
        String sql = "SELECT 1 FROM usuario WHERE nombre_usuario = ? AND id_usuario <> ?";
        try (Connection cn = ConexionBD.obtener();
             PreparedStatement ps = cn.prepareStatement(sql)) {
            ps.setString(1, nombreUsuario);
            ps.setInt(2, excluirId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        } catch (SQLException ex) {
            throw DatosException.de("verificar el nombre de usuario", ex);
        }
    }

    public boolean tutorTieneCuenta(int idTutor, int excluirId) {
        String sql = "SELECT 1 FROM usuario WHERE id_tutor = ? AND id_usuario <> ?";
        try (Connection cn = ConexionBD.obtener();
             PreparedStatement ps = cn.prepareStatement(sql)) {
            ps.setInt(1, idTutor);
            ps.setInt(2, excluirId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        } catch (SQLException ex) {
            throw DatosException.de("verificar la cuenta del tutor", ex);
        }
    }

    /** Cuántas cuentas ACTIVAS hay con el rol indicado. */
    public int contarActivosPorRol(Rol rol) {
        String sql = "SELECT COUNT(*) FROM usuario WHERE rol = ? AND estado = 'ACTIVO'";
        try (Connection cn = ConexionBD.obtener();
             PreparedStatement ps = cn.prepareStatement(sql)) {
            ps.setString(1, rol.name());
            try (ResultSet rs = ps.executeQuery()) {
                rs.next();
                return rs.getInt(1);
            }
        } catch (SQLException ex) {
            throw DatosException.de("contar usuarios", ex);
        }
    }

    private void setTutor(PreparedStatement ps, int indice, Integer idTutor) throws SQLException {
        if (idTutor == null) {
            ps.setNull(indice, Types.INTEGER);
        } else {
            ps.setInt(indice, idTutor);
        }
    }

    private Usuario mapear(ResultSet rs) throws SQLException {
        Usuario u = new Usuario();
        u.setIdUsuario(rs.getInt("id_usuario"));
        u.setNombreUsuario(rs.getString("nombre_usuario"));
        u.setHashContrasena(rs.getString("contrasena"));
        u.setSalt(rs.getString("salt"));
        u.setRol(Rol.valueOf(rs.getString("rol")));
        u.setEstado(EstadoUsuario.valueOf(rs.getString("estado")));
        int idTutor = rs.getInt("id_tutor");
        u.setIdTutor(rs.wasNull() ? null : idTutor);
        u.setNombreTutor(rs.getString("nombre_tutor"));
        return u;
    }
}
