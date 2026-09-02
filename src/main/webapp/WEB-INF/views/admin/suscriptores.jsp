<%@ page pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<% request.setAttribute("tituloPagina", "Suscriptores"); %>
<%@ include file="header.jsp" %>

<h1>Suscriptores del newsletter</h1>
<p class="seccion-lead">Personas que dejaron su email desde el footer del sitio.</p>

<c:if test="${not empty error}"><p class="mensaje-error">${error}</p></c:if>
<c:if test="${not empty sessionScope.flashError}">
    <p class="mensaje-error">${sessionScope.flashError}</p>
    <c:remove var="flashError" scope="session"/>
</c:if>

<c:choose>
    <c:when test="${empty suscriptores}">
        <p>Todavía no hay suscriptores.</p>
    </c:when>
    <c:otherwise>
        <div class="admin-tabla-wrap">
            <table class="admin-tabla">
                <thead><tr><th>Email</th><th>Acciones</th></tr></thead>
                <tbody>
                <c:forEach var="s" items="${suscriptores}">
                    <tr>
                        <td>${s.email}</td>
                        <td class="admin-acciones">
                            <form method="post" action="<%= request.getContextPath() %>/admin/suscriptores"
                                  onsubmit="return confirm('¿Dar de baja este suscriptor?');">
                                <input type="hidden" name="csrfToken" value="${csrfToken}">
                                <input type="hidden" name="id" value="${s.id}">
                                <button type="submit" class="boton-link-peligro">Dar de baja</button>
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