<%@ page pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<% request.setAttribute("tituloPagina", "Días cerrados"); %>
<%@ include file="header.jsp" %>

<h1>Días cerrados</h1>
<p class="seccion-lead">Feriados, vacaciones o eventos privados. Esos días la agenda pública aparece como cerrada y no se pueden reservar mesas. Los domingos ya están cerrados por defecto.</p>

<c:if test="${not empty error}"><p class="mensaje-error">${error}</p></c:if>
<c:if test="${not empty sessionScope.flashError}">
    <p class="mensaje-error">${sessionScope.flashError}</p>
    <c:remove var="flashError" scope="session"/>
</c:if>

<form method="post" action="<%= request.getContextPath() %>/admin/cierres" class="form-cierre">
    <input type="hidden" name="csrfToken" value="${csrfToken}">
    <input type="hidden" name="accion" value="guardar">
    <label for="fecha">Fecha *</label>
    <input type="date" id="fecha" name="fecha" required>
    <label for="motivo">Motivo</label>
    <input type="text" id="motivo" name="motivo" maxlength="120" placeholder="Ej.: Feriado nacional, Vacaciones, Evento privado">
    <button type="submit" class="boton">Cerrar este día</button>
</form>

<c:choose>
    <c:when test="${empty cierres}">
        <p>No hay días cerrados próximos.</p>
    </c:when>
    <c:otherwise>
        <div class="admin-tabla-wrap">
            <table class="admin-tabla">
                <thead><tr><th>Fecha</th><th>Motivo</th><th>Acciones</th></tr></thead>
                <tbody>
                <c:forEach var="cierre" items="${cierres}">
                    <tr>
                        <td>${cierre.fecha}</td>
                        <td>${cierre.motivo}</td>
                        <td class="admin-acciones">
                            <form method="post" action="<%= request.getContextPath() %>/admin/cierres"
                                  onsubmit="return confirm('¿Volver a abrir este día?');">
                                <input type="hidden" name="csrfToken" value="${csrfToken}">
                                <input type="hidden" name="fecha" value="${cierre.fecha}">
                                <input type="hidden" name="accion" value="eliminar">
                                <button type="submit" class="boton-link-peligro">Reabrir</button>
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
