package model;

/**
 * Modelo para el usuario administrador del sistema.
 */
public class Usuario {
    private int id;
    private String nombreUsuario;
    private String contrasenaHash; // Almacena el hash, no la contraseña real
    private String rol;


    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public String getNombreUsuario() { return nombreUsuario; }
    public void setNombreUsuario(String nombreUsuario) { this.nombreUsuario = nombreUsuario; }
    public String getContrasenaHash() { return contrasenaHash; }
    public void setContrasenaHash(String contrasenaHash) { this.contrasenaHash = contrasenaHash; }
    public String getRol() { return rol; }
    public void setRol(String rol) { this.rol = rol; }
}
