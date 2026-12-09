package com.bibliored.modelo;

import java.sql.Date;

/**
 * Entidad Prestamo: un libro que un cliente se lleva de una sucursal.
 * Corresponde a la tabla "prestamos".
 * estado_prestamo: 1 activo, 0 devuelto.
 * Esta en mora si sigue activo y ya paso la fecha de devolucion estimada.
 */
public class Prestamo {

    public static final int MAX_ACTIVOS_POR_CLIENTE = 3;
    public static final int MIN_DIAS = 1;
    public static final int MAX_DIAS = 30;

    private int idRegistro;
    private int estado;
    private Date fechaPrestamo;
    private Date fechaDevolucionEstimada;
    private Date fechaDevolucion;
    private int idLibro;
    private int idCliente;
    private int idUsuario;
    private int idSucursal;

    // Datos de las tablas relacionadas (solo lectura)
    private String tituloLibro = "";
    private String autorLibro = "";
    private String nombreCliente = "";
    private String identificacionCliente = "";
    private String telefonoCliente = "";
    private String nombreSucursal = "";
    private String nombreUsuario = "";
    private int diasMora;

    public boolean isActivo() {
        return estado == 1;
    }

    public boolean isEnMora() {
        return isActivo() && diasMora > 0;
    }

    /** Dias que faltan para la fecha limite (negativo si ya paso). */
    public int getDiasRestantes() {
        return -diasMora;
    }

    /** Para el historial: se devolvio despues de la fecha limite. */
    public boolean isDevueltoConRetraso() {
        return fechaDevolucion != null && fechaDevolucion.after(fechaDevolucionEstimada);
    }

    public int getIdRegistro() { return idRegistro; }
    public void setIdRegistro(int idRegistro) { this.idRegistro = idRegistro; }

    public int getEstado() { return estado; }
    public void setEstado(int estado) { this.estado = estado; }

    public Date getFechaPrestamo() { return fechaPrestamo; }
    public void setFechaPrestamo(Date fechaPrestamo) { this.fechaPrestamo = fechaPrestamo; }

    public Date getFechaDevolucionEstimada() { return fechaDevolucionEstimada; }
    public void setFechaDevolucionEstimada(Date fechaDevolucionEstimada) { this.fechaDevolucionEstimada = fechaDevolucionEstimada; }

    public Date getFechaDevolucion() { return fechaDevolucion; }
    public void setFechaDevolucion(Date fechaDevolucion) { this.fechaDevolucion = fechaDevolucion; }

    public int getIdLibro() { return idLibro; }
    public void setIdLibro(int idLibro) { this.idLibro = idLibro; }

    public int getIdCliente() { return idCliente; }
    public void setIdCliente(int idCliente) { this.idCliente = idCliente; }

    public int getIdUsuario() { return idUsuario; }
    public void setIdUsuario(int idUsuario) { this.idUsuario = idUsuario; }

    public int getIdSucursal() { return idSucursal; }
    public void setIdSucursal(int idSucursal) { this.idSucursal = idSucursal; }

    public String getTituloLibro() { return tituloLibro; }
    public void setTituloLibro(String tituloLibro) { this.tituloLibro = tituloLibro == null ? "" : tituloLibro; }

    public String getAutorLibro() { return autorLibro; }
    public void setAutorLibro(String autorLibro) { this.autorLibro = autorLibro == null ? "" : autorLibro; }

    public String getIdentificacionCliente() { return identificacionCliente; }
    public void setIdentificacionCliente(String identificacionCliente) { this.identificacionCliente = identificacionCliente == null ? "" : identificacionCliente; }

    public String getTelefonoCliente() { return telefonoCliente; }
    public void setTelefonoCliente(String telefonoCliente) { this.telefonoCliente = telefonoCliente == null ? "" : telefonoCliente; }

    public String getNombreCliente() { return nombreCliente; }
    public void setNombreCliente(String nombreCliente) { this.nombreCliente = nombreCliente == null ? "" : nombreCliente; }

    public String getNombreSucursal() { return nombreSucursal; }
    public void setNombreSucursal(String nombreSucursal) { this.nombreSucursal = nombreSucursal == null ? "" : nombreSucursal; }

    public String getNombreUsuario() { return nombreUsuario; }
    public void setNombreUsuario(String nombreUsuario) { this.nombreUsuario = nombreUsuario == null ? "" : nombreUsuario; }

    public int getDiasMora() { return diasMora; }
    public void setDiasMora(int diasMora) { this.diasMora = diasMora; }
}
