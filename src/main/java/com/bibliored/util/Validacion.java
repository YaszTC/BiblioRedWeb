package com.bibliored.util;

import com.bibliored.modelo.Cliente;
import com.bibliored.modelo.Libro;
import com.bibliored.modelo.Proveedor;
import com.bibliored.modelo.Sucursal;
import com.bibliored.modelo.Usuario;

import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.regex.Pattern;

/**
 * Reglas de validacion de los formularios (las mismas de la version PHP de BiblioRed).
 * Cada metodo devuelve un mapa campo -> mensaje; si esta vacio, los datos son validos.
 * Los limites de longitud son los de las columnas de la base de datos.
 */
public final class Validacion {

    // Numeros, letras, puntos y guiones (cedula, pasaporte o NIT con digito de verificacion)
    private static final Pattern IDENTIFICACION = Pattern.compile("[A-Za-z0-9.-]{3,50}");
    private static final Pattern CORREO = Pattern.compile("^[\\w.+-]+@[\\w-]+(\\.[\\w-]+)+$");
    private static final Pattern TELEFONO = Pattern.compile("[\\d +()-]{7,15}");

    public static final int MIN_CONTRASENA = 6;

    private Validacion() {
    }

    /* ---------------- Reglas reutilizables ---------------- */

    public static boolean esCorreo(String valor) {
        return valor != null && CORREO.matcher(valor).matches();
    }

    private static void requerido(Map<String, String> e, String campo, String valor, String etiqueta, int max) {
        if (valor.isEmpty()) {
            e.put(campo, etiqueta + (etiqueta.startsWith("La ") ? " es obligatoria" : " es obligatorio"));
        } else {
            maximo(e, campo, valor, etiqueta, max);
        }
    }

    private static void maximo(Map<String, String> e, String campo, String valor, String etiqueta, int max) {
        if (valor.length() > max) {
            e.put(campo, etiqueta + " no puede superar " + max + " caracteres");
        }
    }

    private static void identificacion(Map<String, String> e, String campo, String valor, String etiqueta) {
        if (valor.isEmpty()) {
            e.put(campo, etiqueta + " es obligatorio");
        } else if (!IDENTIFICACION.matcher(valor).matches()) {
            e.put(campo, etiqueta + " solo puede tener números, letras, puntos y guiones");
        }
    }

    /** Correo opcional: si se escribe, debe ser valido. */
    private static void correoOpcional(Map<String, String> e, String campo, String valor) {
        if (!valor.isEmpty() && !esCorreo(valor)) {
            e.put(campo, "El correo no es válido");
        }
    }

    /** Telefono opcional: si se escribe, solo numeros, espacios y + ( ) -. */
    private static void telefonoOpcional(Map<String, String> e, String campo, String valor) {
        if (!valor.isEmpty() && !TELEFONO.matcher(valor).matches()) {
            e.put(campo, "El teléfono debe tener entre 7 y 15 números");
        }
    }

    /* ---------------- Validaciones por entidad ---------------- */

    public static Map<String, String> cliente(Cliente c) {
        Map<String, String> e = new LinkedHashMap<>();
        identificacion(e, "identificacion", c.getIdentificacion(), "El documento");
        requerido(e, "nombre", c.getNombre(), "El nombre", 200);
        correoOpcional(e, "correo", c.getCorreo());
        telefonoOpcional(e, "telefono", c.getTelefono());
        maximo(e, "direccion", c.getDireccion(), "La dirección", 100);
        return e;
    }

    public static Map<String, String> proveedor(Proveedor p) {
        Map<String, String> e = new LinkedHashMap<>();
        requerido(e, "nombre", p.getNombre(), "El nombre", 100);
        identificacion(e, "identificacion", p.getIdentificacion(), "El NIT");
        correoOpcional(e, "correo", p.getCorreo());
        telefonoOpcional(e, "telefono", p.getTelefono());
        maximo(e, "direccion", p.getDireccion(), "La dirección", 100);
        return e;
    }

    public static Map<String, String> sucursal(Sucursal s) {
        Map<String, String> e = new LinkedHashMap<>();
        requerido(e, "nombre", s.getNombre(), "El nombre", 100);
        requerido(e, "administrador", s.getAdministrador(), "El responsable", 100);
        requerido(e, "direccion", s.getDireccion(), "La dirección", 100);
        correoOpcional(e, "correo", s.getCorreo());
        telefonoOpcional(e, "telefono", s.getTelefono());
        return e;
    }

    public static Map<String, String> libro(Libro l) {
        Map<String, String> e = new LinkedHashMap<>();
        requerido(e, "titulo", l.getTitulo(), "El título", 100);
        requerido(e, "autor", l.getAutor(), "El autor", 100);
        maximo(e, "categoria", l.getCategoria(), "La categoría", 100);
        if (l.getIdProveedor() <= 0) {
            e.put("idProveedor", "Selecciona el proveedor");
        }
        if (l.getUnidadesDisponibles() < 0) {
            e.put("unidades", "Las unidades no pueden ser negativas");
        }
        if (!Arrays.asList(Libro.ESTADOS_FISICOS).contains(l.getEstadoFisico())) {
            e.put("estadoFisico", "Selecciona un estado físico válido");
        }
        return e;
    }

    /** Registro de una cuenta nueva del personal. */
    public static Map<String, String> registroPersonal(Usuario u, String clave, String confirmacion) {
        Map<String, String> e = new LinkedHashMap<>();
        identificacion(e, "identificacion", u.getIdentificacion(), "El documento");
        requerido(e, "nombre", u.getNombre(), "El nombre", 100);
        if (!esCorreo(u.getCorreo())) {
            e.put("correo", "Correo inválido");
        }
        telefonoOpcional(e, "telefono", u.getTelefono());
        if (u.getIdSucursal() <= 0) {
            e.put("idSucursal", "Selecciona la sucursal");
        }
        if (clave.length() < MIN_CONTRASENA) {
            e.put("clave", "La contraseña debe tener al menos " + MIN_CONTRASENA + " caracteres");
        } else if (!clave.equals(confirmacion)) {
            e.put("confirmacion", "Las contraseñas no coinciden");
        }
        return e;
    }

    /** Primer mensaje de error, para mostrarlo en la alerta (como en la version PHP). */
    public static String primero(Map<String, String> errores) {
        return errores.values().iterator().next();
    }
}
