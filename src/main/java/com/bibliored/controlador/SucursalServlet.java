package com.bibliored.controlador;

import com.bibliored.dao.PrestamoDAO;
import com.bibliored.dao.SucursalDAO;
import com.bibliored.dao.UsuarioDAO;
import com.bibliored.modelo.Sucursal;
import com.bibliored.util.Validacion;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.sql.SQLException;
import java.util.Map;

/**
 * Modulo de Sucursales.
 *
 * GET  /sucursales?tab=sucursales                  -> lista de sucursales
 * GET  /sucursales?tab=prestamos&sucursal=N        -> prestamos de una sucursal (formulario GET)
 * GET  /sucursales?tab=personal&sucursal=N         -> personal de una sucursal (formulario GET)
 * GET  /sucursales?accion=editar&id=N              -> abre el formulario con los datos de la sucursal
 *
 * POST /sucursales  accion=registrar | actualizar | eliminar
 */
@WebServlet(name = "SucursalServlet", urlPatterns = {"/sucursales"})
public class SucursalServlet extends BaseServlet {

    private final SucursalDAO sucursales = new SucursalDAO();
    private final PrestamoDAO prestamos = new PrestamoDAO();
    private final UsuarioDAO usuarios = new UsuarioDAO();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse res) throws ServletException, IOException {
        try {
            if (valor(req, "accion").equals("editar")) {
                Sucursal s = sucursales.buscarPorId(entero(req, "id"));
                if (s == null) {
                    mensaje(req, false, "La sucursal no existe");
                    redirigir(req, res, "/sucursales");
                    return;
                }
                req.setAttribute("sucursal", s);
                req.setAttribute("modal", "sucursal");
            }
            mostrar(req, res, pestana(req, "sucursales", "prestamos", "personal"));
        } catch (SQLException e) {
            errorBaseDatos(req, res, e);
        }
    }

    private void mostrar(HttpServletRequest req, HttpServletResponse res, String tab)
            throws SQLException, ServletException, IOException {
        // Por defecto los filtros muestran la sucursal elegida en el menu
        int idFiltro = req.getParameter("sucursal") != null ? entero(req, "sucursal") : sucursalActual(req);

        req.setAttribute("tab", tab);
        req.setAttribute("sucursales", sucursales.listar(""));
        req.setAttribute("idFiltro", idFiltro);
        if (idFiltro > 0) {
            req.setAttribute("prestamosSucursal", prestamos.listarPorSucursal(idFiltro));
            req.setAttribute("personal", usuarios.listarPorSucursal(idFiltro));
        }
        if (req.getAttribute("sucursal") == null) {
            req.setAttribute("sucursal", new Sucursal());
        }
        vista(req, res, "sucursales/index");
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse res) throws ServletException, IOException {
        try {
            switch (valor(req, "accion")) {
                case "registrar":
                    guardar(req, res, false);
                    break;
                case "actualizar":
                    guardar(req, res, true);
                    break;
                case "eliminar":
                    eliminar(req, res);
                    break;
                default:
                    res.sendError(HttpServletResponse.SC_BAD_REQUEST, "Acción no válida");
            }
        } catch (SQLException e) {
            errorBaseDatos(req, res, e);
        }
    }

    private void guardar(HttpServletRequest req, HttpServletResponse res, boolean esEdicion)
            throws SQLException, ServletException, IOException {
        Sucursal s = new Sucursal();
        s.setIdSucursal(esEdicion ? entero(req, "idSucursal") : 0);
        s.setNombre(valor(req, "nombre"));
        s.setAdministrador(valor(req, "administrador"));
        s.setDireccion(valor(req, "direccion"));
        s.setCorreo(valor(req, "correo").toLowerCase());
        s.setTelefono(valor(req, "telefono"));

        Map<String, String> errores = Validacion.sucursal(s);
        if (errores.isEmpty() && sucursales.existeNombre(s.getNombre(), s.getIdSucursal())) {
            errores.put("nombre", "Ya existe una sucursal con ese nombre");
        }
        if (!errores.isEmpty()) {
            req.setAttribute("sucursal", s);
            req.setAttribute("modal", "sucursal");
            alertaError(req, Validacion.primero(errores));
            mostrar(req, res, "sucursales");
            return;
        }

        boolean ok = esEdicion ? sucursales.actualizar(s) : sucursales.registrar(s);
        mensaje(req, ok, ok ? (esEdicion ? "Sucursal actualizada" : "Sucursal registrada") : "No se pudo guardar la sucursal");
        redirigir(req, res, "/sucursales");
    }

    private void eliminar(HttpServletRequest req, HttpServletResponse res) throws SQLException, IOException {
        int id = entero(req, "idSucursal");
        if (sucursales.contarRelacionados(id) > 0) {
            mensaje(req, false, "No se puede eliminar: la sucursal tiene personal o préstamos registrados");
        } else if (sucursales.eliminar(id)) {
            mensaje(req, true, "Sucursal eliminada");
            if (sucursalActual(req) == id) {
                req.getSession().removeAttribute("idSucursal");
            }
        } else {
            mensaje(req, false, "La sucursal no existe");
        }
        redirigir(req, res, "/sucursales");
    }
}
