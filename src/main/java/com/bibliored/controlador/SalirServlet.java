package com.bibliored.controlador;

import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import java.io.IOException;

/**
 * Cierra la sesion.
 * POST /salir -> se usa POST para que un enlace externo no pueda cerrar la sesion.
 */
@WebServlet(name = "SalirServlet", urlPatterns = {"/salir"})
public class SalirServlet extends BaseServlet {

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse res) throws IOException {
        HttpSession sesion = req.getSession(false);
        if (sesion != null) {
            sesion.invalidate();
        }
        redirigir(req, res, "/login");
    }

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse res) throws IOException {
        redirigir(req, res, "/inicio");
    }
}
