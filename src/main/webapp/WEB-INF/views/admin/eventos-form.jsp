<%@ page pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
<% request.setAttribute("tituloPagina", request.getAttribute("evento") == null ? "Nuevo evento" : "Editar evento"); %>
<%@ include file="header.jsp" %>

<p class="breadcrumb"><a href="<%= request.getContextPath() %>/admin/eventos">Eventos</a> / ${empty evento ? "Nuevo" : "Editar"}</p>
<h1>${empty evento ? "Nuevo evento" : "Editar evento"}</h1>

<form method="post" action="<%= request.getContextPath() %>/admin/eventos" enctype="multipart/form-data">
    <input type="hidden" name="csrfToken" value="${csrfToken}">
    <input type="hidden" name="accion" value="guardar">
    <c:if test="${not empty evento}"><input type="hidden" name="id" value="${evento.id}"></c:if>

    <label for="titulo">Título *</label>
    <input type="text" id="titulo" name="titulo" required maxlength="150" value="${evento.titulo}">

    <label for="fecha">Fecha *</label>
    <input type="date" id="fecha" name="fecha" required
           value="<c:if test="${not empty evento}"><fmt:formatDate value="${evento.fecha}" pattern="yyyy-MM-dd"/></c:if>">

    <label for="hora">Hora de inicio *</label>
    <input type="time" id="hora" name="hora" required
           value="<c:choose><c:when test="${not empty evento}">${evento.horaTexto}</c:when><c:otherwise>18:00</c:otherwise></c:choose>">

    <label for="cupos">Cupos (lugares disponibles) *</label>
    <input type="number" id="cupos" name="cupos" required min="0" max="500"
           value="<c:choose><c:when test="${not empty evento}">${evento.cupos}</c:when><c:otherwise>20</c:otherwise></c:choose>">

    <label for="descripcion">Descripción</label>
    <textarea id="descripcion" name="descripcion" rows="4">${evento.descripcion}</textarea>

    <label for="imagen">Imagen del evento <c:if test="${not empty evento}">(dejar vacío para mantener la actual)</c:if></label>
    <input type="file" id="imagen" name="imagen" accept="image/*">
    <c:if test="${not empty evento}">
        <img class="admin-thumb-preview" src="<c:out value='${pageContext.request.contextPath}/${evento.imagen}'/>" alt="Imagen actual de ${evento.titulo}">
    </c:if>

    <button type="submit" class="boton">Guardar</button>
</form>

<%@ include file="footer.jsp" %>