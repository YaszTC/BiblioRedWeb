package com.bibliored.util;

import org.mindrot.jbcrypt.BCrypt;

/**
 * Cifrado de contrasenas con BCrypt.
 * Es el mismo algoritmo que usa password_hash() de PHP, asi que las cuentas
 * creadas desde la version PHP de BiblioRed tambien inician sesion aqui.
 */
public final class Seguridad {

    private Seguridad() {
    }

    public static String cifrar(String clave) {
        return BCrypt.hashpw(clave, BCrypt.gensalt(10));
    }

    public static boolean verificar(String clave, String hash) {
        if (hash == null || !hash.startsWith("$2")) {
            return false;
        }
        // PHP guarda el prefijo $2y$; es equivalente al $2a$ que entiende jBCrypt
        String compatible = hash.startsWith("$2y$") ? "$2a$" + hash.substring(4) : hash;
        try {
            return BCrypt.checkpw(clave, compatible);
        } catch (IllegalArgumentException e) {
            return false;
        }
    }
}
