<%@ page pageEncoding="UTF-8" %>
<% request.setAttribute("tituloPagina", "Error del servidor"); %>
<%@ include file="header.jsp" %>
<section class="seccion cabecera-pagina">
    <div class="container">
        <h1>Ocurrió un error</h1>
        <p class="seccion-lead">Estamos teniendo un inconveniente técnico. Probá de nuevo en unos minutos.</p>
        <a class="boton" href="<%= request.getContextPath() %>/">Volver al inicio</a>
    </div>
</section>
<%@ include file="footer.jsp" %>