<%@ page pageEncoding="UTF-8" %>
<% request.setAttribute("tituloPagina", "Galería"); %>
<%@ include file="header.jsp" %>

<section class="seccion cabecera-pagina">
    <div class="container">
        <p class="breadcrumb"><a href="<%= request.getContextPath() %>/">Home</a> / Galería</p>
        <h1>Galería</h1>
        <p class="seccion-lead">Un vistazo al local y a nuestros productos. Hacé clic en una foto para verla en grande en una pestaña nueva.</p>
    </div>
</section>

<section class="seccion">
    <div class="container">
        <div class="grilla-galeria">
            <a href="<%= request.getContextPath() %>/img/interior.webp" target="_blank" rel="noopener" class="rollover-item">
                <img src="<%= request.getContextPath() %>/img/interior.webp" alt="Salón principal de Blossom Cafetería">
            </a>
            <a href="<%= request.getContextPath() %>/img/cafeteria.webp" target="_blank" rel="noopener" class="rollover-item">
                <img src="<%= request.getContextPath() %>/img/cafeteria.webp" alt="Barra de café de Blossom">
            </a>
            <a href="<%= request.getContextPath() %>/img/cafe-desayuno.webp" target="_blank" rel="noopener" class="rollover-item">
                <img src="<%= request.getContextPath() %>/img/cafe-desayuno.webp" alt="Café de especialidad servido en Blossom">
            </a>
            <a href="<%= request.getContextPath() %>/img/deayuno-completo.webp" target="_blank" rel="noopener" class="rollover-item">
                <img src="<%= request.getContextPath() %>/img/deayuno-completo.webp" alt="Desayuno completo de Blossom">
            </a>
            <a href="<%= request.getContextPath() %>/img/espacio-lectura.webp" target="_blank" rel="noopener" class="rollover-item">
                <img src="<%= request.getContextPath() %>/img/espacio-lectura.webp" alt="Torta casera de Blossom">
            </a>
            <a href="<%= request.getContextPath() %>/img/red-velvet-torta.webp" target="_blank" rel="noopener" class="rollover-item">
                <img src="<%= request.getContextPath() %>/img/red-velvet-torta.webp" alt="Rincón de lectura en Blossom Cafetería">
            </a>
        </div>
    </div>
</section>
<%@ include file="footer.jsp" %>