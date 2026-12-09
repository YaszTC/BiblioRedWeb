package com.bibliored.dao;

import com.bibliored.modelo.Usuario;
import com.bibliored.util.Seguridad;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/**
 * Acceso a datos de la tabla personal (usuarios que inician sesion).
 */
public class UsuarioDAO {

    /**
     * Busca el usuario por correo y verifica la contrasena cifrada.
     * Devuelve null si el correo no existe o la contrasena no coincide.
     */
    public Usuario autenticar(String correo, String clave) throws SQLException {
        String sql = "SELECT p.*, s.nombre_sucursal FROM personal p "
                   + "INNER JOIN sucursal s ON s.id_sucursal = p.id_sucursal "
                   + "WHERE LOWER(p.correo_usuario) = ? LIMIT 1";
        try (Connection con = Conexion.obtener();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, correo.toLowerCase());
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next() && Seguridad.verificar(clave, rs.getString("contrasena"))) {
                    Usuario u = mapear(rs);
                    u.setNombreSucursal(rs.getString("nombre_sucursal"));
                    return u;
                }
                return null;
            }
        }
    }

    public boolean existe(String identificacion, String correo) throws SQLException {
        String sql = "SELECT 1 FROM personal WHERE identificacion_usuario = ? OR LOWER(correo_usuario) = ?";
        try (Connection con = Conexion.obtener();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, identificacion);
            ps.setString(2, correo.toLowerCase());
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        }
    }

    /** Registra una cuenta nueva con rol Bibliotecario y la contrasena cifrada. */
    public boolean registrar(Usuario u, String clave) throws SQLException {
        String sql = "INSERT INTO personal (identificacion_usuario, nombre_usuario, contrasena, direccion_usuario, "
                   + "correo_usuario, telefono_usuario, rol_usuario, id_sucursal) VALUES (?, ?, ?, ?, ?, ?, 'Bibliotecario', ?)";
        // El formulario de registro no pide direccion: se guarda vacia, como en la version PHP
        try (Connection con = Conexion.obtener();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, u.getIdentificacion());
            ps.setString(2, u.getNombre());
            ps.setString(3, Seguridad.cifrar(clave));
            ps.setString(4, u.getDireccion());
            ps.setString(5, u.getCorreo());
            ps.setString(6, u.getTelefono());
            ps.setInt(7, u.getIdSucursal());
            return ps.executeUpdate() == 1;
        }
    }

    public List<Usuario> listarPorSucursal(int idSucursal) throws SQLException {
        List<Usuario> lista = new ArrayList<>();
        try (Connection con = Conexion.obtener();
             PreparedStatement ps = con.prepareStatement(
                     "SELECT * FROM personal WHERE id_sucursal = ? ORDER BY nombre_usuario")) {
            ps.setInt(1, idSucursal);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    lista.add(mapear(rs));
                }
            }
        }
        return lista;
    }

    private Usuario mapear(ResultSet rs) throws SQLException {
        Usuario u = new Usuario();
        u.setIdUsuario(rs.getInt("id_usuario"));
        u.setIdentificacion(rs.getString("identificacion_usuario"));
        u.setNombre(rs.getString("nombre_usuario"));
        u.setDireccion(rs.getString("direccion_usuario"));
        u.setCorreo(rs.getString("correo_usuario"));
        u.setTelefono(rs.getString("telefono_usuario"));
        u.setRol(rs.getString("rol_usuario"));
        u.setIdSucursal(rs.getInt("id_sucursal"));
        return u;
    }
}
