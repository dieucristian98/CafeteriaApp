<%@ page pageEncoding="UTF-8" %>
<% request.setAttribute("tituloPagina", "Página no encontrada"); %>
<%@ include file="header.jsp" %>
<section class="seccion cabecera-pagina">
    <div class="container">
        <h1>404 · Página no encontrada</h1>
        <p class="seccion-lead">La página que buscás no existe o fue movida.</p>
        <a class="boton" href="<%= request.getContextPath() %>/">Volver al inicio</a>
    </div>
</section>
<%@ include file="footer.jsp" %>
