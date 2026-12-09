<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fn" uri="jakarta.tags.functions" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
<c:set var="tituloPagina" value="Sucursales" scope="request"/>
<c:set var="seccion" value="sucursales" scope="request"/>
<%@ include file="/WEB-INF/vistas/plantilla/encabezado.jspf" %>
<jsp:useBean id="sucursal" class="com.bibliored.modelo.Sucursal" scope="request"/>

<div class="vista-gestion">

  <p class="vista-titulo">Sucursales</p>

  <div class="tabs">
    <button class="btn-tab ${tab == 'sucursales' ? 'activo' : ''}" onclick="setTabs(this, 'panel-sucursales')">
      <img src="${ctx}/Assets/iconos/shop.png"> Sucursales activas
    </button>
    <button class="btn-tab ${tab == 'prestamos' ? 'activo' : ''}" onclick="setTabs(this, 'panel-prestamos')">
      <img src="${ctx}/Assets/iconos/archive.png"> Préstamos por sucursal
    </button>
    <button class="btn-tab ${tab == 'personal' ? 'activo' : ''}" onclick="setTabs(this, 'panel-personal')">
      <img src="${ctx}/Assets/iconos/person-lines-fill.png"> Personal
    </button>
  </div>

  <!-- PESTAÑA: SUCURSALES -->
  <div class="panel ${tab == 'sucursales' ? 'activo' : ''}" id="panel-sucursales">
    <div class="barra-acciones">
      <div class="buscar">
        <img src="${ctx}/Assets/iconos/search.png">
        <input type="text" placeholder="Buscar sucursal..." oninput="filtrarTabla('tabla-sucursales', this.value)">
      </div>
      <button class="btn-ingresar" onclick="nuevoRegistro('modalSucursal', 'Nueva sucursal')">+ Nueva sucursal</button>
    </div>

    <div class="tabla-contenedor">
      <table id="tabla-sucursales">
        <thead>
          <tr>
            <th>Nombre</th>
            <th>Ubicación</th>
            <th>Teléfono</th>
            <th>Responsable</th>
            <th>Personal</th>
            <th>Préstamos activos</th>
            <th>Acciones</th>
          </tr>
        </thead>
        <tbody>
          <c:forEach var="s" items="${sucursales}">
            <tr>
              <td><strong><c:out value="${s.nombre}"/></strong><br><span class="texto-suave"><c:out value="${s.correo}"/></span></td>
              <td><c:out value="${s.direccion}"/></td>
              <td class="sin-corte"><c:out value="${empty s.telefono ? '—' : s.telefono}"/></td>
              <td><c:out value="${s.administrador}"/></td>
              <td>${s.personal}</td>
              <td>${s.prestamosActivos}</td>
              <td>
                <div class="acciones">
                  <button class="btn-accion" onclick="location.href='${ctx}/sucursales?accion=editar&id=${s.idSucursal}'">Editar</button>
                  <form method="post" action="${ctx}/sucursales" style="display: contents"
                        data-confirmar="La sucursal se eliminará definitivamente." data-boton="Eliminar">
                    <input type="hidden" name="accion" value="eliminar">
                    <input type="hidden" name="idSucursal" value="${s.idSucursal}">
                    <button type="submit" class="btn-accion peligro">Eliminar</button>
                  </form>
                </div>
              </td>
            </tr>
          </c:forEach>
          <c:if test="${empty sucursales}">
            <tr class="fila-vacia"><td colspan="7">Aún no hay sucursales registradas</td></tr>
          </c:if>
        </tbody>
      </table>
    </div>
  </div>

  <!-- PESTAÑA: PRÉSTAMOS POR SUCURSAL -->
  <div class="panel ${tab == 'prestamos' ? 'activo' : ''}" id="panel-prestamos">
    <div class="barra-acciones">
      <div class="barra-izquierda">
        <%-- Filtro por GET: el servlet trae los prestamos de la sucursal elegida --%>
        <form method="get" action="${ctx}/sucursales" style="display: contents">
          <input type="hidden" name="tab" value="prestamos">
          <select class="filtro" name="sucursal" onchange="this.form.submit()" aria-label="Sucursal">
            <option value="0">Seleccione una sucursal</option>
            <c:forEach var="s" items="${sucursales}">
              <option value="${s.idSucursal}" ${s.idSucursal == idFiltro ? 'selected' : ''}><c:out value="${s.nombre}"/></option>
            </c:forEach>
          </select>
        </form>
        <div class="buscar">
          <img src="${ctx}/Assets/iconos/search.png">
          <input type="text" placeholder="Buscar préstamo..." oninput="filtrarTabla('tabla-prestamos-sucursal', this.value)">
        </div>
      </div>
    </div>

    <div class="tabla-contenedor">
      <table id="tabla-prestamos-sucursal">
        <thead>
          <tr><th>Cliente</th><th>Libro</th><th>Prestado</th><th>Devolver el</th><th>Estado</th></tr>
        </thead>
        <tbody>
          <c:choose>
            <c:when test="${idFiltro <= 0}">
              <tr class="fila-vacia"><td colspan="5">Seleccione una sucursal</td></tr>
            </c:when>
            <c:when test="${empty prestamosSucursal}">
              <tr class="fila-vacia"><td colspan="5">Esta sucursal no tiene préstamos</td></tr>
            </c:when>
            <c:otherwise>
              <c:forEach var="p" items="${prestamosSucursal}">
                <tr>
                  <td><c:out value="${p.nombreCliente}"/></td>
                  <td><c:out value="${p.tituloLibro}"/></td>
                  <td class="sin-corte"><fmt:formatDate value="${p.fechaPrestamo}" pattern="dd/MM/yyyy"/></td>
                  <td class="sin-corte"><fmt:formatDate value="${p.fechaDevolucionEstimada}" pattern="dd/MM/yyyy"/></td>
                  <td>
                    <c:choose>
                      <c:when test="${not p.activo}"><span class="badge neutro">Devuelto</span></c:when>
                      <c:when test="${p.enMora}"><span class="badge peligro">En mora · ${p.diasMora} días</span></c:when>
                      <c:otherwise><span class="badge ok">Al día</span></c:otherwise>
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

  <!-- PESTAÑA: PERSONAL -->
  <div class="panel ${tab == 'personal' ? 'activo' : ''}" id="panel-personal">
    <div class="barra-acciones">
      <div class="barra-izquierda">
        <form method="get" action="${ctx}/sucursales" style="display: contents">
          <input type="hidden" name="tab" value="personal">
          <select class="filtro" name="sucursal" onchange="this.form.submit()" aria-label="Sucursal">
            <option value="0">Seleccione una sucursal</option>
            <c:forEach var="s" items="${sucursales}">
              <option value="${s.idSucursal}" ${s.idSucursal == idFiltro ? 'selected' : ''}><c:out value="${s.nombre}"/></option>
            </c:forEach>
          </select>
        </form>
      </div>
    </div>

    <div class="tabla-contenedor">
      <table id="tabla-personal">
        <thead>
          <tr><th>Nombre</th><th>Identificación</th><th>Correo</th><th>Teléfono</th><th>Rol</th></tr>
        </thead>
        <tbody>
          <c:choose>
            <c:when test="${idFiltro <= 0}">
              <tr class="fila-vacia"><td colspan="5">Seleccione una sucursal</td></tr>
            </c:when>
            <c:when test="${empty personal}">
              <tr class="fila-vacia"><td colspan="5">Esta sucursal no tiene personal registrado</td></tr>
            </c:when>
            <c:otherwise>
              <c:forEach var="u" items="${personal}">
                <tr>
                  <td><strong><c:out value="${u.nombre}"/></strong></td>
                  <td><c:out value="${u.identificacion}"/></td>
                  <td><c:out value="${empty u.correo ? '—' : u.correo}"/></td>
                  <td class="sin-corte"><c:out value="${empty u.telefono ? '—' : u.telefono}"/></td>
                  <td><span class="badge neutro"><c:out value="${u.rol}"/></span></td>
                </tr>
              </c:forEach>
            </c:otherwise>
          </c:choose>
        </tbody>
      </table>
    </div>
  </div>

</div>

<!-- MODAL: REGISTRAR / EDITAR SUCURSAL (formulario POST) -->
<div class="modal ${modal == 'sucursal' ? 'abierto' : ''}" id="modalSucursal">
  <div class="modal-caja">
    <p class="modal-titulo">${sucursal.idSucursal > 0 ? 'Editar sucursal' : 'Nueva sucursal'}</p>
    <form method="post" action="${ctx}/sucursales" class="formulario">
      <input type="hidden" name="accion" value="${sucursal.idSucursal > 0 ? 'actualizar' : 'registrar'}">
      <input type="hidden" name="idSucursal" data-id value="<jsp:getProperty name="sucursal" property="idSucursal"/>">
      <div class="campo completo">
        <label>Nombre *</label>
        <input type="text" name="nombre" maxlength="100" value="${fn:escapeXml(sucursal.nombre)}" required>
      </div>
      <div class="campo">
        <label>Responsable *</label>
        <input type="text" name="administrador" maxlength="100" value="${fn:escapeXml(sucursal.administrador)}" required>
      </div>
      <div class="campo">
        <label>Teléfono</label>
        <input type="text" name="telefono" maxlength="15" value="${fn:escapeXml(sucursal.telefono)}">
      </div>
      <div class="campo">
        <label>Dirección *</label>
        <input type="text" name="direccion" maxlength="100" value="${fn:escapeXml(sucursal.direccion)}" required>
      </div>
      <div class="campo">
        <label>Correo</label>
        <input type="email" name="correo" maxlength="100" value="${fn:escapeXml(sucursal.correo)}">
      </div>
      <div class="modal-botones completo">
        <button type="button" class="btn-secundario" onclick="cerrarModal('modalSucursal')">Cancelar</button>
        <button type="submit" class="btn-ingresar">Guardar</button>
      </div>
    </form>
  </div>
</div>

<jsp:include page="/WEB-INF/vistas/plantilla/pie.jsp"/>
