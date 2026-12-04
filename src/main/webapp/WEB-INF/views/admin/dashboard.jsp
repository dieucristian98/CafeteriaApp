<%@ page pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<% request.setAttribute("tituloPagina", "Panel"); %>
<%@ include file="header.jsp" %>

<h1>Panel administrativo</h1>
<p class="seccion-lead">Gestioná el contenido y las transacciones del sitio de Blossom Cafetería.</p>

<c:if test="${not empty errorPanel}">
    <p class="mensaje-error">${errorPanel}</p>
</c:if>

<a class="admin-checkin-cta" href="<%= request.getContextPath() %>/admin/checkin">
    <span aria-hidden="true">📷</span>
    <span><strong>Check-in de hoy</strong><small>Registrá la llegada de los clientes y sumales un sello al Pasaporte Blossom.</small></span>
</a>

<div class="admin-tarjetas">
    <a class="admin-tarjeta" href="<%= request.getContextPath() %>/admin/reservas">
        <span class="admin-tarjeta-numero">${totalReservasProximas}</span>
        <span>Reservas de mesa próximas</span>
    </a>
    <a class="admin-tarjeta" href="<%= request.getContextPath() %>/admin/suscriptores">
        <span class="admin-tarjeta-numero">${totalSuscriptores}</span>
        <span>Suscriptores al newsletter</span>
    </a>
    <a class="admin-tarjeta" href="<%= request.getContextPath() %>/admin/menu">
        <span class="admin-tarjeta-numero">${totalMenuItems}</span>
        <span>Productos en el menú</span>
    </a>
    <a class="admin-tarjeta" href="<%= request.getContextPath() %>/admin/eventos">
        <span class="admin-tarjeta-numero">${totalEventos}</span>
        <span>Eventos publicados</span>
    </a>
</div>

<%@ include file="footer.jsp" %>