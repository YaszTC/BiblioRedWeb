<%-- Pagina de inicio de la aplicacion: envia al modulo de inicio (o al login si no hay sesion) --%>
<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%
    // Scriptlet JSP
    response.sendRedirect(request.getContextPath() + "/inicio");
%>
