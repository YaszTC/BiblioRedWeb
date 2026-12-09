package com.bibliored.dao;

import java.io.IOException;
import java.io.InputStream;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;

/**
 * Abre conexiones JDBC a la base de datos bibliored.
 * Los datos de acceso se leen de src/main/resources/db.properties.
 */
public final class Conexion {

    private static final Properties CONFIG = new Properties();

    static {
        try (InputStream in = Conexion.class.getClassLoader().getResourceAsStream("db.properties")) {
            if (in == null) {
                throw new IllegalStateException("No se encontro el archivo db.properties");
            }
            CONFIG.load(in);
            Class.forName(CONFIG.getProperty("db.driver", "com.mysql.cj.jdbc.Driver"));
        } catch (IOException | ClassNotFoundException e) {
            throw new IllegalStateException("No se pudo cargar la configuracion de la base de datos", e);
        }
    }

    private Conexion() {
    }

    public static Connection obtener() throws SQLException {
        return DriverManager.getConnection(
                CONFIG.getProperty("db.url"),
                CONFIG.getProperty("db.usuario"),
                CONFIG.getProperty("db.clave", ""));
    }
}
