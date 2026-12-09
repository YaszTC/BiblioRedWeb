package com.bibliored.controlador;

import com.bibliored.dao.ClienteDAO;
import com.bibliored.dao.LibroDAO;
import com.bibliored.dao.PrestamoDAO;
import com.bibliored.dao.SucursalDAO;
import com.bibliored.modelo.Cliente;
import com.bibliored.modelo.Prestamo;
import com.bibliored.util.Resultado;
import com.bibliored.util.Validacion;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.sql.SQLException;
import java.util.Map;

/**
 * Modulo de Clientes: clientes, prestamos y devoluciones.
 *
 * GET  /clientes?tab=clientes|activos|historial  -> pestanas del modulo
 * GET  /clientes?tab=activos&filtro=mora|dia     -> prestamos activos filtrados
 * GET  /clientes?accion=editar&id=N              -> abre el formulario con los datos del cliente
 * GET  /clientes?accion=detalle&id=N             -> abre el detalle del cliente y sus prestamos
 *
 * POST /clientes  accion=registrar | actualizar | eliminar
 * POST /clientes  accion=prestar     -> registra el prestamo en la sucursal elegida en el menu
 * POST /clientes  accion=devolver    -> registra la devolucion
 *
 * Despues de cada POST se redirige con GET (patron Post/Redirect/Get) para que
 * al recargar la pagina el navegador no reenvie el formulario.
 */
@WebServlet(name = "ClienteServlet", urlPatterns = {"/clientes"})
public class ClienteServlet extends BaseServlet {

    private final ClienteDAO clientes = new ClienteDAO();
    private final PrestamoDAO prestamos = new PrestamoDAO();
    private final LibroDAO libros = new LibroDAO();
    private final SucursalDAO sucursales = new SucursalDAO();

    /* ======================= GET: consultar ======================= */

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse res) throws ServletException, IOException {
        try {
            String accion = valor(req, "accion");
            if (accion.equals("editar") || accion.equals("detalle")) {
                Cliente c = clientes.buscarPorId(entero(req, "id"));
                if (c == null) {
                    mensaje(req, false, "El cliente no existe");
                    redirigir(req, res, "/clientes");
                    return;
                }
                req.setAttribute("cliente", c);
                if (accion.equals("detalle")) {
                    req.setAttribute("prestamosCliente", prestamos.listarPorCliente(c.getIdCliente()));
                    req.setAttribute("modal", "detalle");
                } else {
                    req.setAttribute("modal", "cliente");
                }
            }
            mostrar(req, res, pestana(req, "clientes", "activos", "historial"));
        } catch (SQLException e) {
            errorBaseDatos(req, res, e);
        }
    }

    /** Carga los datos de las tres pestanas y del formulario de prestamo. */
    private void mostrar(HttpServletRequest req, HttpServletResponse res, String tab)
            throws SQLException, ServletException, IOException {
        String filtro = valor(req, "filtro");
        String estado = filtro.equals("mora") ? "mora" : filtro.equals("dia") ? "aldia" : "activos";

        req.setAttribute("tab", tab);
        req.setAttribute("filtro", filtro);
        req.setAttribute("clientes", clientes.listar(""));
        req.setAttribute("activos", prestamos.listar("", estado));
        req.setAttribute("historial", prestamos.listar("", "devueltos"));
        req.setAttribute("librosPrestables", libros.listarPrestables());
        req.setAttribute("maximo", Prestamo.MAX_ACTIVOS_POR_CLIENTE);
        if (req.getAttribute("cliente") == null) {
            req.setAttribute("cliente", new Cliente());
        }
        vista(req, res, "clientes/index");
    }

    /* ======================= POST: modificar datos ======================= */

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
                case "prestar":
                    prestar(req, res);
                    break;
                case "devolver":
                    devolver(req, res);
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
        Cliente c = new Cliente();
        c.setIdCliente(esEdicion ? entero(req, "idCliente") : 0);
        c.setIdentificacion(valor(req, "identificacion"));
        c.setNombre(valor(req, "nombre"));
        c.setDireccion(valor(req, "direccion"));
        c.setCorreo(valor(req, "correo").toLowerCase());
        c.setTelefono(valor(req, "telefono"));

        Map<String, String> errores = Validacion.cliente(c);
        if (errores.isEmpty() && clientes.existeIdentificacion(c.getIdentificacion(), c.getIdCliente())) {
            errores.put("identificacion", "Ya existe un cliente con ese documento");
        }

        // Si hay errores se vuelve a abrir el formulario con lo que escribio el usuario
        if (!errores.isEmpty()) {
            req.setAttribute("cliente", c);
            req.setAttribute("modal", "cliente");
            alertaError(req, Validacion.primero(errores));
            mostrar(req, res, "clientes");
            return;
        }

        boolean ok = esEdicion ? clientes.actualizar(c) : clientes.registrar(c);
        mensaje(req, ok, ok ? (esEdicion ? "Cliente actualizado" : "Cliente registrado") : "No se pudo guardar el cliente");
        redirigir(req, res, "/clientes");
    }

    private void eliminar(HttpServletRequest req, HttpServletResponse res) throws SQLException, IOException {
        int id = entero(req, "idCliente");

        // Regla del negocio: no se elimina un cliente con historial de prestamos
        if (clientes.contarPrestamos(id) > 0) {
            mensaje(req, false, "No se puede eliminar: el cliente tiene préstamos registrados");
        } else if (clientes.eliminar(id)) {
            mensaje(req, true, "Cliente eliminado");
        } else {
            mensaje(req, false, "El cliente no existe");
        }
        redirigir(req, res, "/clientes");
    }

    private void prestar(HttpServletRequest req, HttpServletResponse res) throws SQLException, IOException {
        int idCliente = entero(req, "idCliente");
        int idLibro = entero(req, "idLibro");
        int dias = entero(req, "dias");
        int idSucursal = sucursalActual(req);

        Resultado r;
        if (idCliente <= 0 || idLibro <= 0 || clientes.buscarPorId(idCliente) == null) {
            r = Resultado.error("Selecciona el cliente y el libro");
        } else if (dias < Prestamo.MIN_DIAS || dias > Prestamo.MAX_DIAS) {
            r = Resultado.error("El plazo debe estar entre " + Prestamo.MIN_DIAS + " y " + Prestamo.MAX_DIAS + " días");
        } else if (idSucursal <= 0 || sucursales.buscarPorId(idSucursal) == null) {
            r = Resultado.error("Selecciona una sucursal en el menú");
        } else {
            r = prestamos.prestar(idCliente, idLibro, idSucursal, usuario(req).getIdUsuario(), dias);
        }
        mensaje(req, r.isOk(), r.getMensaje());
        redirigir(req, res, "/clientes?tab=activos");
    }

    private void devolver(HttpServletRequest req, HttpServletResponse res) throws SQLException, IOException {
        Resultado r = prestamos.devolver(entero(req, "idRegistro"));
        mensaje(req, r.isOk(), r.getMensaje());
        redirigir(req, res, "/clientes?tab=activos");
    }
}
