<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
<c:set var="tituloPagina" value="Inicio" scope="request"/>
<c:set var="seccion" value="inicio" scope="request"/>
<c:set var="cssVista" value="principal.css" scope="request"/>
<%@ include file="/WEB-INF/vistas/plantilla/encabezado.jspf" %>
<fmt:setLocale value="es_CO"/>

<div class="vista-gestion">

  <p class="vista-titulo">Hola, <c:out value="${primerNombre}"/></p>
  <p class="vista-subtitulo">Este es el resumen de la red de bibliotecas.</p>

  <!-- TARJETAS -->
  <div class="tarjetas">
    <div class="tarjeta">
      <span>Títulos en catálogo</span>
      <strong><fmt:formatNumber value="${resumen.titulos}"/></strong>
    </div>
    <div class="tarjeta">
      <span>Unidades disponibles</span>
      <strong><fmt:formatNumber value="${resumen.unidades}"/></strong>
    </div>
    <div class="tarjeta">
      <span>Clientes</span>
      <strong><fmt:formatNumber value="${resumen.clientes}"/></strong>
    </div>
    <div class="tarjeta">
      <span>Préstamos activos</span>
      <strong><fmt:formatNumber value="${resumen.activos}"/></strong>
    </div>
    <div class="tarjeta tarjeta-mora">
      <span>Préstamos en mora</span>
      <strong><fmt:formatNumber value="${resumen.mora}"/></strong>
    </div>
  </div>

  <div class="inicio-columnas">

    <div class="inicio-bloque">
      <div class="bloque-cabecera">
        <p>Próximos vencimientos</p>
        <button class="btn-detalle" onclick="location.href='${ctx}/clientes?tab=activos'">Ver préstamos</button>
      </div>
      <div class="tabla-contenedor">
        <table id="tabla-vencer">
          <thead>
            <tr><th>Cliente</th><th>Libro</th><th>Vence</th><th>Estado</th></tr>
          </thead>
          <tbody>
            <c:forEach var="p" items="${porVencer}">
              <tr>
                <td><c:out value="${p.nombreCliente}"/></td>
                <td><c:out value="${p.tituloLibro}"/><br><span class="texto-suave"><c:out value="${p.nombreSucursal}"/></span></td>
                <td class="sin-corte"><fmt:formatDate value="${p.fechaDevolucionEstimada}" pattern="dd/MM/yyyy"/></td>
                <td>
                  <c:choose>
                    <c:when test="${p.diasRestantes < 0}"><span class="badge peligro">Mora: ${-p.diasRestantes} días</span></c:when>
                    <c:when test="${p.diasRestantes <= 3}"><span class="badge info">Vence en ${p.diasRestantes} días</span></c:when>
                    <c:otherwise><span class="badge ok">Al día</span></c:otherwise>
                  </c:choose>
                </td>
              </tr>
            </c:forEach>
            <c:if test="${empty porVencer}">
              <tr class="fila-vacia"><td colspan="4">No hay préstamos activos</td></tr>
            </c:if>
          </tbody>
        </table>
      </div>
    </div>

    <div class="inicio-bloque">
      <div class="bloque-cabecera">
        <p>Libros con pocas unidades</p>
        <button class="btn-detalle" onclick="location.href='${ctx}/inventario?tab=stock'">Ir a inventario</button>
      </div>
      <div class="tabla-contenedor">
        <table id="tabla-stock">
          <thead>
            <tr><th>Libro</th><th>Autor</th><th>Unidades</th></tr>
          </thead>
          <tbody>
            <c:forEach var="l" items="${stockBajo}">
              <tr>
                <td><c:out value="${l.titulo}"/></td>
                <td><c:out value="${l.autor}"/></td>
                <td><span class="badge ${l.unidadesDisponibles == 0 ? 'peligro' : 'bajo'}">${l.unidadesDisponibles}</span></td>
              </tr>
            </c:forEach>
            <c:if test="${empty stockBajo}">
              <tr class="fila-vacia"><td colspan="3">Todo el inventario está bien</td></tr>
            </c:if>
          </tbody>
        </table>
      </div>
    </div>

  </div>

</div>

<jsp:include page="/WEB-INF/vistas/plantilla/pie.jsp"/>
