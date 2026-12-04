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

        <a class="banner-recomendador" href="<%= request.getContextPath() %>/recomendador">
            <span class="banner-recomendador-icono" aria-hidden="true">✨</span>
            <span><strong>¿Indeciso? Te armamos un combo</strong><small>Cinco preguntas y te recomendamos qué pedir.</small></span>
            <span class="banner-recomendador-flecha" aria-hidden="true">→</span>
        </a>

        <div class="menu-collage" aria-hidden="true">
            <img src="<%= request.getContextPath() %>/img/banner-cafes.webp" alt="" loading="lazy">
            <img src="<%= request.getContextPath() %>/img/menu-red-velvet.webp" alt="" loading="lazy">
            <img src="<%= request.getContextPath() %>/img/menu-tostada-palta.webp" alt="" loading="lazy">
            <img src="<%= request.getContextPath() %>/img/menu-roll-canela.webp" alt="" loading="lazy">
        </div>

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
                    <c:choose>
                        <c:when test="${categoria.key == 'Cafés'}"><c:set var="banner" value="banner-cafes.webp"/></c:when>
                        <c:when test="${categoria.key == 'Desayunos'}"><c:set var="banner" value="banner-desayunos.webp"/></c:when>
                        <c:when test="${categoria.key == 'Meriendas'}"><c:set var="banner" value="banner-meriendas.webp"/></c:when>
                        <c:when test="${categoria.key == 'Postres'}"><c:set var="banner" value="banner-postres.webp"/></c:when>
                        <c:otherwise><c:set var="banner" value=""/></c:otherwise>
                    </c:choose>
                    <c:choose>
                        <c:when test="${not empty banner}">
                            <div class="categoria-banner">
                                <img src="<%= request.getContextPath() %>/img/${banner}" alt="" loading="lazy">
                                <h2>${categoria.key}</h2>
                            </div>
                        </c:when>
                        <c:otherwise><h2>${categoria.key}</h2></c:otherwise>
                    </c:choose>
                    <div class="grilla-menu">
                        <c:forEach var="item" items="${categoria.value}">
                            <article class="tarjeta-menu rollover-item">
                                <a href="<%= request.getContextPath() %>/menu/${item.id}" class="tarjeta-menu-link">
                                    <img src="<c:out value='${pageContext.request.contextPath}/${item.imagen}'/>" alt="${item.nombre}" loading="lazy">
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