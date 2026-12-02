<%@ page pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
<% request.setAttribute("tituloPagina", "Eventos"); %>
<%@ include file="header.jsp" %>

<div class="admin-titulo-acciones">
    <h1>Eventos y novedades</h1>
    <a class="boton" href="<%= request.getContextPath() %>/admin/eventos?accion=nuevo">+ Nuevo evento</a>
</div>

<c:if test="${not empty error}"><p class="mensaje-error">${error}</p></c:if>
<c:if test="${not empty sessionScope.flashError}">
    <p class="mensaje-error">${sessionScope.flashError}</p>
    <c:remove var="flashError" scope="session"/>
</c:if>

<c:choose>
    <c:when test="${empty eventos}">
        <p>Todavía no hay eventos cargados.</p>
    </c:when>
    <c:otherwise>
        <div class="admin-tabla-wrap">
            <table class="admin-tabla">
                <thead><tr><th></th><th>Título</th><th>Fecha y hora</th><th>Cupos</th><th>Acciones</th></tr></thead>
                <tbody>
                <c:forEach var="evento" items="${eventos}">
                    <tr>
                        <td><img class="admin-thumb" src="<c:out value='${pageContext.request.contextPath}/${evento.imagen}'/>" alt="${evento.titulo}"></td>
                        <td>${evento.titulo}</td>
                        <td><fmt:formatDate value="${evento.fecha}" pattern="dd/MM/yyyy"/> · ${evento.horaTexto}</td>
                        <td>${evento.ocupados} / ${evento.cupos}<c:if test="${evento.enEspera > 0}"><br><small>${evento.enEspera} en espera</small></c:if></td>
                        <td class="admin-acciones">
                            <a class="boton boton-secundario" href="<%= request.getContextPath() %>/admin/inscripciones?evento=${evento.id}">Inscriptos</a>
                            <a class="boton boton-secundario" href="<%= request.getContextPath() %>/admin/eventos?accion=editar&id=${evento.id}">Editar</a>
                            <form method="post" action="<%= request.getContextPath() %>/admin/eventos"
                                  onsubmit="return confirm('¿Eliminar este evento?');">
                                <input type="hidden" name="csrfToken" value="${csrfToken}">
                                <input type="hidden" name="id" value="${evento.id}">
                                <input type="hidden" name="accion" value="eliminar">
                                <button type="submit" class="boton-link-peligro">Eliminar</button>
                            </form>
                        </td>
                    </tr>
                </c:forEach>
                </tbody>
            </table>
        </div>
    </c:otherwise>
</c:choose>

<%@ include file="footer.jsp" %>