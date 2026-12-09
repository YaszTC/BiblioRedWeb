package com.bibliored.dao;

import com.bibliored.modelo.Sucursal;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/**
 * Acceso a datos de la tabla sucursal.
 */
public class SucursalDAO {

    // Sucursales con su personal y sus prestamos activos
    private static final String SQL_BASE =
            "SELECT s.*, "
            + " (SELECT COUNT(*) FROM personal u WHERE u.id_sucursal = s.id_sucursal) AS personal, "
            + " (SELECT COUNT(*) FROM prestamos p WHERE p.id_sucursal = s.id_sucursal AND p.estado_prestamo = 1) AS activos "
            + "FROM sucursal s ";

    public List<Sucursal> listar(String texto) throws SQLException {
        String sql = SQL_BASE;
        boolean filtrar = texto != null && !texto.isBlank();
        if (filtrar) {
            sql += "WHERE s.nombre_sucursal LIKE ? OR s.administrador_sucursal LIKE ? OR s.direccion_sucursal LIKE ? ";
        }
        sql += "ORDER BY s.nombre_sucursal";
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

    public Sucursal buscarPorId(int id) throws SQLException {
        try (Connection con = Conexion.obtener();
             PreparedStatement ps = con.prepareStatement(SQL_BASE + "WHERE s.id_sucursal = ?")) {
            ps.setInt(1, id);
            List<Sucursal> lista = leerLista(ps);
            return lista.isEmpty() ? null : lista.get(0);
        }
    }

    public boolean existeNombre(String nombre, int idExcluir) throws SQLException {
        String sql = "SELECT 1 FROM sucursal WHERE nombre_sucursal = ? AND id_sucursal <> ?";
        try (Connection con = Conexion.obtener();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, nombre);
            ps.setInt(2, idExcluir);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        }
    }

    public boolean registrar(Sucursal s) throws SQLException {
        String sql = "INSERT INTO sucursal (nombre_sucursal, administrador_sucursal, direccion_sucursal, "
                   + "correo_sucursal, telefono_sucursal) VALUES (?, ?, ?, ?, ?)";
        try (Connection con = Conexion.obtener();
             PreparedStatement ps = con.prepareStatement(sql)) {
            llenar(ps, s);
            return ps.executeUpdate() == 1;
        }
    }

    public boolean actualizar(Sucursal s) throws SQLException {
        String sql = "UPDATE sucursal SET nombre_sucursal = ?, administrador_sucursal = ?, direccion_sucursal = ?, "
                   + "correo_sucursal = ?, telefono_sucursal = ? WHERE id_sucursal = ?";
        try (Connection con = Conexion.obtener();
             PreparedStatement ps = con.prepareStatement(sql)) {
            llenar(ps, s);
            ps.setInt(6, s.getIdSucursal());
            return ps.executeUpdate() == 1;
        }
    }

    /** Personal mas prestamos (de cualquier estado) que dependen de la sucursal. */
    public int contarRelacionados(int id) throws SQLException {
        String sql = "SELECT (SELECT COUNT(*) FROM personal WHERE id_sucursal = ?) "
                   + "+ (SELECT COUNT(*) FROM prestamos WHERE id_sucursal = ?)";
        try (Connection con = Conexion.obtener();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, id);
            ps.setInt(2, id);
            try (ResultSet rs = ps.executeQuery()) {
                rs.next();
                return rs.getInt(1);
            }
        }
    }

    public boolean eliminar(int id) throws SQLException {
        try (Connection con = Conexion.obtener();
             PreparedStatement ps = con.prepareStatement("DELETE FROM sucursal WHERE id_sucursal = ?")) {
            ps.setInt(1, id);
            return ps.executeUpdate() == 1;
        }
    }

    private void llenar(PreparedStatement ps, Sucursal s) throws SQLException {
        ps.setString(1, s.getNombre());
        ps.setString(2, s.getAdministrador());
        ps.setString(3, s.getDireccion());
        ps.setString(4, s.getCorreo());
        ps.setString(5, s.getTelefono());
    }

    private List<Sucursal> leerLista(PreparedStatement ps) throws SQLException {
        List<Sucursal> lista = new ArrayList<>();
        try (ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                Sucursal s = new Sucursal();
                s.setIdSucursal(rs.getInt("id_sucursal"));
                s.setNombre(rs.getString("nombre_sucursal"));
                s.setAdministrador(rs.getString("administrador_sucursal"));
                s.setDireccion(rs.getString("direccion_sucursal"));
                s.setCorreo(rs.getString("correo_sucursal"));
                s.setTelefono(rs.getString("telefono_sucursal"));
                s.setPersonal(rs.getInt("personal"));
                s.setPrestamosActivos(rs.getInt("activos"));
                lista.add(s);
            }
        }
        return lista;
    }
}
