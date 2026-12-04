<%@ page pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<% request.setAttribute("tituloPagina", "Check-in"); request.setAttribute("usaCheckin", "1"); %>
<%@ include file="header.jsp" %>

<h1>Check-in</h1>
<p class="seccion-lead">Cuando llega un cliente, escaneá su QR con la cámara del celular (abre esta página con el código cargado) o escribí el código. Al confirmar suma un sello a su Pasaporte Blossom.</p>

<c:if test="${not empty error}"><p class="mensaje-error">${error}</p></c:if>
<c:if test="${not empty sessionScope.flashError}">
    <p class="mensaje-error">${sessionScope.flashError}</p>
    <c:remove var="flashError" scope="session"/>
</c:if>
<c:if test="${not empty sessionScope.flashOk}">
    <p class="mensaje-ok-admin">${sessionScope.flashOk}</p>
    <c:remove var="flashOk" scope="session"/>
</c:if>
<c:if test="${not empty sessionScope.flashInfo}">
    <p class="mensaje-info-admin">${sessionScope.flashInfo}</p>
    <c:remove var="flashInfo" scope="session"/>
</c:if>

<c:if test="${not empty sessionScope.canjeEmail}">
    <div class="checkin-premio">
        <strong>🎁 ${sessionScope.canjeNombre} tiene un postre gratis para canjear.</strong>
        <form method="post" action="<%= request.getContextPath() %>/admin/checkin" onsubmit="return confirm('¿Entregar el postre gratis ahora?');">
            <input type="hidden" name="csrfToken" value="${csrfToken}">
            <input type="hidden" name="accion" value="canjear">
            <input type="hidden" name="email" value="${sessionScope.canjeEmail}">
            <button type="submit" class="boton">Entregar premio</button>
        </form>
    </div>
</c:if>

<div class="checkin-grid">
    <div class="checkin-caja">
        <h2>Registrar por código</h2>
        <form method="get" action="<%= request.getContextPath() %>/admin/checkin" class="checkin-buscar">
            <input type="text" id="checkin-codigo" name="codigo" value="${codigo}" placeholder="BLS-XXXXXX o EVT-XXXXXX"
                   autocomplete="off" autocapitalize="characters" maxlength="12" autofocus aria-label="Código de la reserva">
            <button type="submit" class="boton">Buscar</button>
        </form>
        <button type="button" id="checkin-escanear" class="boton boton-secundario" hidden>📷 Escanear con la cámara</button>
        <div id="checkin-video-caja" class="checkin-video-caja" hidden>
            <video id="checkin-video" playsinline muted></video>
            <button type="button" id="checkin-detener" class="boton boton-secundario">Cerrar cámara</button>
        </div>

        <c:if test="${not empty consulta}">
            <div class="checkin-ficha">
                <p class="mi-tipo">${consulta.mesa ? 'Reserva de mesa' : 'Inscripción a evento'} · <code>${consulta.codigo}</code></p>
                <h3>${consulta.nombre}</h3>
                <p>${consulta.detalle}<br>${consulta.fechaTexto} · ${consulta.horaTexto} hs</p>
                <p><span class="badge-estado badge-${consulta.estado}">${consulta.estado}</span>
                    <c:if test="${consulta.asistio}"> <span class="badge-estado badge-confirmada">Asistió a las ${consulta.asistioTexto}</span></c:if></p>
                <p class="nota">Lleva <strong>${pasaporteConsulta.sellos}</strong> ${pasaporteConsulta.sellos == 1 ? 'sello' : 'sellos'} · nivel ${pasaporteConsulta.nivel}
                    <c:if test="${pasaporteConsulta.premiosDisponibles > 0}"> · 🎁 premio disponible</c:if></p>
                <c:if test="${not consulta.asistio}">
                    <form method="post" action="<%= request.getContextPath() %>/admin/checkin">
                        <input type="hidden" name="csrfToken" value="${csrfToken}">
                        <input type="hidden" name="accion" value="registrar">
                        <input type="hidden" name="codigo" value="${consulta.codigo}">
                        <button type="submit" class="boton">Registrar asistencia</button>
                    </form>
                </c:if>
            </div>
        </c:if>
    </div>

    <div class="checkin-caja">
        <h2>Hoy en el local</h2>
        <c:choose>
            <c:when test="${empty deHoy}"><p>No hay reservas ni eventos confirmados para hoy.</p></c:when>
            <c:otherwise>
                <div class="admin-tabla-wrap">
                    <table class="admin-tabla">
                        <thead><tr><th>Hora</th><th>Quién</th><th>Detalle</th><th></th></tr></thead>
                        <tbody>
                        <c:forEach var="r" items="${deHoy}">
                            <tr>
                                <td>${r.horaTexto}</td>
                                <td>${r.nombre}<br><code>${r.codigo}</code></td>
                                <td>${r.detalle}</td>
                                <td class="checkin-accion">
                                    <c:choose>
                                        <c:when test="${r.asistio}"><span class="badge-estado badge-confirmada">✓ ${r.asistioTexto}</span></c:when>
                                        <c:otherwise>
                                            <form method="post" action="<%= request.getContextPath() %>/admin/checkin">
                                                <input type="hidden" name="csrfToken" value="${csrfToken}">
                                                <input type="hidden" name="accion" value="registrar">
                                                <input type="hidden" name="codigo" value="${r.codigo}">
                                                <button type="submit" class="boton boton-secundario boton-chico">Llegó</button>
                                            </form>
                                        </c:otherwise>
                                    </c:choose>
                                </td>
                            </tr>
                        </c:forEach>
                        </tbody>
                    </table>
                </div>
            </c:otherwise>
        </c:choose>
    </div>
</div>

<script src="<%= request.getContextPath() %>/js/checkin.js"></script>

<%@ include file="footer.jsp" %>
