package com.bibliored.controlador;

import com.bibliored.dao.SucursalDAO;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.sql.SQLException;

/**
 * Selector de sucursal del menu lateral.
 * POST /sucursal-actual  idSucursal, volver -> guarda la sucursal de trabajo en la sesion
 * Los prestamos nuevos se registran en la sucursal elegida.
 */
@WebServlet(name = "SucursalActualServlet", urlPatterns = {"/sucursal-actual"})
public class SucursalActualServlet extends BaseServlet {

    private final SucursalDAO sucursales = new SucursalDAO();

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse res) throws ServletException, IOException {
        int id = entero(req, "idSucursal");
        try {
            if (sucursales.buscarPorId(id) == null) {
                mensaje(req, false, "Sucursal no válida");
            } else {
                req.getSession().setAttribute("idSucursal", id);
                mensaje(req, true, "Sucursal seleccionada");
            }
        } catch (SQLException e) {
            errorBaseDatos(req, res, e);
            return;
        }

        // Vuelve a la pagina donde estaba; solo se aceptan rutas internas de la aplicacion
        String volver = valor(req, "volver");
        boolean interna = volver.startsWith("/") && !volver.startsWith("//") && !volver.contains("\\");
        redirigir(req, res, interna ? volver : "/inicio");
    }

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse res) throws IOException {
        redirigir(req, res, "/inicio");
    }
}
