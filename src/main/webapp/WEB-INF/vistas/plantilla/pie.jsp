<%-- Pie comun (equivale a Views/Templates/footer.php de la version PHP).
     Se incluye con la accion jsp:include, que se procesa en cada peticion. --%>
<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ page import="java.time.LocalDateTime, java.time.format.DateTimeFormatter" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%!
    // Declaracion JSP: metodo disponible en toda la pagina
    private String generadaEl() {
        return LocalDateTime.now().format(DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm:ss"));
    }
%>
        </main>

    </div>

    <%-- Contenedor de notificaciones: muestra el resultado del ultimo formulario --%>
    <div id="alertas" class="alertas">
        <c:if test="${not empty sessionScope.msgTexto}">
            <div class="alerta ${sessionScope.msgTipo}"><c:out value="${sessionScope.msgTexto}"/></div>
            <c:remove var="msgTexto" scope="session"/>
            <c:remove var="msgTipo" scope="session"/>
        </c:if>
        <c:if test="${not empty alertaError}">
            <div class="alerta error"><c:out value="${alertaError}"/></div>
        </c:if>
    </div>

    <%-- Expresion JSP: queda como comentario HTML en el codigo fuente de la pagina --%>
    <!-- BiblioRed - página generada por el servidor el <%= generadaEl() %> -->

    <script src="${pageContext.request.contextPath}/Assets/js/funciones.js"></script>
</body>
</html>
