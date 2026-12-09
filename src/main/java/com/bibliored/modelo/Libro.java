package com.bibliored.modelo;

/**
 * Entidad Libro: titulo del catalogo y sus unidades disponibles.
 * Corresponde a la tabla "libros".
 */
public class Libro {

    public static final String[] ESTADOS_FISICOS = {"Bueno", "Regular", "Dañado", "En mantenimiento"};
    public static final int POCAS_UNIDADES = 2;

    private int idLibro;
    private String titulo = "";
    private String autor = "";
    private String categoria = "";
    private int unidadesDisponibles;
    private String estadoFisico = "Bueno";
    private int disponibilidad = 1; // 1 disponible para prestamo, 0 no disponible
    private int idProveedor;

    // Datos calculados con otras tablas (solo lectura)
    private String nombreProveedor = "";
    private int prestados;
    private int enMora;

    public boolean isDisponible() {
        return disponibilidad == 1;
    }

    /** Se puede prestar si esta disponible y le quedan unidades. */
    public boolean isPrestable() {
        return isDisponible() && unidadesDisponibles > 0;
    }

    public boolean isPocasUnidades() {
        return unidadesDisponibles <= POCAS_UNIDADES;
    }

    /** Stock bajo: disponible para prestamo y con pocas unidades. */
    public boolean isStockBajo() {
        return isDisponible() && isPocasUnidades();
    }

    public String[] getEstadosFisicos() {
        return ESTADOS_FISICOS;
    }

    public int getIdLibro() { return idLibro; }
    public void setIdLibro(int idLibro) { this.idLibro = idLibro; }

    public String getTitulo() { return titulo; }
    public void setTitulo(String titulo) { this.titulo = titulo == null ? "" : titulo; }

    public String getAutor() { return autor; }
    public void setAutor(String autor) { this.autor = autor == null ? "" : autor; }

    public String getCategoria() { return categoria; }
    public void setCategoria(String categoria) { this.categoria = categoria == null ? "" : categoria; }

    public int getUnidadesDisponibles() { return unidadesDisponibles; }
    public void setUnidadesDisponibles(int unidadesDisponibles) { this.unidadesDisponibles = unidadesDisponibles; }

    public String getEstadoFisico() { return estadoFisico; }
    public void setEstadoFisico(String estadoFisico) { this.estadoFisico = estadoFisico == null ? "" : estadoFisico; }

    public int getDisponibilidad() { return disponibilidad; }
    public void setDisponibilidad(int disponibilidad) { this.disponibilidad = disponibilidad; }

    public int getIdProveedor() { return idProveedor; }
    public void setIdProveedor(int idProveedor) { this.idProveedor = idProveedor; }

    public String getNombreProveedor() { return nombreProveedor; }
    public void setNombreProveedor(String nombreProveedor) { this.nombreProveedor = nombreProveedor == null ? "" : nombreProveedor; }

    public int getEnMora() { return enMora; }
    public void setEnMora(int enMora) { this.enMora = enMora; }

    public int getPrestados() { return prestados; }
    public void setPrestados(int prestados) { this.prestados = prestados; }
}
