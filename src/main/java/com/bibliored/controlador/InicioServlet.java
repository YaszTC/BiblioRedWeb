package com.bibliored.controlador;

import com.bibliored.dao.EstadisticaDAO;
import com.bibliored.dao.LibroDAO;
import com.bibliored.dao.PrestamoDAO;
import com.bibliored.modelo.Libro;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.sql.SQLException;
import java.util.List;

/**
 * Pagina de inicio: resumen de la red, proximos vencimientos y libros con pocas unidades.
 * GET /inicio
 */
@WebServlet(name = "InicioServlet", urlPatterns = {"/inicio"})
public class InicioServlet extends BaseServlet {

    private static final int FILAS = 6;

    private final EstadisticaDAO estadisticas = new EstadisticaDAO();
    private final PrestamoDAO prestamos = new PrestamoDAO();
    private final LibroDAO libros = new LibroDAO();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse res) throws ServletException, IOException {
        try {
            List<Libro> stockBajo = libros.listar("", "bajo");
            req.setAttribute("resumen", estadisticas.resumen());
            req.setAttribute("porVencer", prestamos.proximosVencimientos(FILAS));
            req.setAttribute("stockBajo", stockBajo.subList(0, Math.min(FILAS, stockBajo.size())));
            req.setAttribute("primerNombre", usuario(req).getNombre().split(" ")[0]);
            vista(req, res, "inicio/index");
        } catch (SQLException e) {
            errorBaseDatos(req, res, e);
        }
    }
}
