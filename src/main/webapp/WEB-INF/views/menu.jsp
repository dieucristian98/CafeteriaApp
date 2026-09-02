<%@ page pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
<%@ taglib prefix="fn" uri="jakarta.tags.functions" %>
<% request.setAttribute("tituloPagina", "Menú"); %>
<%@ include file="header.jsp" %>

<section class="seccion cabecera-pagina">
    <div class="container">
        <p class="breadcrumb"><a href="<%= request.getContextPath() %>/">Home</a> / Menú</p>
        <h1>Menú digital</h1>
        <p class="seccion-lead">Nuestra carta organizada por categorías. Pasá el mouse sobre cada producto para verlo mejor.</p>

        <c:if test="${not empty menuPorCategoria}">
            <nav class="menu-indice" aria-label="Categorías del menú">
                <c:forEach var="categoria" items="${menuPorCategoria}">
                    <a href="#cat-${fn:replace(categoria.key, ' ', '-')}">${categoria.key}</a>
                </c:forEach>
            </nav>
        </c:if>
    </div>
</section>

<c:choose>
    <c:when test="${not empty errorMenu}">
        <section class="seccion">
            <div class="container">
                <p class="mensaje-error">${errorMenu}</p>
            </div>
        </section>
    </c:when>
    <c:otherwise>
        <c:forEach var="categoria" items="${menuPorCategoria}">
            <section id="cat-${fn:replace(categoria.key, ' ', '-')}" class="seccion menu-categoria">
                <div class="container">
                    <h2>${categoria.key}</h2>
                    <div class="grilla-menu">
                        <c:forEach var="item" items="${categoria.value}">
                            <article class="tarjeta-menu rollover-item">
                                <a href="<%= request.getContextPath() %>/menu/${item.id}" class="tarjeta-menu-link">
                                    <img src="<c:out value='${pageContext.request.contextPath}/${item.imagen}'/>" alt="${item.nombre}">
                                    <div class="tarjeta-menu-info">
                                        <h3>${item.nombre}</h3>
                                        <p>${item.descripcion}</p>
                                        <p class="precio"><fmt:formatNumber value="${item.precio}" type="currency" currencySymbol="$"/></p>
                                        <span class="ver-detalle">Ver detalle →</span>
                                    </div>
                                </a>
                            </article>
                        </c:forEach>
                    </div>
                </div>
            </section>
        </c:forEach>
    </c:otherwise>
</c:choose>
<%@ include file="footer.jsp" %>