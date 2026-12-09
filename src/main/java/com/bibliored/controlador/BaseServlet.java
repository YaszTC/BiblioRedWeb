package com.bibliored.controlador;

import com.bibliored.dao.SucursalDAO;
import com.bibliored.modelo.Usuario;

import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import java.io.IOException;
import java.sql.SQLException;
import java.util.Arrays;

/**
 * Metodos comunes a todos los controladores: leer parametros, mostrar vistas,
 * redirigir, dejar alertas para la siguiente pagina y manejar la sucursal de trabajo.
 */
public abstract class BaseServlet extends HttpServlet {

    private final SucursalDAO sucursalesMenu = new SucursalDAO();

    /** Valor de un parametro del formulario, sin espacios al inicio ni al final. */
    protected static String valor(HttpServletRequest req, String nombre) {
        String v = req.getParameter(nombre);
        return v == null ? "" : v.trim();
    }

    /** Valor numerico de un parametro; 0 si no viene o no es un numero. */
    protected static int entero(HttpServletRequest req, String nombre) {
        try {
            return Integer.parseInt(valor(req, nombre));
        } catch (NumberFormatException e) {
            return 0;
        }
    }

    /** Pestana pedida por GET; si no es una de las permitidas se usa la primera. */
    protected static String pestana(HttpServletRequest req, String... permitidas) {
        String tab = valor(req, "tab");
        return Arrays.asList(permitidas).contains(tab) ? tab : permitidas[0];
    }

    /**
     * Muestra la vista /WEB-INF/vistas/{nombre}.jsp.
     * Antes carga las sucursales del menu lateral y la sucursal de trabajo.
     */
    protected void vista(HttpServletRequest req, HttpServletResponse res, String nombre)
            throws ServletException, IOException {
        if (usuario(req) != null) {
            try {
                req.setAttribute("sucursalesMenu", sucursalesMenu.listar(""));
            } catch (SQLException e) {
                log("No se pudieron cargar las sucursales del menu", e);
                req.setAttribute("sucursalesMenu", java.util.Collections.emptyList());
            }
            req.setAttribute("sucursalActual", sucursalActual(req));
            // Pagina actual, para volver a ella despues de cambiar la sucursal del menu
            String ruta = req.getServletPath();
            req.setAttribute("rutaActual", req.getQueryString() == null ? ruta : ruta + "?" + req.getQueryString());
        }
        req.getRequestDispatcher("/WEB-INF/vistas/" + nombre + ".jsp").forward(req, res);
    }

    /** Redirige con GET a una ruta de la aplicacion (patron Post/Redirect/Get). */
    protected static void redirigir(HttpServletRequest req, HttpServletResponse res, String ruta) throws IOException {
        res.sendRedirect(req.getContextPath() + ruta);
    }

    /** Alerta que se muestra una sola vez en la siguiente pagina (se guarda en sesion). */
    protected static void mensaje(HttpServletRequest req, boolean ok, String texto) {
        HttpSession sesion = req.getSession();
        sesion.setAttribute("msgTipo", ok ? "ok" : "error");
        sesion.setAttribute("msgTexto", texto);
    }

    /** Alerta de error en la misma respuesta (cuando se vuelve a mostrar un formulario). */
    protected static void alertaError(HttpServletRequest req, String texto) {
        req.setAttribute("alertaError", texto);
    }

    /** Usuario que inicio sesion. */
    protected static Usuario usuario(HttpServletRequest req) {
        HttpSession sesion = req.getSession(false);
        return sesion == null ? null : (Usuario) sesion.getAttribute("usuario");
    }

    /** Sucursal elegida en el menu lateral: en ella se registran los prestamos nuevos. */
    protected static int sucursalActual(HttpServletRequest req) {
        Object id = req.getSession().getAttribute("idSucursal");
        return id == null ? 0 : (Integer) id;
    }

    /** Si falla la base de datos se muestra un aviso en lugar de la pantalla de error del servidor. */
    protected void errorBaseDatos(HttpServletRequest req, HttpServletResponse res, SQLException e)
            throws ServletException, IOException {
        log("Error de base de datos", e);
        req.setAttribute("errorBD", "No fue posible completar la operación con la base de datos. "
                + "Verifica que MySQL esté encendido e intenta de nuevo.");
        vista(req, res, "error");
    }
}
