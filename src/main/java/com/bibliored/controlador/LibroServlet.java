package com.bibliored.controlador;

import com.bibliored.dao.LibroDAO;
import com.bibliored.dao.ProveedorDAO;
import com.bibliored.modelo.Libro;
import com.bibliored.util.Validacion;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.sql.SQLException;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * Modulo de Inventario (libros).
 *
 * GET  /inventario?tab=libros|stock|nodisponibles  -> pestanas del modulo
 * GET  /inventario?accion=editar&id=N               -> abre el formulario con los datos del libro
 *
 * POST /inventario  accion=registrar | actualizar | eliminar
 * POST /inventario  accion=ajustar  (tipo=entrada|salida, cantidad) -> entrada o salida de unidades
 */
@WebServlet(name = "LibroServlet", urlPatterns = {"/inventario"})
public class LibroServlet extends BaseServlet {

    private final LibroDAO libros = new LibroDAO();
    private final ProveedorDAO proveedores = new ProveedorDAO();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse res) throws ServletException, IOException {
        try {
            if (valor(req, "accion").equals("editar")) {
                Libro libro = libros.buscarPorId(entero(req, "id"));
                if (libro == null) {
                    mensaje(req, false, "El libro no existe");
                    redirigir(req, res, "/inventario");
                    return;
                }
                req.setAttribute("libro", libro);
                req.setAttribute("modal", "libro");
            }
            mostrar(req, res, pestana(req, "libros", "stock", "nodisponibles"));
        } catch (SQLException e) {
            errorBaseDatos(req, res, e);
        }
    }

    /** Carga los libros una vez y separa las tres pestanas. */
    private void mostrar(HttpServletRequest req, HttpServletResponse res, String tab)
            throws SQLException, ServletException, IOException {
        List<Libro> lista = libros.listar("", "todos");
        req.setAttribute("tab", tab);
        req.setAttribute("libros", lista);
        req.setAttribute("stockBajo", lista.stream().filter(Libro::isStockBajo).collect(Collectors.toList()));
        req.setAttribute("noDisponibles", lista.stream().filter(l -> !l.isDisponible()).collect(Collectors.toList()));
        req.setAttribute("proveedores", proveedores.listar(""));
        req.setAttribute("categorias", libros.categorias());
        req.setAttribute("estadosFisicos", Libro.ESTADOS_FISICOS);
        if (req.getAttribute("libro") == null) {
            req.setAttribute("libro", new Libro());
        }
        vista(req, res, "inventario/index");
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
                case "ajustar":
                    ajustar(req, res);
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
        Libro l = new Libro();
        l.setIdLibro(esEdicion ? entero(req, "idLibro") : 0);
        l.setTitulo(valor(req, "titulo"));
        l.setAutor(valor(req, "autor"));
        l.setCategoria(valor(req, "categoria"));
        String unidades = valor(req, "unidades");
        l.setUnidadesDisponibles(unidades.matches("-?\\d{1,4}") ? Integer.parseInt(unidades) : -1);
        l.setEstadoFisico(valor(req, "estadoFisico"));
        l.setDisponibilidad(valor(req, "disponibilidad").equals("0") ? 0 : 1);
        l.setIdProveedor(entero(req, "idProveedor"));

        Map<String, String> errores = Validacion.libro(l);
        if (errores.isEmpty() && proveedores.buscarPorId(l.getIdProveedor()) == null) {
            errores.put("idProveedor", "Selecciona el proveedor");
        }
        if (errores.isEmpty() && libros.existe(l.getTitulo(), l.getAutor(), l.getIdLibro())) {
            errores.put("titulo", "Ese libro ya está registrado");
        }
        if (!errores.isEmpty()) {
            req.setAttribute("libro", l);
            req.setAttribute("modal", "libro");
            alertaError(req, Validacion.primero(errores));
            mostrar(req, res, "libros");
            return;
        }

        boolean ok = esEdicion ? libros.actualizar(l) : libros.registrar(l);
        mensaje(req, ok, ok ? (esEdicion ? "Libro actualizado" : "Libro registrado") : "No se pudo guardar el libro");
        redirigir(req, res, "/inventario");
    }

    private void eliminar(HttpServletRequest req, HttpServletResponse res) throws SQLException, IOException {
        int id = entero(req, "idLibro");
        if (libros.contarPrestamos(id) > 0) {
            mensaje(req, false, "No se puede eliminar: el libro tiene préstamos registrados. Puedes marcarlo como no disponible.");
        } else if (libros.eliminar(id)) {
            mensaje(req, true, "Libro eliminado");
        } else {
            mensaje(req, false, "El libro no existe");
        }
        redirigir(req, res, "/inventario");
    }

    /** Entrada: suma unidades. Salida: resta unidades sin dejar el libro en negativo. */
    private void ajustar(HttpServletRequest req, HttpServletResponse res) throws SQLException, IOException {
        int id = entero(req, "idLibro");
        String tipo = valor(req, "tipo");
        int cantidad = entero(req, "cantidad");
        String volver = "/inventario" + (valor(req, "tab").equals("stock") ? "?tab=stock" : "");

        Libro libro = libros.buscarPorId(id);
        if (libro == null) {
            mensaje(req, false, "El libro no existe");
        } else if (!tipo.equals("entrada") && !tipo.equals("salida")) {
            mensaje(req, false, "Movimiento no válido");
        } else if (cantidad <= 0) {
            mensaje(req, false, "Indica una cantidad mayor a cero");
        } else if (cantidad > 9999) {
            mensaje(req, false, "La cantidad no puede superar 9999 unidades");
        } else if (!libros.ajustarUnidades(id, tipo.equals("entrada") ? cantidad : -cantidad)) {
            mensaje(req, false, "Solo hay " + libro.getUnidadesDisponibles() + " unidades disponibles");
        } else {
            mensaje(req, true, tipo.equals("entrada") ? "Se agregaron " + cantidad + " unidades" : "Se retiraron " + cantidad + " unidades");
        }
        redirigir(req, res, volver);
    }
}
