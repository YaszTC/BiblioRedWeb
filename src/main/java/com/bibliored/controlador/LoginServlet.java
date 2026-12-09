package com.bibliored.controlador;

import com.bibliored.dao.SucursalDAO;
import com.bibliored.dao.UsuarioDAO;
import com.bibliored.modelo.Usuario;
import com.bibliored.util.Validacion;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import java.io.IOException;
import java.sql.SQLException;
import java.util.Map;

/**
 * Ingreso y creacion de cuenta del personal.
 *
 * GET  /login                      -> formulario de ingreso
 * GET  /login?vista=registro       -> formulario de crear cuenta
 * POST /login  accion=ingresar     -> valida correo y contrasena y crea la sesion
 * POST /login  accion=registrar    -> crea la cuenta con la contrasena cifrada
 */
@WebServlet(name = "LoginServlet", urlPatterns = {"/login"})
public class LoginServlet extends BaseServlet {

    private final UsuarioDAO usuarios = new UsuarioDAO();
    private final SucursalDAO sucursales = new SucursalDAO();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse res) throws ServletException, IOException {
        if (usuario(req) != null) {
            redirigir(req, res, "/inicio");
            return;
        }
        mostrar(req, res, valor(req, "vista").equals("registro") ? "registro" : "login");
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse res) throws ServletException, IOException {
        try {
            if (valor(req, "accion").equals("registrar")) {
                registrar(req, res);
            } else {
                ingresar(req, res);
            }
        } catch (SQLException e) {
            log("Error de base de datos en el ingreso", e);
            req.setAttribute("msgLogin", "No fue posible conectarse a la base de datos. Verifica que MySQL esté encendido.");
            mostrar(req, res, "login");
        }
    }

    private void ingresar(HttpServletRequest req, HttpServletResponse res)
            throws SQLException, ServletException, IOException {
        String correo = valor(req, "correo").toLowerCase();
        String clave = req.getParameter("password") == null ? "" : req.getParameter("password");

        String error = null;
        Usuario u = null;
        if (!Validacion.esCorreo(correo)) {
            error = "Correo inválido";
        } else if (clave.isEmpty()) {
            error = "Ingresa tu contraseña";
        } else {
            u = usuarios.autenticar(correo, clave);
            if (u == null) {
                error = "Correo o contraseña incorrectos";
            }
        }
        if (error != null) {
            req.setAttribute("msgLogin", error);
            req.setAttribute("correo", correo);
            mostrar(req, res, "login");
            return;
        }

        // Se crea una sesion nueva para evitar la fijacion de sesion
        HttpSession anterior = req.getSession(false);
        if (anterior != null) {
            anterior.invalidate();
        }
        HttpSession sesion = req.getSession(true);
        sesion.setAttribute("usuario", u);
        sesion.setAttribute("idSucursal", u.getIdSucursal()); // sucursal de trabajo inicial
        redirigir(req, res, "/inicio");
    }

    private void registrar(HttpServletRequest req, HttpServletResponse res)
            throws SQLException, ServletException, IOException {
        Usuario u = new Usuario();
        u.setIdentificacion(valor(req, "identificacion"));
        u.setNombre(valor(req, "nombre"));
        u.setCorreo(valor(req, "correo").toLowerCase());
        u.setTelefono(valor(req, "telefono"));
        u.setIdSucursal(entero(req, "idSucursal"));
        String clave = req.getParameter("password") == null ? "" : req.getParameter("password");
        String confirmacion = req.getParameter("confirmar") == null ? "" : req.getParameter("confirmar");

        Map<String, String> errores = Validacion.registroPersonal(u, clave, confirmacion);
        if (errores.isEmpty() && usuarios.existe(u.getIdentificacion(), u.getCorreo())) {
            errores.put("correo", "Ya existe una cuenta con esa identificación o correo");
        }
        if (!errores.isEmpty()) {
            req.setAttribute("nuevo", u);
            req.setAttribute("msgRegistro", Validacion.primero(errores));
            mostrar(req, res, "registro");
            return;
        }

        usuarios.registrar(u, clave);
        req.setAttribute("msgLoginOk", "Cuenta creada. Ya puedes iniciar sesión.");
        req.setAttribute("correo", u.getCorreo());
        mostrar(req, res, "login");
    }

    private void mostrar(HttpServletRequest req, HttpServletResponse res, String formulario)
            throws ServletException, IOException {
        req.setAttribute("formulario", formulario);
        try {
            req.setAttribute("sucursales", sucursales.listar(""));
        } catch (SQLException e) {
            log("No se pudieron cargar las sucursales", e);
            req.setAttribute("sucursales", java.util.Collections.emptyList());
            req.setAttribute("msgLogin", "No fue posible conectarse a la base de datos. Verifica que MySQL esté encendido.");
        }
        vista(req, res, "login/index");
    }
}
