<%@ page pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
<% request.setAttribute("tituloPagina", "Eventos"); request.setAttribute("usaAgenda", "1"); %>
<%@ include file="header.jsp" %>

<section class="seccion cabecera-pagina">
    <div class="container">
        <p class="breadcrumb"><a href="<%= request.getContextPath() %>/">Home</a> / Eventos</p>
        <h1>Agenda de eventos</h1>
        <p class="seccion-lead">Degustaciones, talleres y actividades en Blossom. Mirá el calendario, elegí un día y reservá tu lugar: si el evento se completa, te anotamos en la lista de espera.</p>
    </div>
</section>

<section class="seccion seccion-calendario">
    <div class="container">
        <c:if test="${not empty errorEventos}">
            <p class="mensaje-error">${errorEventos}</p>
        </c:if>

        <div id="cal-eventos" class="cal-eventos">
            <div class="cal-eventos-barra">
                <div class="cal-eventos-nav">
                    <button type="button" id="cal-eventos-prev" class="cal-nav" aria-label="Anterior">‹</button>
                    <button type="button" id="cal-eventos-next" class="cal-nav" aria-label="Siguiente">›</button>
                    <button type="button" id="cal-eventos-hoy" class="boton boton-secundario boton-chico">Hoy</button>
                </div>
                <h2 id="cal-eventos-titulo" aria-live="polite">Cargando…</h2>
                <div class="cal-vistas" role="group" aria-label="Tipo de vista">
                    <button type="button" id="vista-mes" aria-pressed="true">Mes</button>
                    <button type="button" id="vista-semana" aria-pressed="false">Semana</button>
                </div>
            </div>

            <div class="cal-eventos-cuerpo">
                <div id="cal-eventos-grilla" class="cal-eventos-grilla vista-mes"></div>

                <aside id="panel-eventos" class="panel-eventos" aria-label="Eventos del día seleccionado">
                    <h3 id="panel-eventos-titulo">Elegí un día del calendario</h3>
                    <div id="panel-eventos-lista"></div>
                </aside>
            </div>

            <ul class="cal-leyenda" aria-label="Referencias del calendario">
                <li><span class="leyenda-punto cupo-disponible"></span> Hay lugares</li>
                <li><span class="leyenda-punto cupo-pocos"></span> Últimos lugares</li>
                <li><span class="leyenda-punto cupo-completo"></span> Completo (lista de espera)</li>
            </ul>
        </div>
    </div>
</section>

<section class="seccion proximos-eventos">
    <div class="container">
        <h2>Próximos eventos</h2>
        <c:choose>
            <c:when test="${empty eventos}">
                <p>Por el momento no hay eventos programados. ¡Suscribite al newsletter para enterarte apenas anunciemos uno nuevo!</p>
            </c:when>
            <c:otherwise>
                <div class="lista-eventos">
                    <c:forEach var="evento" items="${eventos}" end="5">
                        <article class="tarjeta-evento">
                            <a href="<%= request.getContextPath() %>/eventos/${evento.id}" class="tarjeta-evento-link">
                                <img src="<c:out value='${pageContext.request.contextPath}/${evento.imagen}'/>" alt="${evento.titulo}" loading="lazy">
                                <div class="tarjeta-evento-info">
                                    <p class="evento-fecha"><fmt:formatDate value="${evento.fecha}" pattern="dd 'de' MMMM"/> · ${evento.horaTexto} hs</p>
                                    <h3>${evento.titulo}</h3>
                                    <p>${evento.descripcion}</p>
                                    <p class="cupo-texto ${evento.disponibles == 0 ? 'cupo-completo' : 'cupo-disponible'}">
                                        <c:choose>
                                            <c:when test="${evento.disponibles == 0}">Completo · lista de espera</c:when>
                                            <c:otherwise>${evento.disponibles} de ${evento.cupos} lugares disponibles</c:otherwise>
                                        </c:choose>
                                    </p>
                                    <span class="ver-detalle">Ver detalle y reservar →</span>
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
