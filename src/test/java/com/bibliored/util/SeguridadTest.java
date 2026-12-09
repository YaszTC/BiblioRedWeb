package com.bibliored.util;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class SeguridadTest {

    // Hash generado por password_hash('admin123') en la version PHP de BiblioRed
    private static final String HASH_PHP = "$2y$10$SNmlFb5zjLCyYjyrHmyW2e6Bbj2VwcRxBlqo0mlcfdB6k4rzdWQHW";

    @Test
    void verificaContrasenaCifradaPorPhp() {
        assertTrue(Seguridad.verificar("admin123", HASH_PHP));
        assertFalse(Seguridad.verificar("otraClave", HASH_PHP));
    }

    @Test
    void cifraYVerificaUnaContrasenaNueva() {
        String hash = Seguridad.cifrar("biblioteca2026");
        assertTrue(hash.startsWith("$2a$"));
        assertTrue(Seguridad.verificar("biblioteca2026", hash));
        assertFalse(Seguridad.verificar("biblioteca2025", hash));
    }

    @Test
    void hashInvalidoNoPermiteIngresar() {
        assertFalse(Seguridad.verificar("admin123", "admin123"));
        assertFalse(Seguridad.verificar("admin123", null));
    }
}
