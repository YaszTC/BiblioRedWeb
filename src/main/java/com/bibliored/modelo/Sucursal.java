package com.bibliored.modelo;

/**
 * Entidad Sucursal: sede de la red de bibliotecas.
 * Corresponde a la tabla "sucursal".
 */
public class Sucursal {

    private int idSucursal;
    private String nombre = "";
    private String administrador = "";
    private String direccion = "";
    private String correo = "";
    private String telefono = "";

    // Datos calculados con otras tablas (solo lectura)
    private int personal;
    private int prestamosActivos;

    public int getIdSucursal() { return idSucursal; }
    public void setIdSucursal(int idSucursal) { this.idSucursal = idSucursal; }

    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre == null ? "" : nombre; }

    public String getAdministrador() { return administrador; }
    public void setAdministrador(String administrador) { this.administrador = administrador == null ? "" : administrador; }

    public String getDireccion() { return direccion; }
    public void setDireccion(String direccion) { this.direccion = direccion == null ? "" : direccion; }

    public String getCorreo() { return correo; }
    public void setCorreo(String correo) { this.correo = correo == null ? "" : correo; }

    public String getTelefono() { return telefono; }
    public void setTelefono(String telefono) { this.telefono = telefono == null ? "" : telefono; }

    public int getPersonal() { return personal; }
    public void setPersonal(int personal) { this.personal = personal; }

    public int getPrestamosActivos() { return prestamosActivos; }
    public void setPrestamosActivos(int prestamosActivos) { this.prestamosActivos = prestamosActivos; }
}
