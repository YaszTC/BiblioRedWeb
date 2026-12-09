package com.bibliored.dao;

import com.bibliored.modelo.Cliente;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/**
 * Acceso a datos de la tabla clientes.
 * Todas las consultas usan PreparedStatement para evitar inyeccion SQL.
 */
public class ClienteDAO {

    // Clientes con su numero de prestamos activos y en mora
    private static final String SQL_LISTAR =
            "SELECT c.*, "
            + " (SELECT COUNT(*) FROM prestamos p WHERE p.id_cliente = c.id_cliente) AS total, "
            + " (SELECT COUNT(*) FROM prestamos p WHERE p.id_cliente = c.id_cliente AND p.estado_prestamo = 1) AS activos, "
            + " (SELECT COUNT(*) FROM prestamos p WHERE p.id_cliente = c.id_cliente AND p.estado_prestamo = 1 "
            + "     AND p.fecha_devolucion_estimada < CURDATE()) AS en_mora "
            + "FROM clientes c ";

    public List<Cliente> listar(String texto) throws SQLException {
        String sql = SQL_LISTAR;
        boolean filtrar = texto != null && !texto.isBlank();
        if (filtrar) {
            sql += "WHERE c.nombre_cliente LIKE ? OR c.identificacion_cliente LIKE ? OR c.correo_cliente LIKE ? ";
        }
        sql += "ORDER BY c.nombre_cliente";

        List<Cliente> lista = new ArrayList<>();
        try (Connection con = Conexion.obtener();
             PreparedStatement ps = con.prepareStatement(sql)) {
            if (filtrar) {
                String patron = "%" + texto.trim() + "%";
                ps.setString(1, patron);
                ps.setString(2, patron);
                ps.setString(3, patron);
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Cliente c = mapear(rs);
                    c.setPrestamosTotales(rs.getInt("total"));
                    c.setPrestamosActivos(rs.getInt("activos"));
                    c.setPrestamosEnMora(rs.getInt("en_mora"));
                    lista.add(c);
                }
            }
        }
        return lista;
    }

    public Cliente buscarPorId(int id) throws SQLException {
        try (Connection con = Conexion.obtener();
             PreparedStatement ps = con.prepareStatement(SQL_LISTAR + "WHERE c.id_cliente = ?")) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) {
                    return null;
                }
                Cliente c = mapear(rs);
                c.setPrestamosTotales(rs.getInt("total"));
                c.setPrestamosActivos(rs.getInt("activos"));
                c.setPrestamosEnMora(rs.getInt("en_mora"));
                return c;
            }
        }
    }

    /** Verifica si la identificacion ya pertenece a otro cliente (idExcluir = 0 al registrar). */
    public boolean existeIdentificacion(String identificacion, int idExcluir) throws SQLException {
        String sql = "SELECT 1 FROM clientes WHERE identificacion_cliente = ? AND id_cliente <> ?";
        try (Connection con = Conexion.obtener();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, identificacion);
            ps.setInt(2, idExcluir);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        }
    }

    public boolean registrar(Cliente c) throws SQLException {
        String sql = "INSERT INTO clientes (identificacion_cliente, nombre_cliente, direccion_cliente, correo_cliente, telefono_cliente) "
                   + "VALUES (?, ?, ?, ?, ?)";
        try (Connection con = Conexion.obtener();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, c.getIdentificacion());
            ps.setString(2, c.getNombre());
            ps.setString(3, c.getDireccion());
            ps.setString(4, c.getCorreo());
            ps.setString(5, c.getTelefono());
            return ps.executeUpdate() == 1;
        }
    }

    public boolean actualizar(Cliente c) throws SQLException {
        String sql = "UPDATE clientes SET identificacion_cliente = ?, nombre_cliente = ?, direccion_cliente = ?, "
                   + "correo_cliente = ?, telefono_cliente = ? WHERE id_cliente = ?";
        try (Connection con = Conexion.obtener();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, c.getIdentificacion());
            ps.setString(2, c.getNombre());
            ps.setString(3, c.getDireccion());
            ps.setString(4, c.getCorreo());
            ps.setString(5, c.getTelefono());
            ps.setInt(6, c.getIdCliente());
            return ps.executeUpdate() == 1;
        }
    }

    /** Numero de prestamos (activos o devueltos) que tiene el cliente. */
    public int contarPrestamos(int idCliente) throws SQLException {
        try (Connection con = Conexion.obtener();
             PreparedStatement ps = con.prepareStatement("SELECT COUNT(*) FROM prestamos WHERE id_cliente = ?")) {
            ps.setInt(1, idCliente);
            try (ResultSet rs = ps.executeQuery()) {
                rs.next();
                return rs.getInt(1);
            }
        }
    }

    public boolean eliminar(int idCliente) throws SQLException {
        try (Connection con = Conexion.obtener();
             PreparedStatement ps = con.prepareStatement("DELETE FROM clientes WHERE id_cliente = ?")) {
            ps.setInt(1, idCliente);
            return ps.executeUpdate() == 1;
        }
    }

    private Cliente mapear(ResultSet rs) throws SQLException {
        return new Cliente(
                rs.getInt("id_cliente"),
                rs.getString("identificacion_cliente"),
                rs.getString("nombre_cliente"),
                rs.getString("direccion_cliente"),
                rs.getString("correo_cliente"),
                rs.getString("telefono_cliente"));
    }
}
