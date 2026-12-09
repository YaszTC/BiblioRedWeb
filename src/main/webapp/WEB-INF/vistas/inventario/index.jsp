<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fn" uri="jakarta.tags.functions" %>
<c:set var="tituloPagina" value="Inventario" scope="request"/>
<c:set var="seccion" value="inventario" scope="request"/>
<%@ include file="/WEB-INF/vistas/plantilla/encabezado.jspf" %>
<jsp:useBean id="libro" class="com.bibliored.modelo.Libro" scope="request"/>

<div class="vista-gestion">

  <p class="vista-titulo">Gestión de inventario</p>

  <div class="tabs">
    <button class="btn-tab ${tab == 'libros' ? 'activo' : ''}" onclick="setTabs(this, 'panel-libros')">
      <img src="${ctx}/Assets/iconos/archive.png"> Libros
    </button>
    <button class="btn-tab ${tab == 'stock' ? 'activo' : ''}" onclick="setTabs(this, 'panel-stock')">
      <img src="${ctx}/Assets/iconos/bag-check.png"> Stock bajo
    </button>
    <button class="btn-tab ${tab == 'nodisponibles' ? 'activo' : ''}" onclick="setTabs(this, 'panel-nodisponibles')">
      <img src="${ctx}/Assets/iconos/shop.png"> No disponibles
    </button>
  </div>

  <!-- PESTAÑA: LIBROS -->
  <div class="panel ${tab == 'libros' ? 'activo' : ''}" id="panel-libros">
    <div class="barra-acciones">
      <div class="buscar">
        <img src="${ctx}/Assets/iconos/search.png">
        <input type="text" placeholder="Buscar libro..." oninput="filtrarTabla('tabla-inventario', this.value)">
      </div>
      <button class="btn-ingresar" onclick="nuevoRegistro('modalLibro', 'Ingresar libro')">+ Ingresar libro</button>
    </div>

    <div class="tabla-contenedor">
      <table id="tabla-inventario">
        <thead>
          <tr>
            <th>Título</th>
            <th>Autor</th>
            <th>Categoría</th>
            <th>Cantidad</th>
            <th>Estado</th>
            <th>Acciones</th>
          </tr>
        </thead>
        <tbody>
          <c:forEach var="l" items="${libros}">
            <tr>
              <td><strong><c:out value="${l.titulo}"/></strong><br><span class="texto-suave"><c:out value="${l.nombreProveedor}"/></span></td>
              <td><c:out value="${l.autor}"/></td>
              <td><c:out value="${empty l.categoria ? '—' : l.categoria}"/></td>
              <td class="sin-corte">${l.unidadesDisponibles} <span class="texto-suave">(${l.prestados} prestados)</span></td>
              <td>
                <c:choose>
                  <c:when test="${not l.disponible}"><span class="badge neutro"><c:out value="${l.estadoFisico == 'Bueno' ? 'No disponible' : l.estadoFisico}"/></span></c:when>
                  <c:when test="${l.unidadesDisponibles == 0}"><span class="badge peligro">Agotado</span></c:when>
                  <c:when test="${l.pocasUnidades}"><span class="badge bajo">Stock bajo</span></c:when>
                  <c:otherwise><span class="badge ok">Disponible</span></c:otherwise>
                </c:choose>
              </td>
              <td>
                <div class="acciones">
                  <button class="btn-accion exito" onclick="ajustar(this, 'entrada')" data-id="${l.idLibro}"
                          data-titulo="${fn:escapeXml(l.titulo)}" data-unidades="${l.unidadesDisponibles}">Entrada</button>
                  <button class="btn-accion" onclick="ajustar(this, 'salida')" data-id="${l.idLibro}"
                          data-titulo="${fn:escapeXml(l.titulo)}" data-unidades="${l.unidadesDisponibles}">Salida</button>
                  <button class="btn-accion" onclick="location.href='${ctx}/inventario?accion=editar&id=${l.idLibro}'">Editar</button>
                  <form method="post" action="${ctx}/inventario" style="display: contents"
                        data-confirmar="El libro se eliminará del catálogo." data-boton="Eliminar">
                    <input type="hidden" name="accion" value="eliminar">
                    <input type="hidden" name="idLibro" value="${l.idLibro}">
                    <button type="submit" class="btn-accion peligro">Eliminar</button>
                  </form>
                </div>
              </td>
            </tr>
          </c:forEach>
          <c:if test="${empty libros}">
            <tr class="fila-vacia"><td colspan="6">Aún no hay libros registrados</td></tr>
          </c:if>
        </tbody>
      </table>
    </div>
  </div>

  <!-- PESTAÑA: STOCK BAJO (2 unidades o menos) -->
  <div class="panel ${tab == 'stock' ? 'activo' : ''}" id="panel-stock">
    <p class="texto-suave">Libros disponibles con 2 unidades o menos. Usa "Entrada" para reponerlos.</p>
    <div class="tabla-contenedor">
      <table id="tabla-stock">
        <thead>
          <tr><th>Título</th><th>Autor</th><th>Proveedor</th><th>Cantidad</th><th>Prestados</th><th>Acciones</th></tr>
        </thead>
        <tbody>
          <c:forEach var="l" items="${stockBajo}">
            <tr>
              <td><c:out value="${l.titulo}"/></td>
              <td><c:out value="${l.autor}"/></td>
              <td><c:out value="${l.nombreProveedor}"/></td>
              <td><span class="badge bajo">${l.unidadesDisponibles}</span></td>
              <td>${l.prestados}</td>
              <td><button class="btn-accion exito" onclick="ajustar(this, 'entrada', 'stock')" data-id="${l.idLibro}"
                          data-titulo="${fn:escapeXml(l.titulo)}" data-unidades="${l.unidadesDisponibles}">Entrada</button></td>
            </tr>
          </c:forEach>
          <c:if test="${empty stockBajo}">
            <tr class="fila-vacia"><td colspan="6">Todos los libros tienen unidades suficientes</td></tr>
          </c:if>
        </tbody>
      </table>
    </div>
  </div>

  <!-- PESTAÑA: NO DISPONIBLES -->
  <div class="panel ${tab == 'nodisponibles' ? 'activo' : ''}" id="panel-nodisponibles">
    <p class="texto-suave">Libros marcados como no disponibles para préstamo (dañados, en mantenimiento, etc.).</p>
    <div class="tabla-contenedor">
      <table id="tabla-nodisponibles">
        <thead>
          <tr><th>Título</th><th>Autor</th><th>Estado físico</th><th>Cantidad</th><th>Acciones</th></tr>
        </thead>
        <tbody>
          <c:forEach var="l" items="${noDisponibles}">
            <tr>
              <td><c:out value="${l.titulo}"/></td>
              <td><c:out value="${l.autor}"/></td>
              <td><span class="badge info"><c:out value="${l.estadoFisico}"/></span></td>
              <td>${l.unidadesDisponibles}</td>
              <td><button class="btn-accion" onclick="location.href='${ctx}/inventario?accion=editar&id=${l.idLibro}'">Editar</button></td>
            </tr>
          </c:forEach>
          <c:if test="${empty noDisponibles}">
            <tr class="fila-vacia"><td colspan="5">Todos los libros están disponibles</td></tr>
          </c:if>
        </tbody>
      </table>
    </div>
  </div>

</div>

<!-- MODAL: REGISTRAR / EDITAR LIBRO (formulario POST) -->
<div class="modal ${modal == 'libro' ? 'abierto' : ''}" id="modalLibro">
  <div class="modal-caja">
    <p class="modal-titulo">${libro.idLibro > 0 ? 'Editar libro' : 'Ingresar libro'}</p>
    <form method="post" action="${ctx}/inventario" class="formulario">
      <input type="hidden" name="accion" value="${libro.idLibro > 0 ? 'actualizar' : 'registrar'}">
      <input type="hidden" name="idLibro" data-id value="<jsp:getProperty name="libro" property="idLibro"/>">
      <div class="campo completo">
        <label>Título *</label>
        <input type="text" name="titulo" maxlength="100" value="${fn:escapeXml(libro.titulo)}" required>
      </div>
      <div class="campo">
        <label>Autor *</label>
        <input type="text" name="autor" maxlength="100" value="${fn:escapeXml(libro.autor)}" required>
      </div>
      <div class="campo">
        <label>Categoría</label>
        <input type="text" name="categoria" list="listaCategorias" maxlength="100" value="${fn:escapeXml(libro.categoria)}">
        <datalist id="listaCategorias">
          <c:forEach var="cat" items="${categorias}"><option value="${fn:escapeXml(cat)}"></c:forEach>
        </datalist>
      </div>
      <div class="campo">
        <label>Proveedor *</label>
        <select name="idProveedor" required>
          <option value="">Seleccione...</option>
          <c:forEach var="p" items="${proveedores}">
            <option value="${p.idProveedor}" ${p.idProveedor == libro.idProveedor ? 'selected' : ''}><c:out value="${p.nombre}"/></option>
          </c:forEach>
        </select>
      </div>
      <div class="campo">
        <label>Unidades *</label>
        <input type="number" name="unidades" min="0" max="9999" data-defecto="1"
               value="${libro.idLibro > 0 or not empty alertaError ? libro.unidadesDisponibles : 1}" required>
      </div>
      <div class="campo">
        <label>Estado físico</label>
        <select name="estadoFisico">
          <c:forEach var="e" items="${estadosFisicos}">
            <option ${e == libro.estadoFisico ? 'selected' : ''}>${e}</option>
          </c:forEach>
        </select>
      </div>
      <div class="campo">
        <label>Disponibilidad</label>
        <select name="disponibilidad">
          <option value="1" ${libro.disponibilidad == 1 ? 'selected' : ''}>Disponible para préstamo</option>
          <option value="0" ${libro.disponibilidad == 0 ? 'selected' : ''}>No disponible</option>
        </select>
      </div>
      <div class="modal-botones completo">
        <button type="button" class="btn-secundario" onclick="cerrarModal('modalLibro')">Cancelar</button>
        <button type="submit" class="btn-ingresar">Guardar</button>
      </div>
    </form>
  </div>
</div>

<!-- MODAL: ENTRADA / SALIDA DE UNIDADES (formulario POST) -->
<div class="modal" id="modalAjuste">
  <div class="modal-caja modal-pequeno">
    <p class="modal-titulo" id="tituloAjuste"></p>
    <p class="modal-sub" id="subAjuste"></p>
    <form method="post" action="${ctx}/inventario" class="formulario">
      <input type="hidden" name="accion" value="ajustar">
      <input type="hidden" name="idLibro">
      <input type="hidden" name="tipo">
      <input type="hidden" name="tab">
      <div class="campo completo">
        <label>Cantidad *</label>
        <input type="number" name="cantidad" min="1" max="9999" value="1" required>
      </div>
      <div class="modal-botones completo">
        <button type="button" class="btn-secundario" onclick="cerrarModal('modalAjuste')">Cancelar</button>
        <button type="submit" class="btn-ingresar">Guardar</button>
      </div>
    </form>
  </div>
</div>

<script>
  // Prepara el modal de entrada o salida con los datos del libro de la fila
  function ajustar(boton, tipo, tab) {
    const form = document.querySelector('#modalAjuste form');
    form.elements.idLibro.value = boton.dataset.id;
    form.elements.tipo.value = tipo;
    form.elements.tab.value = tab || '';
    form.elements.cantidad.value = 1;
    document.getElementById('tituloAjuste').textContent = tipo === 'entrada' ? 'Entrada de unidades' : 'Salida de unidades';
    document.getElementById('subAjuste').textContent = boton.dataset.titulo + ' · Unidades actuales: ' + boton.dataset.unidades;
    abrirModal('modalAjuste');
  }
</script>

<jsp:include page="/WEB-INF/vistas/plantilla/pie.jsp"/>
