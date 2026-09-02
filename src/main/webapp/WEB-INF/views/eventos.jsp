<%@ page pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
<% request.setAttribute("tituloPagina", "Eventos"); %>
<%@ include file="header.jsp" %>

<section class="seccion cabecera-pagina">
    <div class="container">
        <p class="breadcrumb"><a href="<%= request.getContextPath() %>/">Home</a> / Eventos</p>
        <h1>Eventos y novedades</h1>
        <p class="seccion-lead">Degustaciones, lanzamientos y actividades especiales en Blossom.</p>
    </div>
</section>

<section class="seccion">
    <div class="container">
        <c:choose>
            <c:when test="${not empty errorEventos}">
                <p class="mensaje-error">${errorEventos}</p>
            </c:when>
            <c:when test="${empty eventos}">
                <p>Por el momento no hay eventos programados. ¡Suscribite al newsletter para enterarte apenas anunciemos uno nuevo!</p>
            </c:when>
            <c:otherwise>
                <div class="lista-eventos">
                    <c:forEach var="evento" items="${eventos}">
                        <article class="tarjeta-evento">
                            <a href="<%= request.getContextPath() %>/eventos/${evento.id}" class="tarjeta-evento-link">
                                <img src="<c:out value='${pageContext.request.contextPath}/${evento.imagen}'/>" alt="${evento.titulo}">
                                <div class="tarjeta-evento-info">
                                    <p class="evento-fecha"><fmt:formatDate value="${evento.fecha}" pattern="dd 'de' MMMM"/></p>
                                    <h2>${evento.titulo}</h2>
                                    <p>${evento.descripcion}</p>
                                    <span class="ver-detalle">Ver detalle →</span>
                                </div>
                            </a>
                        </article>
                    </c:forEach>
                </div>
            </c:otherwise>
        </c:choose>
    </div>
</section>
<%@ include file="footer.jsp" %>