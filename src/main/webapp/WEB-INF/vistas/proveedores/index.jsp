<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fn" uri="jakarta.tags.functions" %>
<c:set var="tituloPagina" value="Proveedores" scope="request"/>
<c:set var="seccion" value="proveedores" scope="request"/>
<%@ include file="/WEB-INF/vistas/plantilla/encabezado.jspf" %>
<jsp:useBean id="proveedor" class="com.bibliored.modelo.Proveedor" scope="request"/>

<div class="vista-gestion">

  <p class="vista-titulo">Proveedores</p>

  <div class="tabs">
    <button class="btn-tab ${tab == 'proveedores' ? 'activo' : ''}" onclick="setTabs(this, 'panel-proveedores')">
      <img src="${ctx}/Assets/iconos/bag-check.png"> Proveedores
    </button>
    <button class="btn-tab ${tab == 'libros' ? 'activo' : ''}" onclick="setTabs(this, 'panel-libros')">
      <img src="${ctx}/Assets/iconos/archive.png"> Libros por proveedor
    </button>
  </div>

  <!-- PESTAÑA: PROVEEDORES -->
  <div class="panel ${tab == 'proveedores' ? 'activo' : ''}" id="panel-proveedores">
    <div class="barra-acciones">
      <div class="buscar">
        <img src="${ctx}/Assets/iconos/search.png">
        <input type="text" placeholder="Buscar proveedor..." oninput="filtrarTabla('tabla-proveedores', this.value)">
      </div>
      <button class="btn-ingresar" onclick="nuevoRegistro('modalProveedor', 'Nuevo proveedor')">+ Nuevo proveedor</button>
    </div>

    <div class="tabla-contenedor">
      <table id="tabla-proveedores">
        <thead>
          <tr>
            <th>Nombre</th>
            <th>NIT</th>
            <th>Teléfono</th>
            <th>Dirección</th>
            <th>Libros</th>
            <th>Acciones</th>
          </tr>
        </thead>
        <tbody>
          <c:forEach var="p" items="${proveedores}">
            <tr>
              <td><strong><c:out value="${p.nombre}"/></strong><br><span class="texto-suave"><c:out value="${p.correo}"/></span></td>
              <td><c:out value="${p.identificacion}"/></td>
              <td class="sin-corte"><c:out value="${empty p.telefono ? '—' : p.telefono}"/></td>
              <td><c:out value="${empty p.direccion ? '—' : p.direccion}"/></td>
              <td>${p.libros}</td>
              <td>
                <div class="acciones">
                  <%-- Detallar abre la pestana de libros con este proveedor (GET) --%>
                  <button class="btn-detalle" onclick="location.href='${ctx}/proveedores?tab=libros&proveedor=${p.idProveedor}'">Detallar</button>
                  <button class="btn-accion" onclick="location.href='${ctx}/proveedores?accion=editar&id=${p.idProveedor}'">Editar</button>
                  <form method="post" action="${ctx}/proveedores" style="display: contents"
                        data-confirmar="El proveedor se eliminará definitivamente." data-boton="Eliminar">
                    <input type="hidden" name="accion" value="eliminar">
                    <input type="hidden" name="idProveedor" value="${p.idProveedor}">
                    <button type="submit" class="btn-accion peligro">Eliminar</button>
                  </form>
                </div>
              </td>
            </tr>
          </c:forEach>
          <c:if test="${empty proveedores}">
            <tr class="fila-vacia"><td colspan="6">Aún no hay proveedores registrados</td></tr>
          </c:if>
        </tbody>
      </table>
    </div>
  </div>

  <!-- PESTAÑA: LIBROS POR PROVEEDOR -->
  <div class="panel ${tab == 'libros' ? 'activo' : ''}" id="panel-libros">
    <div class="barra-acciones">
      <div class="barra-izquierda">
        <%-- Filtro por GET --%>
        <form method="get" action="${ctx}/proveedores" style="display: contents">
          <input type="hidden" name="tab" value="libros">
          <select class="filtro" name="proveedor" onchange="this.form.submit()" aria-label="Proveedor">
            <option value="0">Seleccione un proveedor</option>
            <c:forEach var="p" items="${proveedores}">
              <option value="${p.idProveedor}" ${p.idProveedor == idProveedor ? 'selected' : ''}><c:out value="${p.nombre}"/></option>
            </c:forEach>
          </select>
        </form>
      </div>
    </div>

    <div class="tabla-contenedor">
      <table id="tabla-libros-proveedor">
        <thead>
          <tr><th>Título</th><th>Autor</th><th>Categoría</th><th>Unidades</th><th>Estado</th></tr>
        </thead>
        <tbody>
          <c:choose>
            <c:when test="${idProveedor <= 0}">
              <tr class="fila-vacia"><td colspan="5">Seleccione un proveedor</td></tr>
            </c:when>
            <c:when test="${empty librosProveedor}">
              <tr class="fila-vacia"><td colspan="5">Este proveedor no tiene libros registrados</td></tr>
            </c:when>
            <c:otherwise>
              <c:forEach var="l" items="${librosProveedor}">
                <tr>
                  <td><c:out value="${l.titulo}"/></td>
                  <td><c:out value="${l.autor}"/></td>
                  <td><c:out value="${empty l.categoria ? '—' : l.categoria}"/></td>
                  <td>${l.unidadesDisponibles}</td>
                  <td>
                    <c:choose>
                      <c:when test="${l.disponible}"><span class="badge ok">Disponible</span></c:when>
                      <c:otherwise><span class="badge bajo">No disponible</span></c:otherwise>
                    </c:choose>
                  </td>
                </tr>
              </c:forEach>
            </c:otherwise>
          </c:choose>
        </tbody>
      </table>
    </div>
  </div>

</div>

<!-- MODAL: REGISTRAR / EDITAR PROVEEDOR (formulario POST) -->
<div class="modal ${modal == 'proveedor' ? 'abierto' : ''}" id="modalProveedor">
  <div class="modal-caja">
    <p class="modal-titulo">${proveedor.idProveedor > 0 ? 'Editar proveedor' : 'Nuevo proveedor'}</p>
    <form method="post" action="${ctx}/proveedores" class="formulario">
      <input type="hidden" name="accion" value="${proveedor.idProveedor > 0 ? 'actualizar' : 'registrar'}">
      <input type="hidden" name="idProveedor" data-id value="<jsp:getProperty name="proveedor" property="idProveedor"/>">
      <div class="campo completo">
        <label>Nombre de la empresa *</label>
        <input type="text" name="nombre" maxlength="100" value="${fn:escapeXml(proveedor.nombre)}" required>
      </div>
      <div class="campo">
        <label>NIT / Identificación *</label>
        <input type="text" name="identificacion" maxlength="50" value="${fn:escapeXml(proveedor.identificacion)}" required>
      </div>
      <div class="campo">
        <label>Teléfono</label>
        <input type="text" name="telefono" maxlength="15" value="${fn:escapeXml(proveedor.telefono)}">
      </div>
      <div class="campo">
        <label>Correo</label>
        <input type="email" name="correo" maxlength="100" value="${fn:escapeXml(proveedor.correo)}">
      </div>
      <div class="campo">
        <label>Dirección</label>
        <input type="text" name="direccion" maxlength="100" value="${fn:escapeXml(proveedor.direccion)}">
      </div>
      <div class="modal-botones completo">
        <button type="button" class="btn-secundario" onclick="cerrarModal('modalProveedor')">Cancelar</button>
        <button type="submit" class="btn-ingresar">Guardar</button>
      </div>
    </form>
  </div>
</div>

<jsp:include page="/WEB-INF/vistas/plantilla/pie.jsp"/>
