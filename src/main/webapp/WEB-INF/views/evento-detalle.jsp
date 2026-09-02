<%@ page pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
<%
    Object eventoAttr = request.getAttribute("evento");
    request.setAttribute("tituloPagina", eventoAttr != null ? ((com.blossom.model.Evento) eventoAttr).getTitulo() : "Evento");
%>
<%@ include file="header.jsp" %>

<section class="seccion cabecera-pagina">
    <div class="container">
        <p class="breadcrumb">
            <a href="<%= request.getContextPath() %>/">Home</a> /
            <a href="<%= request.getContextPath() %>/eventos">Eventos</a> /
            ${evento.titulo}
        </p>
    </div>
</section>

<c:choose>
    <c:when test="${not empty errorEventos}">
        <section class="seccion"><div class="container"><p class="mensaje-error">${errorEventos}</p></div></section>
    </c:when>
    <c:otherwise>
        <section class="seccion">
            <div class="container dos-columnas producto-detalle">
                <div class="imagen-destacada">
                    <img src="<c:out value='${pageContext.request.contextPath}/${evento.imagen}'/>" alt="${evento.titulo}">
                </div>
                <div>
                    <p class="evento-fecha"><fmt:formatDate value="${evento.fecha}" pattern="dd 'de' MMMM 'de' yyyy"/></p>
                    <h1>${evento.titulo}</h1>
                    <p>${evento.descripcion}</p>
                    <div class="hero-acciones">
                        <a class="boton" href="<%= request.getContextPath() %>/contacto">Reservar mi lugar</a>
                        <a class="boton boton-secundario" href="<%= request.getContextPath() %>/eventos">← Volver a eventos</a>
                    </div>
                </div>
            </div>
        </section>
    </c:otherwise>
</c:choose>

<%@ include file="footer.jsp" %>