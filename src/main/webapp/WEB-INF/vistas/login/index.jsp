<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fn" uri="jakarta.tags.functions" %>
<c:set var="ctx" value="${pageContext.request.contextPath}"/>
<!doctype html>
<html lang="es">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <title>BiblioRed — Ingreso</title>
    <link href="https://fonts.googleapis.com/css2?family=Poppins:wght@400;500;600;700&display=swap" rel="stylesheet">
    <link rel="stylesheet" href="${ctx}/Assets/css/login.css">
    <style>
        /* Ajustes de esta vista: los campos ocupan todo el ancho y el registro va en dos columnas */
        .campo-icono input, .campo-icono select { flex: 1; width: 100%; height: 100%; font-size: 14px; min-width: 0; }
        .fila-doble > .login-campo { min-width: 0; }
        .campo-icono select { background: transparent; color: white; border: none; outline: none; font-family: Poppins, sans-serif; }
        .campo-icono select option { color: #0d1e3a; }
        .fila-doble { display: grid; grid-template-columns: 1fr 1fr; gap: 12px; }
        .login-footer-text a { color: #01fcd8; text-decoration: none; font-weight: 600; cursor: pointer; }
        .alerta.ok { background: #01fcd822; border-color: #01fcd855; color: #01fcd8; }
        .alerta.visible { display: block; }
    </style>
</head>
<body>

    <div class="login-header">
        <img src="${ctx}/Assets/img/LogoTexto.png" alt="BiblioRed">
    </div>

    <div class="login-contenedor">

        <div class="login-izquierda">
            <h1>Bienvenido a BiblioRed</h1>
            <p>Consulta el catálogo, registra préstamos y devoluciones y lleva el control de clientes, sucursales y proveedores de la red de bibliotecas.</p>
            <div class="login-puntos">
                <span class="punto ${formulario == 'login' ? 'activo' : ''}"></span>
                <span class="punto ${formulario == 'registro' ? 'activo' : ''}"></span>
                <span class="punto"></span>
            </div>
        </div>

        <div class="login-card">

            <%-- INICIAR SESIÓN: formulario POST al LoginServlet --%>
            <form id="form-login" method="post" action="${ctx}/login" style="display: ${formulario == 'login' ? 'block' : 'none'}">
                <input type="hidden" name="accion" value="ingresar">
                <h2>Iniciar sesión</h2>
                <p class="login-subtitulo">Ingresa con tu correo y contraseña</p>

                <c:choose>
                    <c:when test="${not empty msgLogin}"><div class="alerta error visible"><c:out value="${msgLogin}"/></div></c:when>
                    <c:when test="${not empty msgLoginOk}"><div class="alerta ok visible"><c:out value="${msgLoginOk}"/></div></c:when>
                </c:choose>

                <div class="login-campo">
                    <label>Correo</label>
                    <div class="campo-icono">
                        <input type="email" name="correo" placeholder="nombre@bibliored.com" value="${fn:escapeXml(correo)}" required>
                    </div>
                </div>
                <div class="login-campo">
                    <label>Contraseña</label>
                    <div class="campo-icono">
                        <input type="password" name="password" placeholder="Tu contraseña" required>
                    </div>
                </div>

                <button type="submit" class="btn-acceder">Ingresar</button>
                <p class="login-footer-text">¿No tienes cuenta? <a href="${ctx}/login?vista=registro">Crear cuenta</a></p>
            </form>

            <%-- CREAR CUENTA: formulario POST al LoginServlet --%>
            <form id="form-registro" method="post" action="${ctx}/login" style="display: ${formulario == 'registro' ? 'block' : 'none'}">
                <input type="hidden" name="accion" value="registrar">
                <h2>Crear cuenta</h2>
                <p class="login-subtitulo">Cuenta para el personal de la biblioteca</p>

                <c:if test="${not empty msgRegistro}">
                    <div class="alerta error visible"><c:out value="${msgRegistro}"/></div>
                </c:if>

                <div class="fila-doble">
                    <div class="login-campo">
                        <label>Identificación</label>
                        <div class="campo-icono"><input type="text" name="identificacion" maxlength="50" value="${fn:escapeXml(nuevo.identificacion)}" required></div>
                    </div>
                    <div class="login-campo">
                        <label>Teléfono</label>
                        <div class="campo-icono"><input type="text" name="telefono" maxlength="15" value="${fn:escapeXml(nuevo.telefono)}"></div>
                    </div>
                </div>
                <div class="login-campo">
                    <label>Nombre completo</label>
                    <div class="campo-icono"><input type="text" name="nombre" maxlength="100" value="${fn:escapeXml(nuevo.nombre)}" required></div>
                </div>
                <div class="login-campo">
                    <label>Correo</label>
                    <div class="campo-icono"><input type="email" name="correo" maxlength="100" value="${fn:escapeXml(nuevo.correo)}" required></div>
                </div>
                <div class="login-campo">
                    <label>Sucursal</label>
                    <div class="campo-icono">
                        <select name="idSucursal" required>
                            <option value="">Seleccione...</option>
                            <c:forEach var="s" items="${sucursales}">
                                <option value="${s.idSucursal}" ${s.idSucursal == nuevo.idSucursal ? 'selected' : ''}><c:out value="${s.nombre}"/></option>
                            </c:forEach>
                        </select>
                    </div>
                </div>
                <div class="fila-doble">
                    <div class="login-campo">
                        <label>Contraseña</label>
                        <div class="campo-icono"><input type="password" name="password" minlength="6" required></div>
                    </div>
                    <div class="login-campo">
                        <label>Confirmar</label>
                        <div class="campo-icono"><input type="password" name="confirmar" minlength="6" required></div>
                    </div>
                </div>

                <button type="submit" class="btn-acceder">Crear cuenta</button>
                <p class="login-footer-text">¿Ya tienes cuenta? <a href="${ctx}/login">Iniciar sesión</a></p>
            </form>

        </div>

    </div>

</body>
</html>
