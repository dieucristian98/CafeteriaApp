<%@ page pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
<%
    Object eventoAttr = request.getAttribute("evento");
    request.setAttribute("tituloPagina", eventoAttr != null ? ((com.blossom.model.Evento) eventoAttr).getTitulo() : "Evento");
    request.setAttribute("usaAgenda", "1");
    if (eventoAttr != null) {
        java.time.LocalDate fechaEv = ((com.blossom.model.Evento) eventoAttr).getFecha().toLocalDate();
        request.setAttribute("eventoFinalizado", fechaEv.isBefore(com.blossom.util.AgendaConfig.hoy()));
    }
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
                    <p class="evento-fecha"><fmt:formatDate value="${evento.fecha}" pattern="EEEE dd 'de' MMMM 'de' yyyy"/> · ${evento.horaTexto} hs</p>
                    <h1>${evento.titulo}</h1>
                    <p>${evento.descripcion}</p>

                    <div class="cupos-evento">
                        <div class="barra-cupo"><span class="barra-cupo-relleno ${evento.disponibles == 0 ? 'cupo-completo' : (evento.disponibles * 4 <= evento.cupos ? 'cupo-pocos' : 'cupo-disponible')}"
                                                      style="width:${evento.cupos == 0 ? 100 : (evento.ocupados * 100 / evento.cupos)}%"></span></div>
                        <p class="cupo-texto">
                            <c:choose>
                                <c:when test="${eventoFinalizado}">Evento finalizado.</c:when>
                                <c:when test="${evento.disponibles == 0}">Evento completo. Podés anotarte en la lista de espera<c:if test="${evento.enEspera > 0}"> (hoy hay ${evento.enEspera} en espera)</c:if>.</c:when>
                                <c:otherwise>${evento.disponibles} de ${evento.cupos} lugares disponibles.</c:otherwise>
                            </c:choose>
                        </p>
                    </div>

                    <div id="inscripcion-detalle" class="inscripcion-detalle"
                         data-evento-id="${evento.id}" data-disponibles="${evento.disponibles}" data-finalizado="${eventoFinalizado}">
                        <h2>${eventoFinalizado ? '' : (evento.disponibles == 0 ? 'Anotate en la lista de espera' : 'Reservá tu lugar')}</h2>
                    </div>

                    <div class="hero-acciones">
                        <a class="boton boton-secundario" href="<%= request.getContextPath() %>/eventos">← Volver a la agenda</a>
                    </div>
                </div>
            </div>
        </section>
    </c:otherwise>
</c:choose>

<%@ include file="footer.jsp" %>
