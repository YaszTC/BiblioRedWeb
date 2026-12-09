package com.bibliored.util;

import jakarta.servlet.Filter;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.ServletRequest;
import jakarta.servlet.ServletResponse;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import java.io.IOException;

/**
 * Protege todos los modulos: si no hay una sesion iniciada, envia al login.
 * El login y los archivos de Assets (css, iconos, imagenes, js) quedan libres.
 * Se registra en web.xml, despues del filtro de codificacion.
 */
public class FiltroSesion implements Filter {

    @Override
    public void doFilter(ServletRequest req, ServletResponse res, FilterChain chain)
            throws IOException, ServletException {
        HttpServletRequest peticion = (HttpServletRequest) req;
        HttpServletResponse respuesta = (HttpServletResponse) res;

        String ruta = peticion.getRequestURI().substring(peticion.getContextPath().length());
        boolean publica = ruta.equals("/login") || ruta.startsWith("/Assets/");

        HttpSession sesion = peticion.getSession(false);
        boolean conSesion = sesion != null && sesion.getAttribute("usuario") != null;

        if (publica || conSesion) {
            chain.doFilter(req, res);
        } else {
            respuesta.sendRedirect(peticion.getContextPath() + "/login");
        }
    }
}
