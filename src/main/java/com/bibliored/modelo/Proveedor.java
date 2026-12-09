package com.bibliored.modelo;

/**
 * Entidad Proveedor: editorial o distribuidor que surte los libros.
 * Corresponde a la tabla "proveedores".
 */
public class Proveedor {

    private int idProveedor;
    private String identificacion = "";
    private String nombre = "";
    private String direccion = "";
    private String correo = "";
    private String telefono = "";

    // Datos calculados con la tabla libros (solo lectura)
    private int libros;
    private int unidades;

    public int getIdProveedor() { return idProveedor; }
    public void setIdProveedor(int idProveedor) { this.idProveedor = idProveedor; }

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

    public int getLibros() { return libros; }
    public void setLibros(int libros) { this.libros = libros; }

    public int getUnidades() { return unidades; }
    public void setUnidades(int unidades) { this.unidades = unidades; }
}
