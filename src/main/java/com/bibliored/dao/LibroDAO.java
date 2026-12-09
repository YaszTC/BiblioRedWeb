package com.bibliored.dao;

import com.bibliored.modelo.Libro;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/**
 * Acceso a datos de la tabla libros (inventario).
 */
public class LibroDAO {

    private static final String SQL_BASE =
            "SELECT l.*, pr.nombre_proveedor, "
            + " (SELECT COUNT(*) FROM prestamos p WHERE p.id_libro = l.id_libro AND p.estado_prestamo = 1) AS prestados, "
            + " (SELECT COUNT(*) FROM prestamos p WHERE p.id_libro = l.id_libro AND p.estado_prestamo = 1 "
            + "     AND p.fecha_devolucion_estimada < CURDATE()) AS en_mora "
            + "FROM libros l LEFT JOIN proveedores pr ON pr.id_proveedor = l.id_proveedor ";

    /**
     * @param texto filtro por titulo, autor o categoria (puede ir vacio)
     * @param vista "todos", "bajo" (pocas unidades) o "nodisponibles"
     */
    public List<Libro> listar(String texto, String vista) throws SQLException {
        StringBuilder sql = new StringBuilder(SQL_BASE).append("WHERE 1 = 1 ");
        String orden = "ORDER BY l.titulo_libro";
        if ("bajo".equals(vista)) {
            sql.append("AND l.disponibilidad = 1 AND l.unidades_disponibles <= ").append(Libro.POCAS_UNIDADES).append(' ');
            orden = "ORDER BY l.unidades_disponibles, l.titulo_libro";
        } else if ("nodisponibles".equals(vista)) {
            sql.append("AND l.disponibilidad = 0 ");
        }
        boolean filtrar = texto != null && !texto.isBlank();
        if (filtrar) {
            sql.append("AND (l.titulo_libro LIKE ? OR l.autor_libro LIKE ? OR l.categoria_libro LIKE ?) ");
        }
        sql.append(orden);

        try (Connection con = Conexion.obtener();
             PreparedStatement ps = con.prepareStatement(sql.toString())) {
            if (filtrar) {
                String patron = "%" + texto.trim() + "%";
                ps.setString(1, patron);
                ps.setString(2, patron);
                ps.setString(3, patron);
            }
            return leerLista(ps);
        }
    }

    /** Consulta de libros, opcionalmente de una sola categoria. */
    public List<Libro> listarPorCategoria(String categoria) throws SQLException {
        boolean filtrar = categoria != null && !categoria.isBlank();
        String sql = SQL_BASE + (filtrar ? "WHERE l.categoria_libro = ? " : "") + "ORDER BY l.titulo_libro";
        try (Connection con = Conexion.obtener();
             PreparedStatement ps = con.prepareStatement(sql)) {
            if (filtrar) {
                ps.setString(1, categoria);
            }
            return leerLista(ps);
        }
    }

    /** Libros que se pueden prestar: disponibles y con unidades. */
    public List<Libro> listarPrestables() throws SQLException {
        String sql = SQL_BASE + "WHERE l.disponibilidad = 1 AND l.unidades_disponibles > 0 ORDER BY l.titulo_libro";
        try (Connection con = Conexion.obtener();
             PreparedStatement ps = con.prepareStatement(sql)) {
            return leerLista(ps);
        }
    }

    public List<Libro> listarPorProveedor(int idProveedor) throws SQLException {
        String sql = SQL_BASE + "WHERE l.id_proveedor = ? ORDER BY l.titulo_libro";
        try (Connection con = Conexion.obtener();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, idProveedor);
            return leerLista(ps);
        }
    }

    public Libro buscarPorId(int id) throws SQLException {
        try (Connection con = Conexion.obtener();
             PreparedStatement ps = con.prepareStatement(SQL_BASE + "WHERE l.id_libro = ?")) {
            ps.setInt(1, id);
            List<Libro> lista = leerLista(ps);
            return lista.isEmpty() ? null : lista.get(0);
        }
    }

    public List<String> categorias() throws SQLException {
        List<String> lista = new ArrayList<>();
        try (Connection con = Conexion.obtener();
             PreparedStatement ps = con.prepareStatement(
                     "SELECT DISTINCT categoria_libro FROM libros WHERE categoria_libro IS NOT NULL AND categoria_libro <> '' ORDER BY categoria_libro");
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                lista.add(rs.getString(1));
            }
        }
        return lista;
    }

    /** Evita registrar dos veces el mismo titulo del mismo autor. */
    public boolean existe(String titulo, String autor, int idExcluir) throws SQLException {
        String sql = "SELECT 1 FROM libros WHERE titulo_libro = ? AND autor_libro = ? AND id_libro <> ?";
        try (Connection con = Conexion.obtener();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, titulo);
            ps.setString(2, autor);
            ps.setInt(3, idExcluir);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        }
    }

    public boolean registrar(Libro l) throws SQLException {
        String sql = "INSERT INTO libros (titulo_libro, autor_libro, categoria_libro, unidades_disponibles, "
                   + "estado_fisico, disponibilidad, id_proveedor) VALUES (?, ?, ?, ?, ?, ?, ?)";
        try (Connection con = Conexion.obtener();
             PreparedStatement ps = con.prepareStatement(sql)) {
            llenar(ps, l);
            return ps.executeUpdate() == 1;
        }
    }

    public boolean actualizar(Libro l) throws SQLException {
        String sql = "UPDATE libros SET titulo_libro = ?, autor_libro = ?, categoria_libro = ?, unidades_disponibles = ?, "
                   + "estado_fisico = ?, disponibilidad = ?, id_proveedor = ? WHERE id_libro = ?";
        try (Connection con = Conexion.obtener();
             PreparedStatement ps = con.prepareStatement(sql)) {
            llenar(ps, l);
            ps.setInt(8, l.getIdLibro());
            return ps.executeUpdate() == 1;
        }
    }

    /**
     * Suma (entrada) o resta (salida) unidades. Una salida no puede dejar el libro en negativo:
     * la condicion del WHERE lo impide y en ese caso no se actualiza ninguna fila.
     */
    public boolean ajustarUnidades(int idLibro, int cambio) throws SQLException {
        String sql = "UPDATE libros SET unidades_disponibles = unidades_disponibles + ? "
                   + "WHERE id_libro = ? AND unidades_disponibles + ? >= 0";
        try (Connection con = Conexion.obtener();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, cambio);
            ps.setInt(2, idLibro);
            ps.setInt(3, cambio);
            return ps.executeUpdate() == 1;
        }
    }

    public int contarPrestamos(int idLibro) throws SQLException {
        try (Connection con = Conexion.obtener();
             PreparedStatement ps = con.prepareStatement("SELECT COUNT(*) FROM prestamos WHERE id_libro = ?")) {
            ps.setInt(1, idLibro);
            try (ResultSet rs = ps.executeQuery()) {
                rs.next();
                return rs.getInt(1);
            }
        }
    }

    public boolean eliminar(int idLibro) throws SQLException {
        try (Connection con = Conexion.obtener();
             PreparedStatement ps = con.prepareStatement("DELETE FROM libros WHERE id_libro = ?")) {
            ps.setInt(1, idLibro);
            return ps.executeUpdate() == 1;
        }
    }

    private void llenar(PreparedStatement ps, Libro l) throws SQLException {
        ps.setString(1, l.getTitulo());
        ps.setString(2, l.getAutor());
        ps.setString(3, l.getCategoria());
        ps.setInt(4, l.getUnidadesDisponibles());
        ps.setString(5, l.getEstadoFisico());
        ps.setInt(6, l.getDisponibilidad());
        ps.setInt(7, l.getIdProveedor());
    }

    private List<Libro> leerLista(PreparedStatement ps) throws SQLException {
        List<Libro> lista = new ArrayList<>();
        try (ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                Libro l = new Libro();
                l.setIdLibro(rs.getInt("id_libro"));
                l.setTitulo(rs.getString("titulo_libro"));
                l.setAutor(rs.getString("autor_libro"));
                l.setCategoria(rs.getString("categoria_libro"));
                l.setUnidadesDisponibles(rs.getInt("unidades_disponibles"));
                l.setEstadoFisico(rs.getString("estado_fisico"));
                l.setDisponibilidad(rs.getInt("disponibilidad"));
                l.setIdProveedor(rs.getInt("id_proveedor"));
                l.setNombreProveedor(rs.getString("nombre_proveedor"));
                l.setPrestados(rs.getInt("prestados"));
                l.setEnMora(rs.getInt("en_mora"));
                lista.add(l);
            }
        }
        return lista;
    }
}
