<%@ page pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
<%
    Object itemAttr = request.getAttribute("item");
    request.setAttribute("tituloPagina", itemAttr != null ? ((com.blossom.model.MenuItem) itemAttr).getNombre() : "Producto");
%>
<%@ include file="header.jsp" %>

<section class="seccion cabecera-pagina">
    <div class="container">
        <p class="breadcrumb">
            <a href="<%= request.getContextPath() %>/">Home</a> /
            <a href="<%= request.getContextPath() %>/menu">Menú</a> /
            ${item.nombre}
        </p>
    </div>
</section>

<c:choose>
    <c:when test="${not empty errorMenu}">
        <section class="seccion"><div class="container"><p class="mensaje-error">${errorMenu}</p></div></section>
    </c:when>
    <c:otherwise>
        <section class="seccion">
            <div class="container dos-columnas producto-detalle">
                <div class="imagen-destacada">
                    <img src="<c:out value='${pageContext.request.contextPath}/${item.imagen}'/>" alt="${item.nombre}">
                </div>
                <div>
                    <p class="breadcrumb">${item.categoriaNombre}</p>
                    <h1>${item.nombre}</h1>
                    <p class="precio precio-detalle"><fmt:formatNumber value="${item.precio}" type="currency" currencySymbol="$"/></p>
                    <p>${item.descripcion}</p>
                    <div class="hero-acciones">
                        <a class="boton" href="<%= request.getContextPath() %>/contacto">Reservar una mesa</a>
                        <a class="boton boton-secundario" href="<%= request.getContextPath() %>/menu">← Volver al menú</a>
                    </div>
                </div>
            </div>
        </section>
    </c:otherwise>
</c:choose>

<%@ include file="footer.jsp" %>
