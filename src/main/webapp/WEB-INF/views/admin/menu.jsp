<%@ page pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
<% request.setAttribute("tituloPagina", "Menú"); %>
<%@ include file="header.jsp" %>

<div class="admin-titulo-acciones">
    <h1>Productos del menú</h1>
    <a class="boton" href="<%= request.getContextPath() %>/admin/menu?accion=nuevo">+ Nuevo producto</a>
</div>

<c:if test="${not empty error}"><p class="mensaje-error">${error}</p></c:if>
<c:if test="${not empty sessionScope.flashError}">
    <p class="mensaje-error">${sessionScope.flashError}</p>
    <c:remove var="flashError" scope="session"/>
</c:if>

<c:choose>
    <c:when test="${empty items}">
        <p>Todavía no hay productos cargados.</p>
    </c:when>
    <c:otherwise>
        <div class="admin-tabla-wrap">
            <table class="admin-tabla">
                <thead><tr><th></th><th>Nombre</th><th>Categoría</th><th>Precio</th><th>Acciones</th></tr></thead>
                <tbody>
                <c:forEach var="item" items="${items}">
                    <tr>
                        <td><img class="admin-thumb" src="<c:out value='${pageContext.request.contextPath}/${item.imagen}'/>" alt="${item.nombre}"></td>
                        <td>${item.nombre}</td>
                        <td>${item.categoriaNombre}</td>
                        <td><fmt:formatNumber value="${item.precio}" type="currency" currencySymbol="$"/></td>
                        <td class="admin-acciones">
                            <a class="boton boton-secundario" href="<%= request.getContextPath() %>/admin/menu?accion=editar&id=${item.id}">Editar</a>
                            <form method="post" action="<%= request.getContextPath() %>/admin/menu"
                                  onsubmit="return confirm('¿Eliminar este producto del menú?');">
                                <input type="hidden" name="csrfToken" value="${csrfToken}">
                                <input type="hidden" name="id" value="${item.id}">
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