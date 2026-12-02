<%@ page pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<% request.setAttribute("tituloPagina", "Reservas"); %>
<%@ include file="header.jsp" %>

<h1>Reservas y consultas</h1>
<p class="seccion-lead">Las reservas se confirman solas si hay lugar. Si cancelás una, el horario se libera de inmediato en la agenda pública.</p>

<c:if test="${not empty error}"><p class="mensaje-error">${error}</p></c:if>
<c:if test="${not empty sessionScope.flashError}">
    <p class="mensaje-error">${sessionScope.flashError}</p>
    <c:remove var="flashError" scope="session"/>
</c:if>

<c:choose>
    <c:when test="${empty reservas}">
        <p>Todavía no hay reservas cargadas.</p>
    </c:when>
    <c:otherwise>
        <div class="admin-tabla-wrap">
            <table class="admin-tabla">
                <thead>
                <tr>
                    <th>Código</th>
                    <th>Nombre</th>
                    <th>Contacto</th>
                    <th>Fecha y hora</th>
                    <th>Personas</th>
                    <th>Mensaje</th>
                    <th>Estado</th>
                    <th>Acciones</th>
                </tr>
                </thead>
                <tbody>
                <c:forEach var="r" items="${reservas}">
                    <tr>
                        <td><code>${r.codigo}</code></td>
                        <td>${r.nombre}</td>
                        <td>${r.email}<c:if test="${not empty r.telefono}"><br>${r.telefono}</c:if></td>
                        <td>${r.fecha} · ${r.horaTexto}</td>
                        <td>${r.personas}</td>
                        <td class="admin-celda-mensaje">${r.mensaje}</td>
                        <td><span class="badge-estado badge-${r.estado}">${r.estado}</span></td>
                        <td class="admin-acciones">
                            <form method="post" action="<%= request.getContextPath() %>/admin/reservas">
                                <input type="hidden" name="csrfToken" value="${csrfToken}">
                                <input type="hidden" name="id" value="${r.id}">
                                <input type="hidden" name="accion" value="cambiarEstado">
                                <select name="estado" onchange="this.form.submit()">
                                    <option value="pendiente"  ${r.estado == 'pendiente'  ? 'selected' : ''}>Pendiente</option>
                                    <option value="confirmada" ${r.estado == 'confirmada' ? 'selected' : ''}>Confirmada</option>
                                    <option value="cancelada"  ${r.estado == 'cancelada'  ? 'selected' : ''}>Cancelada</option>
                                </select>
                            </form>
                            <form method="post" action="<%= request.getContextPath() %>/admin/reservas"
                                  onsubmit="return confirm('¿Eliminar esta reserva?');">
                                <input type="hidden" name="csrfToken" value="${csrfToken}">
                                <input type="hidden" name="id" value="${r.id}">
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