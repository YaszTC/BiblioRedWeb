package com.bibliored.controlador;

import com.bibliored.dao.LibroDAO;
import com.bibliored.dao.ProveedorDAO;
import com.bibliored.modelo.Proveedor;
import com.bibliored.util.Validacion;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.sql.SQLException;
import java.util.Map;

/**
 * Modulo de Proveedores.
 *
 * GET  /proveedores?tab=proveedores                 -> lista de proveedores
 * GET  /proveedores?tab=libros&proveedor=N          -> libros que surte un proveedor (formulario GET)
 * GET  /proveedores?accion=editar&id=N              -> abre el formulario con los datos del proveedor
 *
 * POST /proveedores  accion=registrar | actualizar | eliminar
 */
@WebServlet(name = "ProveedorServlet", urlPatterns = {"/proveedores"})
public class ProveedorServlet extends BaseServlet {

    private final ProveedorDAO proveedores = new ProveedorDAO();
    private final LibroDAO libros = new LibroDAO();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse res) throws ServletException, IOException {
        try {
            if (valor(req, "accion").equals("editar")) {
                Proveedor p = proveedores.buscarPorId(entero(req, "id"));
                if (p == null) {
                    mensaje(req, false, "El proveedor no existe");
                    redirigir(req, res, "/proveedores");
                    return;
                }
                req.setAttribute("proveedor", p);
                req.setAttribute("modal", "proveedor");
            }
            mostrar(req, res, pestana(req, "proveedores", "libros"));
        } catch (SQLException e) {
            errorBaseDatos(req, res, e);
        }
    }

    private void mostrar(HttpServletRequest req, HttpServletResponse res, String tab)
            throws SQLException, ServletException, IOException {
        int idProveedor = entero(req, "proveedor");
        req.setAttribute("tab", tab);
        req.setAttribute("proveedores", proveedores.listar(""));
        req.setAttribute("idProveedor", idProveedor);
        if (idProveedor > 0) {
            req.setAttribute("librosProveedor", libros.listarPorProveedor(idProveedor));
        }
        if (req.getAttribute("proveedor") == null) {
            req.setAttribute("proveedor", new Proveedor());
        }
        vista(req, res, "proveedores/index");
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
        Proveedor p = new Proveedor();
        p.setIdProveedor(esEdicion ? entero(req, "idProveedor") : 0);
        p.setIdentificacion(valor(req, "identificacion"));
        p.setNombre(valor(req, "nombre"));
        p.setDireccion(valor(req, "direccion"));
        p.setCorreo(valor(req, "correo").toLowerCase());
        p.setTelefono(valor(req, "telefono"));

        Map<String, String> errores = Validacion.proveedor(p);
        if (errores.isEmpty() && proveedores.existeIdentificacion(p.getIdentificacion(), p.getIdProveedor())) {
            errores.put("identificacion", "Ya existe un proveedor con ese NIT");
        }
        if (!errores.isEmpty()) {
            req.setAttribute("proveedor", p);
            req.setAttribute("modal", "proveedor");
            alertaError(req, Validacion.primero(errores));
            mostrar(req, res, "proveedores");
            return;
        }

        boolean ok = esEdicion ? proveedores.actualizar(p) : proveedores.registrar(p);
        mensaje(req, ok, ok ? (esEdicion ? "Proveedor actualizado" : "Proveedor registrado") : "No se pudo guardar el proveedor");
        redirigir(req, res, "/proveedores");
    }

    private void eliminar(HttpServletRequest req, HttpServletResponse res) throws SQLException, IOException {
        Proveedor p = proveedores.buscarPorId(entero(req, "idProveedor"));
        if (p == null) {
            mensaje(req, false, "El proveedor no existe");
        } else if (p.getLibros() > 0) {
            mensaje(req, false, "No se puede eliminar: el proveedor surte " + p.getLibros() + " libros del inventario");
        } else {
            boolean ok = proveedores.eliminar(p.getIdProveedor());
            mensaje(req, ok, ok ? "Proveedor eliminado" : "No se pudo eliminar el proveedor");
        }
        redirigir(req, res, "/proveedores");
    }
}
