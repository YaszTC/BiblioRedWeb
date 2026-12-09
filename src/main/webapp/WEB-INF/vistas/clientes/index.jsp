<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fn" uri="jakarta.tags.functions" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
<c:set var="tituloPagina" value="Clientes" scope="request"/>
<c:set var="seccion" value="clientes" scope="request"/>
<%@ include file="/WEB-INF/vistas/plantilla/encabezado.jspf" %>
<%-- Accion jsp:useBean: toma el cliente que el servlet dejo en la peticion (vacio o el que se edita) --%>
<jsp:useBean id="cliente" class="com.bibliored.modelo.Cliente" scope="request"/>

<div class="vista-gestion">

  <p class="vista-titulo">Clientes</p>

  <div class="tabs">
    <button class="btn-tab ${tab == 'clientes' ? 'activo' : ''}" onclick="setTabs(this, 'panel-clientes')">
      <img src="${ctx}/Assets/iconos/person-lines-fill.png"> Clientes registrados
    </button>
    <button class="btn-tab ${tab == 'activos' ? 'activo' : ''}" onclick="setTabs(this, 'panel-activos')">
      <img src="${ctx}/Assets/iconos/archive.png"> Préstamos activos
    </button>
    <button class="btn-tab ${tab == 'historial' ? 'activo' : ''}" onclick="setTabs(this, 'panel-historial')">
      <img src="${ctx}/Assets/iconos/bag-check.png"> Historial
    </button>
  </div>

  <!-- PESTAÑA: CLIENTES REGISTRADOS -->
  <div class="panel ${tab == 'clientes' ? 'activo' : ''}" id="panel-clientes">
    <div class="barra-acciones">
      <div class="buscar">
        <img src="${ctx}/Assets/iconos/search.png">
        <input type="text" placeholder="Buscar cliente..." oninput="filtrarTabla('tabla-clientes', this.value)">
      </div>
      <button class="btn-ingresar" onclick="nuevoRegistro('modalCliente', 'Nuevo cliente')">+ Nuevo cliente</button>
    </div>

    <div class="tabla-contenedor">
      <table id="tabla-clientes">
        <thead>
          <tr>
            <th>Nombre</th>
            <th>Documento</th>
            <th>Teléfono</th>
            <th>Préstamos activos</th>
            <th>Estado</th>
            <th>Acciones</th>
          </tr>
        </thead>
        <tbody>
          <c:forEach var="cli" items="${clientes}">
            <tr>
              <td><strong><c:out value="${cli.nombre}"/></strong><br><span class="texto-suave"><c:out value="${cli.correo}"/></span></td>
              <td><c:out value="${cli.identificacion}"/></td>
              <td class="sin-corte"><c:out value="${empty cli.telefono ? '—' : cli.telefono}"/></td>
              <td>${cli.prestamosActivos}</td>
              <td>
                <c:choose>
                  <c:when test="${cli.enMora}"><span class="badge peligro">En mora</span></c:when>
                  <c:otherwise><span class="badge ok">Al día</span></c:otherwise>
                </c:choose>
              </td>
              <td>
                <div class="acciones">
                  <%-- Detallar y Editar abren el modal por GET; Eliminar envia un formulario POST --%>
                  <button class="btn-detalle" onclick="location.href='${ctx}/clientes?accion=detalle&id=${cli.idCliente}'">Detallar</button>
                  <button class="btn-accion" onclick="location.href='${ctx}/clientes?accion=editar&id=${cli.idCliente}'">Editar</button>
                  <form method="post" action="${ctx}/clientes" style="display: contents"
                        data-confirmar="El cliente se eliminará definitivamente." data-boton="Eliminar">
                    <input type="hidden" name="accion" value="eliminar">
                    <input type="hidden" name="idCliente" value="${cli.idCliente}">
                    <button type="submit" class="btn-accion peligro">Eliminar</button>
                  </form>
                </div>
              </td>
            </tr>
          </c:forEach>
          <c:if test="${empty clientes}">
            <tr class="fila-vacia"><td colspan="6">Aún no hay clientes registrados</td></tr>
          </c:if>
        </tbody>
      </table>
    </div>
  </div>

  <!-- PESTAÑA: PRÉSTAMOS ACTIVOS -->
  <div class="panel ${tab == 'activos' ? 'activo' : ''}" id="panel-activos">
    <div class="barra-acciones">
      <div class="barra-izquierda">
        <div class="buscar">
          <img src="${ctx}/Assets/iconos/search.png">
          <input type="text" placeholder="Buscar préstamo..." oninput="filtrarTabla('tabla-activos', this.value)">
        </div>
        <%-- Filtro por GET: el servlet devuelve solo los prestamos pedidos --%>
        <form method="get" action="${ctx}/clientes" style="display: contents">
          <input type="hidden" name="tab" value="activos">
          <select class="filtro" name="filtro" onchange="this.form.submit()" aria-label="Filtrar préstamos">
            <option value="">Todos</option>
            <option value="mora" ${filtro == 'mora' ? 'selected' : ''}>Solo en mora</option>
            <option value="dia" ${filtro == 'dia' ? 'selected' : ''}>Solo al día</option>
          </select>
        </form>
      </div>
      <button class="btn-ingresar" onclick="abrirModal('modalPrestamo')">+ Nuevo préstamo</button>
    </div>

    <div class="tabla-contenedor">
      <table id="tabla-activos">
        <thead>
          <tr>
            <th>Cliente</th>
            <th>Libro</th>
            <th>Sucursal</th>
            <th>Prestado</th>
            <th>Devolver el</th>
            <th>Estado</th>
            <th>Acciones</th>
          </tr>
        </thead>
        <tbody>
          <c:forEach var="p" items="${activos}">
            <tr>
              <td><strong><c:out value="${p.nombreCliente}"/></strong><br><span class="texto-suave"><c:out value="${p.identificacionCliente}"/></span></td>
              <td><c:out value="${p.tituloLibro}"/><br><span class="texto-suave"><c:out value="${p.autorLibro}"/></span></td>
              <td><c:out value="${p.nombreSucursal}"/></td>
              <td class="sin-corte"><fmt:formatDate value="${p.fechaPrestamo}" pattern="dd/MM/yyyy"/></td>
              <td class="sin-corte ${p.enMora ? 'texto-rojo' : ''}"><fmt:formatDate value="${p.fechaDevolucionEstimada}" pattern="dd/MM/yyyy"/></td>
              <td>
                <c:choose>
                  <c:when test="${p.enMora}"><span class="badge peligro">En mora · ${p.diasMora} días</span></c:when>
                  <c:otherwise><span class="badge ok">Al día</span></c:otherwise>
                </c:choose>
              </td>
              <td>
                <form method="post" action="${ctx}/clientes" data-boton="Registrar devolución"
                      data-confirmar="${fn:escapeXml(p.nombreCliente)} devuelve &quot;${fn:escapeXml(p.tituloLibro)}&quot;. La unidad vuelve al inventario.">
                  <input type="hidden" name="accion" value="devolver">
                  <input type="hidden" name="idRegistro" value="${p.idRegistro}">
                  <button type="submit" class="btn-accion exito">Registrar devolución</button>
                </form>
              </td>
            </tr>
          </c:forEach>
          <c:if test="${empty activos}">
            <tr class="fila-vacia"><td colspan="7">No hay préstamos para mostrar</td></tr>
          </c:if>
        </tbody>
      </table>
    </div>
  </div>

  <!-- PESTAÑA: HISTORIAL -->
  <div class="panel ${tab == 'historial' ? 'activo' : ''}" id="panel-historial">
    <div class="barra-acciones">
      <div class="buscar">
        <img src="${ctx}/Assets/iconos/search.png">
        <input type="text" placeholder="Buscar en el historial..." oninput="filtrarTabla('tabla-historial', this.value)">
      </div>
    </div>

    <div class="tabla-contenedor">
      <table id="tabla-historial">
        <thead>
          <tr>
            <th>Cliente</th>
            <th>Libro</th>
            <th>Sucursal</th>
            <th>Prestado</th>
            <th>Devolver el</th>
            <th>Devuelto</th>
            <th>Entrega</th>
          </tr>
        </thead>
        <tbody>
          <c:forEach var="p" items="${historial}">
            <tr>
              <td><c:out value="${p.nombreCliente}"/></td>
              <td><c:out value="${p.tituloLibro}"/></td>
              <td><c:out value="${p.nombreSucursal}"/></td>
              <td class="sin-corte"><fmt:formatDate value="${p.fechaPrestamo}" pattern="dd/MM/yyyy"/></td>
              <td class="sin-corte"><fmt:formatDate value="${p.fechaDevolucionEstimada}" pattern="dd/MM/yyyy"/></td>
              <td class="sin-corte"><fmt:formatDate value="${p.fechaDevolucion}" pattern="dd/MM/yyyy"/></td>
              <td>
                <c:choose>
                  <c:when test="${p.devueltoConRetraso}"><span class="badge info">Con retraso</span></c:when>
                  <c:otherwise><span class="badge ok">A tiempo</span></c:otherwise>
                </c:choose>
              </td>
            </tr>
          </c:forEach>
          <c:if test="${empty historial}">
            <tr class="fila-vacia"><td colspan="7">Aún no hay devoluciones</td></tr>
          </c:if>
        </tbody>
      </table>
    </div>
  </div>

</div>

<!-- MODAL: REGISTRAR / EDITAR CLIENTE (formulario POST) -->
<div class="modal ${modal == 'cliente' ? 'abierto' : ''}" id="modalCliente">
  <div class="modal-caja">
    <p class="modal-titulo">${cliente.idCliente > 0 ? 'Editar cliente' : 'Nuevo cliente'}</p>
    <form method="post" action="${ctx}/clientes" class="formulario">
      <input type="hidden" name="accion" value="${cliente.idCliente > 0 ? 'actualizar' : 'registrar'}">
      <input type="hidden" name="idCliente" data-id value="<jsp:getProperty name="cliente" property="idCliente"/>">
      <div class="campo">
        <label>Documento *</label>
        <input type="text" name="identificacion" maxlength="50" value="${fn:escapeXml(cliente.identificacion)}" required>
      </div>
      <div class="campo">
        <label>Teléfono</label>
        <input type="text" name="telefono" maxlength="15" value="${fn:escapeXml(cliente.telefono)}">
      </div>
      <div class="campo completo">
        <label>Nombre completo *</label>
        <input type="text" name="nombre" maxlength="200" value="${fn:escapeXml(cliente.nombre)}" required>
      </div>
      <div class="campo">
        <label>Correo</label>
        <input type="email" name="correo" maxlength="100" value="${fn:escapeXml(cliente.correo)}">
      </div>
      <div class="campo">
        <label>Dirección</label>
        <input type="text" name="direccion" maxlength="100" value="${fn:escapeXml(cliente.direccion)}">
      </div>
      <div class="modal-botones completo">
        <button type="button" class="btn-secundario" onclick="cerrarModal('modalCliente')">Cancelar</button>
        <button type="submit" class="btn-ingresar">Guardar</button>
      </div>
    </form>
  </div>
</div>

<!-- MODAL: DETALLE DEL CLIENTE (se abre por GET con accion=detalle) -->
<c:if test="${modal == 'detalle'}">
<div class="modal abierto" id="modalDetalle">
  <div class="modal-caja modal-grande">
    <p class="modal-titulo"><c:out value="${cliente.nombre}"/></p>
    <div class="detalle-grid">
      <div><span>Documento</span><strong><c:out value="${cliente.identificacion}"/></strong></div>
      <div><span>Teléfono</span><strong><c:out value="${empty cliente.telefono ? '—' : cliente.telefono}"/></strong></div>
      <div><span>Correo</span><strong><c:out value="${empty cliente.correo ? '—' : cliente.correo}"/></strong></div>
      <div><span>Dirección</span><strong><c:out value="${empty cliente.direccion ? '—' : cliente.direccion}"/></strong></div>
    </div>
    <p class="modal-sub">Préstamos del cliente</p>
    <div class="tabla-contenedor">
      <table id="tabla-detalle">
        <thead>
          <tr><th>Libro</th><th>Sucursal</th><th>Prestado</th><th>Devolver el</th><th>Estado</th></tr>
        </thead>
        <tbody>
          <c:forEach var="p" items="${prestamosCliente}">
            <tr>
              <td><c:out value="${p.tituloLibro}"/></td>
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
          <c:if test="${empty prestamosCliente}">
            <tr class="fila-vacia"><td colspan="5">Este cliente no tiene préstamos</td></tr>
          </c:if>
        </tbody>
      </table>
    </div>
    <div class="modal-botones">
      <button type="button" class="btn-secundario" onclick="cerrarModal('modalDetalle')">Cerrar</button>
    </div>
  </div>
</div>
</c:if>

<!-- MODAL: NUEVO PRÉSTAMO (formulario POST) -->
<div class="modal" id="modalPrestamo">
  <div class="modal-caja">
    <p class="modal-titulo">Nuevo préstamo</p>
    <p class="modal-sub">Se registra en la sucursal seleccionada en el menú.</p>
    <form method="post" action="${ctx}/clientes" class="formulario">
      <input type="hidden" name="accion" value="prestar">
      <div class="campo completo">
        <label>Cliente *</label>
        <select name="idCliente" id="prestamoCliente" onchange="avisoCliente()" required>
          <option value="">Seleccione el cliente</option>
          <c:forEach var="cli" items="${clientes}">
            <option value="${cli.idCliente}" data-activos="${cli.prestamosActivos}" data-mora="${cli.prestamosEnMora}"><c:out value="${cli.nombre}"/> — <c:out value="${cli.identificacion}"/></option>
          </c:forEach>
        </select>
        <span class="ayuda" id="avisoCliente"></span>
      </div>
      <div class="campo completo">
        <label>Libro *</label>
        <select name="idLibro" required>
          <option value="">${empty librosPrestables ? 'No hay libros disponibles' : 'Seleccione el libro'}</option>
          <c:forEach var="l" items="${librosPrestables}">
            <option value="${l.idLibro}"><c:out value="${l.titulo}"/> — <c:out value="${l.autor}"/> (${l.unidadesDisponibles} disponibles)</option>
          </c:forEach>
        </select>
      </div>
      <div class="campo completo">
        <label>Plazo para devolver (días) *</label>
        <input type="number" name="dias" min="1" max="30" value="15" required>
      </div>
      <div class="modal-botones completo">
        <button type="button" class="btn-secundario" onclick="cerrarModal('modalPrestamo')">Cancelar</button>
        <button type="submit" class="btn-ingresar" id="btnPrestar">Registrar préstamo</button>
      </div>
    </form>
  </div>
</div>

<script>
  // Avisa y bloquea si el cliente tiene mora o ya tiene el maximo de prestamos (el servlet tambien lo valida)
  function avisoCliente() {
    const opcion = document.getElementById('prestamoCliente').selectedOptions[0];
    const aviso = document.getElementById('avisoCliente');
    const boton = document.getElementById('btnPrestar');
    const maximo = ${maximo};

    aviso.className = 'ayuda';
    aviso.textContent = '';
    boton.disabled = false;
    if (!opcion || !opcion.value) return;

    const activos = Number(opcion.dataset.activos);
    if (Number(opcion.dataset.mora) > 0) {
      aviso.textContent = 'Este cliente tiene préstamos en mora. No puede recibir más libros.';
      aviso.classList.add('texto-rojo');
      boton.disabled = true;
    } else if (activos >= maximo) {
      aviso.textContent = 'Este cliente ya tiene ' + maximo + ' préstamos activos (máximo permitido).';
      aviso.classList.add('texto-rojo');
      boton.disabled = true;
    } else {
      aviso.textContent = 'Préstamos activos: ' + activos + ' de ' + maximo;
    }
  }
</script>

<jsp:include page="/WEB-INF/vistas/plantilla/pie.jsp"/>
