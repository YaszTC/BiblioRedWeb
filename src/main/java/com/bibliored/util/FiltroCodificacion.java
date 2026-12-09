package com.bibliored.util;

import jakarta.servlet.Filter;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.ServletRequest;
import jakarta.servlet.ServletResponse;

import java.io.IOException;

/**
 * Hace que todas las peticiones y respuestas usen UTF-8,
 * para que las tildes y la letra n con virgulilla se guarden bien.
 * Se registra en web.xml para que se ejecute antes que el filtro de sesion.
 */
public class FiltroCodificacion implements Filter {

    @Override
    public void doFilter(ServletRequest req, ServletResponse res, FilterChain chain)
            throws IOException, ServletException {
        req.setCharacterEncoding("UTF-8");
        res.setCharacterEncoding("UTF-8");
        chain.doFilter(req, res);
    }
}
