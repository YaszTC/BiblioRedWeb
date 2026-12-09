package com.bibliored.dao;

import com.bibliored.modelo.Prestamo;
import com.bibliored.util.Resultado;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/**
 * Acceso a datos de la tabla prestamos y reglas del prestamo y la devolucion.
 */
public class PrestamoDAO {

    private static final String SQL_BASE =
            "SELECT p.*, c.nombre_cliente, c.identificacion_cliente, c.telefono_cliente, "
            + " l.titulo_libro, l.autor_libro, s.nombre_sucursal, u.nombre_usuario, "
            + " DATEDIFF(CURDATE(), p.fecha_devolucion_estimada) AS dias_mora "
            + "FROM prestamos p "
            + "INNER JOIN clientes c ON c.id_cliente = p.id_cliente "
            + "INNER JOIN libros l ON l.id_libro = p.id_libro "
            + "LEFT JOIN sucursal s ON s.id_sucursal = p.id_sucursal "
            + "LEFT JOIN personal u ON u.id_usuario = p.id_usuario ";

    private static final String ORDEN = "ORDER BY p.estado_prestamo DESC, p.fecha_devolucion_estimada, p.id_registro DESC";

    /**
     * @param texto filtro por cliente o libro (puede ir vacio)
     * @param estado "activos", "mora", "devueltos" o "todos"
     */
    public List<Prestamo> listar(String texto, String estado) throws SQLException {
        StringBuilder sql = new StringBuilder(SQL_BASE).append("WHERE 1 = 1 ");
        switch (estado == null ? "" : estado) {
            case "activos":
                sql.append("AND p.estado_prestamo = 1 ");
                break;
            case "mora":
                sql.append("AND p.estado_prestamo = 1 AND p.fecha_devolucion_estimada < CURDATE() ");
                break;
            case "devueltos":
                sql.append("AND p.estado_prestamo = 0 ");
                break;
            case "aldia":
                sql.append("AND p.estado_prestamo = 1 AND p.fecha_devolucion_estimada >= CURDATE() ");
                break;
            default:
                break;
        }
        boolean filtrar = texto != null && !texto.isBlank();
        if (filtrar) {
            sql.append("AND (c.nombre_cliente LIKE ? OR c.identificacion_cliente LIKE ? OR l.titulo_libro LIKE ?) ");
        }
        // El historial muestra primero lo ultimo que se devolvio
        sql.append("devueltos".equals(estado) ? "ORDER BY p.fecha_devolucion DESC, p.id_registro DESC" : ORDEN);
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

    public List<Prestamo> listarPorCliente(int idCliente) throws SQLException {
        return listarPor("p.id_cliente", idCliente);
    }

    public List<Prestamo> listarPorSucursal(int idSucursal) throws SQLException {
        return listarPor("p.id_sucursal", idSucursal);
    }

    public List<Prestamo> listarPorLibro(int idLibro) throws SQLException {
        return listarPor("p.id_libro", idLibro);
    }

    /** Prestamos activos que vencen primero (para la pagina de inicio). */
    public List<Prestamo> proximosVencimientos(int limite) throws SQLException {
        String sql = SQL_BASE + "WHERE p.estado_prestamo = 1 ORDER BY p.fecha_devolucion_estimada LIMIT ?";
        try (Connection con = Conexion.obtener();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, limite);
            return leerLista(ps);
        }
    }

    /**
     * Registra un prestamo aplicando las reglas del negocio:
     * 1. El cliente no puede tener prestamos en mora.
     * 2. Maximo 3 prestamos activos por cliente.
     * 3. El libro debe estar disponible y tener unidades.
     * El prestamo y el descuento de la unidad se guardan en una transaccion (todo o nada).
     */
    public Resultado prestar(int idCliente, int idLibro, int idSucursal, int idUsuario, int dias) throws SQLException {
        try (Connection con = Conexion.obtener()) {
            // 1 y 2: situacion del cliente
            int activos;
            int enMora;
            try (PreparedStatement ps = con.prepareStatement(
                    "SELECT COUNT(*) AS activos, "
                    + "COALESCE(SUM(fecha_devolucion_estimada < CURDATE()), 0) AS mora "
                    + "FROM prestamos WHERE id_cliente = ? AND estado_prestamo = 1")) {
                ps.setInt(1, idCliente);
                try (ResultSet rs = ps.executeQuery()) {
                    rs.next();
                    activos = rs.getInt("activos");
                    enMora = rs.getInt("mora");
                }
            }
            if (enMora > 0) {
                return Resultado.error("El cliente tiene préstamos en mora. Debe devolverlos antes de un nuevo préstamo.");
            }
            if (activos >= Prestamo.MAX_ACTIVOS_POR_CLIENTE) {
                return Resultado.error("El cliente ya tiene " + Prestamo.MAX_ACTIVOS_POR_CLIENTE
                        + " préstamos activos (máximo permitido)");
            }

            con.setAutoCommit(false);
            try {
                // 3: se descuenta la unidad solo si el libro se puede prestar
                int filas;
                try (PreparedStatement ps = con.prepareStatement(
                        "UPDATE libros SET unidades_disponibles = unidades_disponibles - 1 "
                        + "WHERE id_libro = ? AND disponibilidad = 1 AND unidades_disponibles > 0")) {
                    ps.setInt(1, idLibro);
                    filas = ps.executeUpdate();
                }
                if (filas == 0) {
                    con.rollback();
                    return Resultado.error("Este libro no tiene unidades disponibles");
                }

                try (PreparedStatement ps = con.prepareStatement(
                        "INSERT INTO prestamos (estado_prestamo, fecha_prestamo, fecha_devolucion_estimada, "
                        + "id_libro, id_cliente, id_usuario, id_sucursal) "
                        + "VALUES (1, CURDATE(), DATE_ADD(CURDATE(), INTERVAL ? DAY), ?, ?, ?, ?)")) {
                    ps.setInt(1, dias);
                    ps.setInt(2, idLibro);
                    ps.setInt(3, idCliente);
                    ps.setInt(4, idUsuario);
                    ps.setInt(5, idSucursal);
                    ps.executeUpdate();
                }

                con.commit();
                return Resultado.ok("Préstamo registrado. Debe devolverse en " + dias + " días.");
            } catch (SQLException e) {
                con.rollback();
                throw e;
            }
        }
    }

    /**
     * Registra la devolucion: marca el prestamo como devuelto y suma la unidad al libro,
     * en una sola transaccion. Informa si se devolvio con retraso.
     */
    public Resultado devolver(int idRegistro) throws SQLException {
        try (Connection con = Conexion.obtener()) {
            int idLibro;
            int diasMora;
            try (PreparedStatement ps = con.prepareStatement(
                    "SELECT id_libro, DATEDIFF(CURDATE(), fecha_devolucion_estimada) AS dias_mora "
                    + "FROM prestamos WHERE id_registro = ? AND estado_prestamo = 1")) {
                ps.setInt(1, idRegistro);
                try (ResultSet rs = ps.executeQuery()) {
                    if (!rs.next()) {
                        return Resultado.error("El préstamo no existe o ya fue devuelto");
                    }
                    idLibro = rs.getInt("id_libro");
                    diasMora = rs.getInt("dias_mora");
                }
            }

            con.setAutoCommit(false);
            try {
                try (PreparedStatement ps = con.prepareStatement(
                        "UPDATE prestamos SET estado_prestamo = 0, fecha_devolucion = CURDATE() WHERE id_registro = ?")) {
                    ps.setInt(1, idRegistro);
                    ps.executeUpdate();
                }
                try (PreparedStatement ps = con.prepareStatement(
                        "UPDATE libros SET unidades_disponibles = unidades_disponibles + 1 WHERE id_libro = ?")) {
                    ps.setInt(1, idLibro);
                    ps.executeUpdate();
                }
                con.commit();
            } catch (SQLException e) {
                con.rollback();
                throw e;
            }

            return diasMora > 0
                    ? Resultado.ok("Devolución registrada con " + diasMora + " días de retraso.")
                    : Resultado.ok("Devolución registrada a tiempo.");
        }
    }

    private List<Prestamo> listarPor(String columna, int id) throws SQLException {
        // La columna viene del propio codigo (no del usuario), por eso es seguro concatenarla
        String sql = SQL_BASE + "WHERE " + columna + " = ? " + ORDEN;
        try (Connection con = Conexion.obtener();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, id);
            return leerLista(ps);
        }
    }

    private List<Prestamo> leerLista(PreparedStatement ps) throws SQLException {
        List<Prestamo> lista = new ArrayList<>();
        try (ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                Prestamo p = new Prestamo();
                p.setIdRegistro(rs.getInt("id_registro"));
                p.setEstado(rs.getInt("estado_prestamo"));
                p.setFechaPrestamo(rs.getDate("fecha_prestamo"));
                p.setFechaDevolucionEstimada(rs.getDate("fecha_devolucion_estimada"));
                p.setFechaDevolucion(rs.getDate("fecha_devolucion"));
                p.setIdLibro(rs.getInt("id_libro"));
                p.setIdCliente(rs.getInt("id_cliente"));
                p.setIdUsuario(rs.getInt("id_usuario"));
                p.setIdSucursal(rs.getInt("id_sucursal"));
                p.setTituloLibro(rs.getString("titulo_libro"));
                p.setAutorLibro(rs.getString("autor_libro"));
                p.setNombreCliente(rs.getString("nombre_cliente"));
                p.setIdentificacionCliente(rs.getString("identificacion_cliente"));
                p.setTelefonoCliente(rs.getString("telefono_cliente"));
                p.setNombreSucursal(rs.getString("nombre_sucursal"));
                p.setNombreUsuario(rs.getString("nombre_usuario"));
                p.setDiasMora(rs.getInt("dias_mora"));
                lista.add(p);
            }
        }
        return lista;
    }
}
