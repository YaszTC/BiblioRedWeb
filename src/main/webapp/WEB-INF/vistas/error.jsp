<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:set var="tituloPagina" value="Aviso" scope="request"/>
<%@ include file="/WEB-INF/vistas/plantilla/encabezado.jspf" %>

<div class="vista-gestion">
  <p class="vista-titulo">Algo no salió como esperábamos</p>
  <p class="vista-subtitulo">
    <c:choose>
      <c:when test="${not empty errorBD}"><c:out value="${errorBD}"/></c:when>
      <c:otherwise>La página que buscas no existe.</c:otherwise>
    </c:choose>
  </p>
  <button class="btn-ingresar" onclick="location.href='${ctx}/inicio'">Ir al inicio</button>
</div>

<jsp:include page="/WEB-INF/vistas/plantilla/pie.jsp"/>
