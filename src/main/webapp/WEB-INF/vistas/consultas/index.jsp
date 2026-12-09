<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fn" uri="jakarta.tags.functions" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
<c:set var="tituloPagina" value="Consultas" scope="request"/>
<c:set var="seccion" value="consultas" scope="request"/>
<%@ include file="/WEB-INF/vistas/plantilla/encabezado.jspf" %>
<fmt:setLocale value="es_CO"/>

<div class="vista-gestion">

  <p class="vista-titulo">Consultas</p>

  <div class="tabs">
    <button class="btn-tab ${tab == 'libros' ? 'activo' : ''}" onclick="setTabs(this, 'panel-libros')">
      <img src="${ctx}/Assets/iconos/archive.png"> Consulta de libros
    </button>
    <button class="btn-tab ${tab == 'prestamos' ? 'activo' : ''}" onclick="setTabs(this, 'panel-prestamos')">
      <img src="${ctx}/Assets/iconos/bag-check.png"> Préstamos y devoluciones
    </button>
    <button class="btn-tab ${tab == 'mora' ? 'activo' : ''}" onclick="setTabs(this, 'panel-mora')">
      <img src="${ctx}/Assets/iconos/shop.png"> Préstamos en mora
    </button>
    <button class="btn-tab ${tab == 'clientes' ? 'activo' : ''}" onclick="setTabs(this, 'panel-clientes')">
      <img src="${ctx}/Assets/iconos/person-lines-fill.png"> Consulta de clientes
    </button>
    <button class="btn-tab ${tab == 'proveedores' ? 'activo' : ''}" onclick="setTabs(this, 'panel-proveedores')">
      <img src="${ctx}/Assets/iconos/search.png"> Consulta de proveedores
    </button>
  </div>

  <!-- CONSULTA DE LIBROS -->
  <div class="panel ${tab == 'libros' ? 'activo' : ''}" id="panel-libros">
    <div class="barra-acciones">
      <div class="barra-izquierda">
        <div class="buscar">
          <img src="${ctx}/Assets/iconos/search.png">
          <input type="text" placeholder="Buscar libro..." oninput="filtrarTabla('tabla-consultas', this.value)">
        </div>
        <%-- Filtro de categoria por GET --%>
        <form method="get" action="${ctx}/consultas" style="display: contents">
          <input type="hidden" name="tab" value="libros">
          <select class="filtro" name="categoria" onchange="this.form.submit()" aria-label="Categoría">
            <option value="">Todas las categorías</option>
            <c:forEach var="cat" items="${categorias}">
              <option value="${fn:escapeXml(cat)}" ${cat == categoria ? 'selected' : ''}><c:out value="${cat}"/></option>
            </c:forEach>
          </select>
        </form>
      </div>
    </div>

    <div class="tabla-contenedor">
      <table id="tabla-consultas">
        <thead>
          <tr>
            <th>Título</th>
            <th>Autor</th>
            <th>Categoría</th>
            <th>Disponibilidad</th>
            <th>Unidades</th>
            <th>Estado</th>
          </tr>
        </thead>
        <tbody>
          <c:forEach var="l" items="${libros}">
            <tr>
              <td><c:out value="${l.titulo}"/></td>
              <td><c:out value="${l.autor}"/></td>
              <td><c:out value="${empty l.categoria ? '—' : l.categoria}"/></td>
              <td>
                <c:choose>
                  <c:when test="${not l.disponible}">No disponible</c:when>
                  <c:when test="${l.unidadesDisponibles > 0}">Disponible</c:when>
                  <c:when test="${l.enMora > 0}"><span class="texto-rojo">En préstamo (En mora)</span></c:when>
                  <c:when test="${l.prestados > 0}">En préstamo</c:when>
                  <c:otherwise>Agotado</c:otherwise>
                </c:choose>
              </td>
              <td>${l.unidadesDisponibles}</td>
              <td>
                <c:choose>
                  <c:when test="${l.estadoFisico != 'Bueno'}"><span class="badge bajo"><c:out value="${l.estadoFisico}"/></span></c:when>
                  <c:otherwise>
                    <%-- c:url arma el enlace GET y codifica los parametros --%>
                    <c:url var="urlDetalle" value="/consultas">
                      <c:param name="accion" value="detalle"/>
                      <c:param name="id" value="${l.idLibro}"/>
                      <c:param name="categoria" value="${categoria}"/>
                    </c:url>
                    <button class="btn-detalle" onclick="location.href='${fn:escapeXml(urlDetalle)}'">Detallar</button>
                  </c:otherwise>
                </c:choose>
              </td>
            </tr>
          </c:forEach>
          <c:if test="${empty libros}">
            <tr class="fila-vacia"><td colspan="6">No hay libros para mostrar</td></tr>
          </c:if>
        </tbody>
      </table>
    </div>
  </div>

  <!-- PRÉSTAMOS Y DEVOLUCIONES -->
  <div class="panel ${tab == 'prestamos' ? 'activo' : ''}" id="panel-prestamos">
    <div class="barra-acciones">
      <div class="buscar">
        <img src="${ctx}/Assets/iconos/search.png">
        <input type="text" placeholder="Buscar préstamo..." oninput="filtrarTabla('tabla-prestamos', this.value)">
      </div>
    </div>
    <div class="tabla-contenedor">
      <table id="tabla-prestamos">
        <thead>
          <tr><th>Cliente</th><th>Libro</th><th>Sucursal</th><th>Prestado</th><th>Devolver el</th><th>Devuelto</th><th>Estado</th></tr>
        </thead>
        <tbody>
          <c:forEach var="p" items="${prestamos}">
            <tr>
              <td><c:out value="${p.nombreCliente}"/></td>
              <td><c:out value="${p.tituloLibro}"/></td>
              <td><c:out value="${p.nombreSucursal}"/></td>
              <td class="sin-corte"><fmt:formatDate value="${p.fechaPrestamo}" pattern="dd/MM/yyyy"/></td>
              <td class="sin-corte"><fmt:formatDate value="${p.fechaDevolucionEstimada}" pattern="dd/MM/yyyy"/></td>
              <td class="sin-corte">
                <c:choose>
                  <c:when test="${empty p.fechaDevolucion}">—</c:when>
                  <c:otherwise><fmt:formatDate value="${p.fechaDevolucion}" pattern="dd/MM/yyyy"/></c:otherwise>
                </c:choose>
              </td>
              <td>
                <c:choose>
                  <c:when test="${not p.activo}"><span class="badge neutro">Devuelto</span></c:when>
                  <c:when test="${p.enMora}"><span class="badge peligro">En mora · ${p.diasMora} días</span></c:when>
                  <c:otherwise><span class="badge ok">Al día</span></c:otherwise>
                </c:choose>
              </td>
            </tr>
          </c:forEach>
          <c:if test="${empty prestamos}">
            <tr class="fila-vacia"><td colspan="7">No hay registros para mostrar</td></tr>
          </c:if>
        </tbody>
      </table>
    </div>
  </div>

  <!-- PRÉSTAMOS EN MORA -->
  <div class="panel ${tab == 'mora' ? 'activo' : ''}" id="panel-mora">
    <div class="tabla-contenedor">
      <table id="tabla-mora">
        <thead>
          <tr><th>Cliente</th><th>Teléfono</th><th>Libro</th><th>Sucursal</th><th>Debía devolver</th><th>Días de mora</th></tr>
        </thead>
        <tbody>
          <c:forEach var="p" items="${mora}">
            <tr>
              <td><strong><c:out value="${p.nombreCliente}"/></strong></td>
              <td class="sin-corte"><c:out value="${empty p.telefonoCliente ? '—' : p.telefonoCliente}"/></td>
              <td><c:out value="${p.tituloLibro}"/></td>
              <td><c:out value="${p.nombreSucursal}"/></td>
              <td class="sin-corte texto-rojo"><fmt:formatDate value="${p.fechaDevolucionEstimada}" pattern="dd/MM/yyyy"/></td>
              <td><span class="badge peligro">${p.diasMora} días</span></td>
            </tr>
          </c:forEach>
          <c:if test="${empty mora}">
            <tr class="fila-vacia"><td colspan="6">No hay préstamos en mora</td></tr>
          </c:if>
        </tbody>
      </table>
    </div>
  </div>

  <!-- CONSULTA DE CLIENTES -->
  <div class="panel ${tab == 'clientes' ? 'activo' : ''}" id="panel-clientes">
    <div class="barra-acciones">
      <div class="buscar">
        <img src="${ctx}/Assets/iconos/search.png">
        <input type="text" placeholder="Buscar cliente..." oninput="filtrarTabla('tabla-cons-clientes', this.value)">
      </div>
    </div>
    <div class="tabla-contenedor">
      <table id="tabla-cons-clientes">
        <thead>
          <tr><th>Nombre</th><th>Documento</th><th>Teléfono</th><th>Préstamos totales</th><th>Activos</th><th>Estado</th></tr>
        </thead>
        <tbody>
          <c:forEach var="cli" items="${clientes}">
            <tr>
              <td><c:out value="${cli.nombre}"/></td>
              <td><c:out value="${cli.identificacion}"/></td>
              <td class="sin-corte"><c:out value="${empty cli.telefono ? '—' : cli.telefono}"/></td>
              <td>${cli.prestamosTotales}</td>
              <td>${cli.prestamosActivos}</td>
              <td>
                <c:choose>
                  <c:when test="${cli.enMora}"><span class="badge peligro">En mora</span></c:when>
                  <c:otherwise><span class="badge ok">Al día</span></c:otherwise>
                </c:choose>
              </td>
            </tr>
          </c:forEach>
          <c:if test="${empty clientes}">
            <tr class="fila-vacia"><td colspan="6">No hay registros para mostrar</td></tr>
          </c:if>
        </tbody>
      </table>
    </div>
  </div>

  <!-- CONSULTA DE PROVEEDORES -->
  <div class="panel ${tab == 'proveedores' ? 'activo' : ''}" id="panel-proveedores">
    <div class="barra-acciones">
      <div class="buscar">
        <img src="${ctx}/Assets/iconos/search.png">
        <input type="text" placeholder="Buscar proveedor..." oninput="filtrarTabla('tabla-cons-proveedores', this.value)">
      </div>
    </div>
    <div class="tabla-contenedor">
      <table id="tabla-cons-proveedores">
        <thead>
          <tr><th>Nombre</th><th>NIT</th><th>Teléfono</th><th>Correo</th><th>Libros</th><th>Unidades</th></tr>
        </thead>
        <tbody>
          <c:forEach var="p" items="${proveedores}">
            <tr>
              <td><c:out value="${p.nombre}"/></td>
              <td><c:out value="${p.identificacion}"/></td>
              <td class="sin-corte"><c:out value="${empty p.telefono ? '—' : p.telefono}"/></td>
              <td><c:out value="${empty p.correo ? '—' : p.correo}"/></td>
              <td>${p.libros}</td>
              <td><fmt:formatNumber value="${p.unidades}"/></td>
            </tr>
          </c:forEach>
          <c:if test="${empty proveedores}">
            <tr class="fila-vacia"><td colspan="6">No hay registros para mostrar</td></tr>
          </c:if>
        </tbody>
      </table>
    </div>
  </div>

</div>

<!-- MODAL: DETALLE DEL LIBRO (se abre por GET con accion=detalle) -->
<c:if test="${modal == 'libro'}">
<div class="modal abierto" id="modalLibro">
  <div class="modal-caja modal-grande">
    <p class="modal-titulo"><c:out value="${libro.titulo}"/></p>
    <div class="detalle-grid">
      <div><span>Autor</span><strong><c:out value="${libro.autor}"/></strong></div>
      <div><span>Categoría</span><strong><c:out value="${empty libro.categoria ? '—' : libro.categoria}"/></strong></div>
      <div><span>Unidades disponibles</span><strong>${libro.unidadesDisponibles}</strong></div>
      <div><span>Estado físico</span><strong><c:out value="${libro.estadoFisico}"/></strong></div>
      <div><span>Proveedor</span><strong><c:out value="${libro.nombreProveedor}"/></strong></div>
      <div><span>Disponibilidad</span><strong>${libro.disponible ? 'Disponible para préstamo' : 'No disponible'}</strong></div>
    </div>
    <p class="modal-sub">Préstamos de este libro</p>
    <div class="tabla-contenedor">
      <table id="tabla-libro-prestamos">
        <thead>
          <tr><th>Cliente</th><th>Sucursal</th><th>Prestado</th><th>Devolver el</th><th>Estado</th></tr>
        </thead>
        <tbody>
          <c:forEach var="p" items="${prestamosLibro}">
            <tr>
              <td><c:out value="${p.nombreCliente}"/></td>
              <td><c:out value="${p.nombreSucursal}"/></td>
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
          <c:if test="${empty prestamosLibro}">
            <tr class="fila-vacia"><td colspan="5">Este libro no se ha prestado</td></tr>
          </c:if>
        </tbody>
      </table>
    </div>
    <div class="modal-botones">
      <button type="button" class="btn-secundario" onclick="cerrarModal('modalLibro')">Cerrar</button>
    </div>
  </div>
</div>
</c:if>

<jsp:include page="/WEB-INF/vistas/plantilla/pie.jsp"/>
