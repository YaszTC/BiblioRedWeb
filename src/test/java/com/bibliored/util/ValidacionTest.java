package com.bibliored.util;

import com.bibliored.modelo.Cliente;
import com.bibliored.modelo.Libro;
import com.bibliored.modelo.Proveedor;
import com.bibliored.modelo.Sucursal;
import com.bibliored.modelo.Usuario;
import org.junit.jupiter.api.Test;

import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ValidacionTest {

    private Cliente clienteValido() {
        return new Cliente(0, "1012345678", "Laura Méndez", "Cra 7 # 45-10", "laura@correo.com", "3104567890");
    }

    @Test
    void clienteCompletoNoTieneErrores() {
        assertTrue(Validacion.cliente(clienteValido()).isEmpty());
    }

    @Test
    void clienteSoloNecesitaDocumentoYNombre() {
        Cliente c = new Cliente(0, "1012345678", "Laura Méndez", null, null, null);
        assertTrue(Validacion.cliente(c).isEmpty());

        Map<String, String> errores = Validacion.cliente(new Cliente());
        assertEquals(2, errores.size());
        assertTrue(errores.containsKey("identificacion"));
        assertTrue(errores.containsKey("nombre"));
    }

    @Test
    void documentoConEspaciosOSimbolosNoEsValido() {
        Cliente c = clienteValido();
        c.setIdentificacion("10 123 <45>");
        assertTrue(Validacion.cliente(c).containsKey("identificacion"));
    }

    @Test
    void correoEscritoDebeSerValido() {
        Cliente c = clienteValido();
        c.setCorreo("laura@correo");
        assertEquals("El correo no es válido", Validacion.cliente(c).get("correo"));
    }

    @Test
    void telefonoConLetrasNoEsValido() {
        Cliente c = clienteValido();
        c.setTelefono("310-ABC");
        assertTrue(Validacion.cliente(c).containsKey("telefono"));
    }

    @Test
    void proveedorSoloNecesitaNombreYNit() {
        Proveedor p = new Proveedor();
        p.setNombre("Editorial Planeta");
        p.setIdentificacion("860001022-7");
        assertTrue(Validacion.proveedor(p).isEmpty());

        Map<String, String> errores = Validacion.proveedor(new Proveedor());
        assertEquals(2, errores.size());
    }

    @Test
    void sucursalNecesitaNombreResponsableYDireccion() {
        Map<String, String> errores = Validacion.sucursal(new Sucursal());
        assertEquals(3, errores.size());
        assertEquals("La dirección es obligatoria", errores.get("direccion"));
    }

    @Test
    void libroConUnidadesNegativasYSinProveedor() {
        Libro l = new Libro();
        l.setTitulo("María");
        l.setAutor("Jorge Isaacs");
        l.setUnidadesDisponibles(-1);
        Map<String, String> errores = Validacion.libro(l);
        assertTrue(errores.containsKey("unidades"));
        assertTrue(errores.containsKey("idProveedor"));
    }

    @Test
    void libroConEstadoFisicoInventadoNoEsValido() {
        Libro l = new Libro();
        l.setEstadoFisico("Excelente");
        assertTrue(Validacion.libro(l).containsKey("estadoFisico"));
    }

    @Test
    void registroConContrasenasDistintasOCortas() {
        Usuario u = new Usuario();
        u.setIdentificacion("1000000003");
        u.setNombre("Sandra Morales");
        u.setCorreo("sandra@bibliored.com");
        u.setIdSucursal(1);
        assertTrue(Validacion.registroPersonal(u, "secreta1", "secreta1").isEmpty());
        assertEquals("Las contraseñas no coinciden", Validacion.registroPersonal(u, "secreta1", "otra").get("confirmacion"));
        assertTrue(Validacion.registroPersonal(u, "corta", "corta").containsKey("clave"));
    }
}
