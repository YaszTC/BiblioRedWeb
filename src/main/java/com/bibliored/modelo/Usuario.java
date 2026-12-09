package com.bibliored.modelo;

/**
 * Entidad Usuario: persona del personal de la biblioteca que inicia sesion.
 * Corresponde a la tabla "personal". La contrasena nunca se guarda en este objeto.
 */
public class Usuario {

    private int idUsuario;
    private String identificacion = "";
    private String nombre = "";
    private String direccion = "";
    private String correo = "";
    private String telefono = "";
    private String rol = "";
    private int idSucursal;
    private String nombreSucursal = "";

    public int getIdUsuario() { return idUsuario; }
    public void setIdUsuario(int idUsuario) { this.idUsuario = idUsuario; }

    public String getIdentificacion() { return identificacion; }
    public void setIdentificacion(String identificacion) { this.identificacion = identificacion == null ? "" : identificacion; }

    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre == null ? "" : nombre; }

    public String getDireccion() { return direccion; }
    public void setDireccion(String direccion) { this.direccion = direccion == null ? "" : direccion; }

    public String getCorreo() { return correo; }
    public void setCorreo(String correo) { this.correo = correo == null ? "" : correo; }

    public String getTelefono() { return telefono; }
    public void setTelefono(String telefono) { this.telefono = telefono == null ? "" : telefono; }

    public String getRol() { return rol; }
    public void setRol(String rol) { this.rol = rol == null ? "" : rol; }

    public int getIdSucursal() { return idSucursal; }
    public void setIdSucursal(int idSucursal) { this.idSucursal = idSucursal; }

    public String getNombreSucursal() { return nombreSucursal; }
    public void setNombreSucursal(String nombreSucursal) { this.nombreSucursal = nombreSucursal == null ? "" : nombreSucursal; }
}
