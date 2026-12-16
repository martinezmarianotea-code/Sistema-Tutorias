package mx.edu.tutorias.modelo;

/**
 * Tabla USUARIO: cuenta de acceso al sistema.
 * idTutor solo se usa cuando el rol es TUTOR.
 */
public class Usuario {

    private int idUsuario;
    private String nombreUsuario;
    private String hashContrasena;
    private String salt;
    private Rol rol;
    private EstadoUsuario estado = EstadoUsuario.ACTIVO;
    private Integer idTutor;

    private String nombreTutor;

    public boolean esTutor() {
        return rol == Rol.TUTOR;
    }

    public int getIdUsuario() { return idUsuario; }
    public void setIdUsuario(int idUsuario) { this.idUsuario = idUsuario; }
    public String getNombreUsuario() { return nombreUsuario; }
    public void setNombreUsuario(String nombreUsuario) { this.nombreUsuario = nombreUsuario; }
    public String getHashContrasena() { return hashContrasena; }
    public void setHashContrasena(String hashContrasena) { this.hashContrasena = hashContrasena; }
    public String getSalt() { return salt; }
    public void setSalt(String salt) { this.salt = salt; }
    public Rol getRol() { return rol; }
    public void setRol(Rol rol) { this.rol = rol; }
    public EstadoUsuario getEstado() { return estado; }
    public void setEstado(EstadoUsuario estado) { this.estado = estado; }
    public Integer getIdTutor() { return idTutor; }
    public void setIdTutor(Integer idTutor) { this.idTutor = idTutor; }
    public String getNombreTutor() { return nombreTutor; }
    public void setNombreTutor(String nombreTutor) { this.nombreTutor = nombreTutor; }
}
