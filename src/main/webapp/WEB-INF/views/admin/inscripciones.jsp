<%@ page pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
<% request.setAttribute("tituloPagina", "Inscripciones"); %>
<%@ include file="header.jsp" %>

<p class="breadcrumb"><a href="<%= request.getContextPath() %>/admin/eventos">Eventos</a> / Inscripciones</p>
<h1>${evento.titulo}</h1>
<p class="seccion-lead">
    <fmt:formatDate value="${evento.fecha}" pattern="dd/MM/yyyy"/> · ${evento.horaTexto} hs ·
    <strong>${evento.ocupados} de ${evento.cupos}</strong> lugares confirmados
    <c:if test="${evento.enEspera > 0}"> · ${evento.enEspera} en lista de espera</c:if>.
    Al cancelar o eliminar una inscripción confirmada, quienes están en espera pasan a confirmados automáticamente (por orden de llegada) si entran en el cupo.
</p>

<c:if test="${not empty error}"><p class="mensaje-error">${error}</p></c:if>
<c:if test="${not empty sessionScope.flashError}">
    <p class="mensaje-error">${sessionScope.flashError}</p>
    <c:remove var="flashError" scope="session"/>
</c:if>

<c:choose>
    <c:when test="${empty inscripciones}">
        <p>Todavía nadie se inscribió a este evento.</p>
    </c:when>
    <c:otherwise>
        <div class="admin-tabla-wrap">
            <table class="admin-tabla">
                <thead>
                <tr><th>Código</th><th>Nombre</th><th>Contacto</th><th>Lugares</th><th>Estado</th><th>Acciones</th></tr>
                </thead>
                <tbody>
                <c:forEach var="i" items="${inscripciones}">
                    <tr>
                        <td><code>${i.codigo}</code></td>
                        <td>${i.nombre}</td>
                        <td>${i.email}<c:if test="${not empty i.telefono}"><br>${i.telefono}</c:if></td>
                        <td>${i.lugares}</td>
                        <td><span class="badge-estado badge-${i.estado}">${i.estado == 'espera' ? 'en espera' : i.estado}</span></td>
                        <td class="admin-acciones">
                            <form method="post" action="<%= request.getContextPath() %>/admin/inscripciones">
                                <input type="hidden" name="csrfToken" value="${csrfToken}">
                                <input type="hidden" name="evento" value="${evento.id}">
                                <input type="hidden" name="id" value="${i.id}">
                                <input type="hidden" name="accion" value="cambiarEstado">
                                <select name="estado" onchange="this.form.submit()">
                                    <option value="confirmada" ${i.estado == 'confirmada' ? 'selected' : ''}>Confirmada</option>
                                    <option value="espera"     ${i.estado == 'espera'     ? 'selected' : ''}>En espera</option>
                                    <option value="cancelada"  ${i.estado == 'cancelada'  ? 'selected' : ''}>Cancelada</option>
                                </select>
                            </form>
                            <form method="post" action="<%= request.getContextPath() %>/admin/inscripciones"
                                  onsubmit="return confirm('¿Eliminar esta inscripción?');">
                                <input type="hidden" name="csrfToken" value="${csrfToken}">
                                <input type="hidden" name="evento" value="${evento.id}">
                                <input type="hidden" name="id" value="${i.id}">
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
