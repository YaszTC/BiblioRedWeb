package com.bibliored.dao;

import com.bibliored.modelo.Proveedor;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/**
 * Acceso a datos de la tabla proveedores.
 */
public class ProveedorDAO {

    // Proveedores con la cantidad de libros que surten y sus unidades
    private static final String SQL_BASE =
            "SELECT pr.*, "
            + " (SELECT COUNT(*) FROM libros l WHERE l.id_proveedor = pr.id_proveedor) AS libros, "
            + " (SELECT COALESCE(SUM(l.unidades_disponibles), 0) FROM libros l WHERE l.id_proveedor = pr.id_proveedor) AS unidades "
            + "FROM proveedores pr ";

    public List<Proveedor> listar(String texto) throws SQLException {
        String sql = SQL_BASE;
        boolean filtrar = texto != null && !texto.isBlank();
        if (filtrar) {
            sql += "WHERE pr.nombre_proveedor LIKE ? OR pr.identificacion_proveedor LIKE ? OR pr.correo_proveedor LIKE ? ";
        }
        sql += "ORDER BY pr.nombre_proveedor";
        try (Connection con = Conexion.obtener();
             PreparedStatement ps = con.prepareStatement(sql)) {
            if (filtrar) {
                String patron = "%" + texto.trim() + "%";
                ps.setString(1, patron);
                ps.setString(2, patron);
                ps.setString(3, patron);
            }
            return leerLista(ps);
        }
    }

    public Proveedor buscarPorId(int id) throws SQLException {
        try (Connection con = Conexion.obtener();
             PreparedStatement ps = con.prepareStatement(SQL_BASE + "WHERE pr.id_proveedor = ?")) {
            ps.setInt(1, id);
            List<Proveedor> lista = leerLista(ps);
            return lista.isEmpty() ? null : lista.get(0);
        }
    }

    public boolean existeIdentificacion(String identificacion, int idExcluir) throws SQLException {
        String sql = "SELECT 1 FROM proveedores WHERE identificacion_proveedor = ? AND id_proveedor <> ?";
        try (Connection con = Conexion.obtener();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, identificacion);
            ps.setInt(2, idExcluir);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        }
    }

    public boolean registrar(Proveedor p) throws SQLException {
        String sql = "INSERT INTO proveedores (identificacion_proveedor, nombre_proveedor, direccion_proveedor, "
                   + "correo_proveedor, telefono_proveedor) VALUES (?, ?, ?, ?, ?)";
        try (Connection con = Conexion.obtener();
             PreparedStatement ps = con.prepareStatement(sql)) {
            llenar(ps, p);
            return ps.executeUpdate() == 1;
        }
    }

    public boolean actualizar(Proveedor p) throws SQLException {
        String sql = "UPDATE proveedores SET identificacion_proveedor = ?, nombre_proveedor = ?, direccion_proveedor = ?, "
                   + "correo_proveedor = ?, telefono_proveedor = ? WHERE id_proveedor = ?";
        try (Connection con = Conexion.obtener();
             PreparedStatement ps = con.prepareStatement(sql)) {
            llenar(ps, p);
            ps.setInt(6, p.getIdProveedor());
            return ps.executeUpdate() == 1;
        }
    }

    public boolean eliminar(int id) throws SQLException {
        try (Connection con = Conexion.obtener();
             PreparedStatement ps = con.prepareStatement("DELETE FROM proveedores WHERE id_proveedor = ?")) {
            ps.setInt(1, id);
            return ps.executeUpdate() == 1;
        }
    }

    private void llenar(PreparedStatement ps, Proveedor p) throws SQLException {
        ps.setString(1, p.getIdentificacion());
        ps.setString(2, p.getNombre());
        ps.setString(3, p.getDireccion());
        ps.setString(4, p.getCorreo());
        ps.setString(5, p.getTelefono());
    }

    private List<Proveedor> leerLista(PreparedStatement ps) throws SQLException {
        List<Proveedor> lista = new ArrayList<>();
        try (ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                Proveedor p = new Proveedor();
                p.setIdProveedor(rs.getInt("id_proveedor"));
                p.setIdentificacion(rs.getString("identificacion_proveedor"));
                p.setNombre(rs.getString("nombre_proveedor"));
                p.setDireccion(rs.getString("direccion_proveedor"));
                p.setCorreo(rs.getString("correo_proveedor"));
                p.setTelefono(rs.getString("telefono_proveedor"));
                p.setLibros(rs.getInt("libros"));
                p.setUnidades(rs.getInt("unidades"));
                lista.add(p);
            }
        }
        return lista;
    }
}
