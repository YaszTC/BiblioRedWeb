package com.bibliored.modelo;

/**
 * Entidad Cliente: lector registrado en la biblioteca.
 * Corresponde a la tabla "clientes" de la base de datos bibliored.
 */
public class Cliente {

    private int idCliente;
    private String identificacion = "";
    private String nombre = "";
    private String direccion = "";
    private String correo = "";
    private String telefono = "";

    // Datos calculados a partir de la tabla prestamos (solo lectura)
    private int prestamosActivos;
    private int prestamosEnMora;
    private int prestamosTotales;

    public Cliente() {
    }

    public Cliente(int idCliente, String identificacion, String nombre,
                   String direccion, String correo, String telefono) {
        // Los setters cambian los valores NULL de la base de datos por texto vacio
        setIdCliente(idCliente);
        setIdentificacion(identificacion);
        setNombre(nombre);
        setDireccion(direccion);
        setCorreo(correo);
        setTelefono(telefono);
    }

    /** Un cliente en mora no puede recibir nuevos prestamos. */
    public boolean isEnMora() {
        return prestamosEnMora > 0;
    }

    /** Puede recibir un prestamo: sin mora y con menos del maximo de prestamos activos. */
    public boolean isPuedePrestar() {
        return !isEnMora() && prestamosActivos < Prestamo.MAX_ACTIVOS_POR_CLIENTE;
    }

    public int getIdCliente() { return idCliente; }
    public void setIdCliente(int idCliente) { this.idCliente = idCliente; }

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

    public int getPrestamosActivos() { return prestamosActivos; }
    public void setPrestamosActivos(int prestamosActivos) { this.prestamosActivos = prestamosActivos; }

    public int getPrestamosTotales() { return prestamosTotales; }
    public void setPrestamosTotales(int prestamosTotales) { this.prestamosTotales = prestamosTotales; }

    public int getPrestamosEnMora() { return prestamosEnMora; }
    public void setPrestamosEnMora(int prestamosEnMora) { this.prestamosEnMora = prestamosEnMora; }
}
