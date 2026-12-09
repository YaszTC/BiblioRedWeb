package com.bibliored.util;

/** Respuesta de una operacion del negocio: si salio bien y el mensaje para el usuario. */
public class Resultado {

    private final boolean ok;
    private final String mensaje;

    private Resultado(boolean ok, String mensaje) {
        this.ok = ok;
        this.mensaje = mensaje;
    }

    public static Resultado ok(String mensaje) {
        return new Resultado(true, mensaje);
    }

    public static Resultado error(String mensaje) {
        return new Resultado(false, mensaje);
    }

    public boolean isOk() { return ok; }
    public String getMensaje() { return mensaje; }
}
