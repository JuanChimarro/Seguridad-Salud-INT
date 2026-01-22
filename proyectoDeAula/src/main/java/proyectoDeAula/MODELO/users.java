/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package proyectoDeAula.MODELO;

/**
 *
 * @author mg846
 */
public class users {

    private int idUsuario;
    private String nombreApellido;
    private int cedula;
    private String correoInstituto;
    private String carrera;
    private String password;
    private String rolUsuario;    // Ej: ADMIN, DOCENTE, ESTUDIANTE
    private String estadoUsuario; // Ej: ACTIVO, INACTIVO

    public users() {
    }

    public users(int idUsuario, String nombreApellido, int cedula, String correoInstituto, String carrera, String password, String rolUsuario, String estadoUsuario) {
        this.idUsuario = idUsuario;
        this.nombreApellido = nombreApellido;
        this.cedula = cedula;
        this.correoInstituto = correoInstituto;
        this.carrera = carrera;
        this.password = password;
        this.rolUsuario = rolUsuario;
        this.estadoUsuario = estadoUsuario;
    }

    // Getters y Setters
    public int getIdUsuario() {
        return idUsuario;
    }

    public void setIdUsuario(int idUsuario) {
        this.idUsuario = idUsuario;
    }

    public String getNombreApellido() {
        return nombreApellido;
    }

    public void setNombreApellido(String nombreApellido) {
        this.nombreApellido = nombreApellido;
    }

    public int getCedula() {
        return cedula;
    }

    public void setCedula(int cedula) {
        this.cedula = cedula;
    }

    public String getCorreoInstituto() {
        return correoInstituto;
    }

    public void setCorreoInstituto(String correoInstituto) {
        this.correoInstituto = correoInstituto;
    }

    public String getCarrera() {
        return carrera;
    }

    public void setCarrera(String carrera) {
        this.carrera = carrera;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public String getRolUsuario() {
        return rolUsuario;
    }

    public void setRolUsuario(String rolUsuario) {
        this.rolUsuario = rolUsuario;
    }

    public String getEstadoUsuario() {
        return estadoUsuario;
    }

    public void setEstadoUsuario(String estadoUsuario) {
        this.estadoUsuario = estadoUsuario;
    }
}
