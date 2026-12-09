package com.bibliored.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Totales para el resumen de la pagina de inicio.
 */
public class EstadisticaDAO {

    public Map<String, Integer> resumen() throws SQLException {
        String sql = "SELECT "
                   + " (SELECT COUNT(*) FROM libros) AS titulos, "
                   + " (SELECT COALESCE(SUM(unidades_disponibles), 0) FROM libros) AS unidades, "
                   + " (SELECT COUNT(*) FROM clientes) AS clientes, "
                   + " (SELECT COUNT(*) FROM prestamos WHERE estado_prestamo = 1) AS activos, "
                   + " (SELECT COUNT(*) FROM prestamos WHERE estado_prestamo = 1 AND fecha_devolucion_estimada < CURDATE()) AS mora, "
                   + " (SELECT COUNT(*) FROM sucursal) AS sucursales, "
                   + " (SELECT COUNT(*) FROM proveedores) AS proveedores";
        Map<String, Integer> datos = new LinkedHashMap<>();
        try (Connection con = Conexion.obtener();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            rs.next();
            for (String campo : new String[]{"titulos", "unidades", "clientes", "activos", "mora", "sucursales", "proveedores"}) {
                datos.put(campo, rs.getInt(campo));
            }
        }
        return datos;
    }
}
