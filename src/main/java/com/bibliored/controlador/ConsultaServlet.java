package com.bibliored.controlador;

import com.bibliored.dao.ClienteDAO;
import com.bibliored.dao.LibroDAO;
import com.bibliored.dao.PrestamoDAO;
import com.bibliored.dao.ProveedorDAO;
import com.bibliored.modelo.Libro;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.sql.SQLException;

/**
 * Modulo de Consultas (solo lectura). Todo va por GET porque no modifica datos.
 *
 * GET /consultas?tab=libros&categoria=X   -> consulta de libros, filtrada por categoria
 * GET /consultas?tab=prestamos | mora | clientes | proveedores
 * GET /consultas?accion=detalle&id=N      -> detalle de un libro y sus prestamos
 */
@WebServlet(name = "ConsultaServlet", urlPatterns = {"/consultas"})
public class ConsultaServlet extends BaseServlet {

    private final LibroDAO libros = new LibroDAO();
    private final PrestamoDAO prestamos = new PrestamoDAO();
    private final ClienteDAO clientes = new ClienteDAO();
    private final ProveedorDAO proveedores = new ProveedorDAO();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse res) throws ServletException, IOException {
        try {
            if (valor(req, "accion").equals("detalle")) {
                Libro libro = libros.buscarPorId(entero(req, "id"));
                if (libro != null) {
                    req.setAttribute("libro", libro);
                    req.setAttribute("prestamosLibro", prestamos.listarPorLibro(libro.getIdLibro()));
                    req.setAttribute("modal", "libro");
                }
            }

            String categoria = valor(req, "categoria");
            req.setAttribute("tab", pestana(req, "libros", "prestamos", "mora", "clientes", "proveedores"));
            req.setAttribute("categoria", categoria);
            req.setAttribute("categorias", libros.categorias());
            req.setAttribute("libros", libros.listarPorCategoria(categoria));
            req.setAttribute("prestamos", prestamos.listar("", "todos"));
            req.setAttribute("mora", prestamos.listar("", "mora"));
            req.setAttribute("clientes", clientes.listar(""));
            req.setAttribute("proveedores", proveedores.listar(""));
            vista(req, res, "consultas/index");
        } catch (SQLException e) {
            errorBaseDatos(req, res, e);
        }
    }
}
