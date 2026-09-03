<%@ page pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<% request.setAttribute("tituloPagina", request.getAttribute("item") == null ? "Nuevo producto" : "Editar producto"); %>
<%@ include file="header.jsp" %>

<p class="breadcrumb"><a href="<%= request.getContextPath() %>/admin/menu">Menú</a> / ${empty item ? "Nuevo" : "Editar"}</p>
<h1>${empty item ? "Nuevo producto" : "Editar producto"}</h1>

<form method="post" action="<%= request.getContextPath() %>/admin/menu" enctype="multipart/form-data">
    <input type="hidden" name="csrfToken" value="${csrfToken}">
    <input type="hidden" name="accion" value="guardar">
    <c:if test="${not empty item}"><input type="hidden" name="id" value="${item.id}"></c:if>

    <label for="nombre">Nombre *</label>
    <input type="text" id="nombre" name="nombre" required maxlength="120" value="${item.nombre}">

    <label for="categoriaId">Categoría *</label>
    <select id="categoriaId" name="categoriaId" required>
        <c:forEach var="cat" items="${categorias}">
            <option value="${cat.id}" ${not empty item && item.categoriaId == cat.id ? 'selected' : ''}>${cat.nombre}</option>
        </c:forEach>
    </select>

    <label for="descripcion">Descripción</label>
    <textarea id="descripcion" name="descripcion" rows="3" maxlength="300">${item.descripcion}</textarea>

    <label for="precio">Precio *</label>
    <input type="number" id="precio" name="precio" required min="0" step="0.01" value="${item.precio}">

    <label for="imagen">Foto del producto <c:if test="${not empty item}">(dejar vacío para mantener la actual)</c:if></label>
    <input type="file" id="imagen" name="imagen" accept="image/*">
    <c:if test="${not empty item}">
        <img class="admin-thumb-preview" src="<c:out value='${pageContext.request.contextPath}/${item.imagen}'/>" alt="Foto actual de ${item.nombre}">
    </c:if>

    <button type="submit" class="boton">Guardar</button>
</form>

<%@ include file="footer.jsp" %>