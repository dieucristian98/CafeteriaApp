<%@ page pageEncoding="UTF-8" %>
<% request.setAttribute("tituloPagina", "Nosotros"); %>
<%@ include file="header.jsp" %>

<section class="seccion cabecera-pagina">
    <div class="container">
        <p class="breadcrumb"><a href="<%= request.getContextPath() %>/">Home</a> / Nosotros</p>
        <h1>Nuestra historia</h1>
        <p class="seccion-lead">
            Blossom nació de las ganas de crear un espacio cálido en Bahía Blanca donde el
            café se disfruta despacio, entre charlas largas y buena luz de mañana.
        </p>
    </div>
</section>

<section class="seccion">
    <div class="container dos-columnas">
        <div>
            <h2>Cómo empezamos</h2>
            <p>
                Empezamos como un proyecto chico, tostando café para amigos y probando recetas
                de desayuno en casa. Con el tiempo, esa costumbre se convirtió en la cafetería
                que hoy conocés, siempre con la misma idea: hacer las cosas con calma y cuidado.
            </p>
            <h2>Nuestros valores</h2>
            <ul class="lista-valores">
                <li>Calidad en cada taza, de punta a punta.</li>
                <li>Productos caseros, hechos todos los días.</li>
                <li>Un espacio cómodo para quedarse y volver.</li>
                <li>Cercanía real con la comunidad de Bahía Blanca.</li>
            </ul>
        </div>
        <div class="imagen-destacada">
            <img src="<%= request.getContextPath() %>/img/equipo.webp" alt="Equipo de Blossom Cafetería trabajando en el local">
        </div>
    </div>
</section>

<section class="seccion fondo-suave">
    <div class="container">
        <h2>Nuestro equipo</h2>
        <div class="galeria-rollover">
            <figure class="rollover-item">
                <img src="<%= request.getContextPath() %>/img/barismo-cafe.webp" alt="Barista de Blossom preparando café">
                <figcaption>Barismo &amp; café</figcaption>
            </figure>
            <figure class="rollover-item">
                <img src="<%= request.getContextPath() %>/img/pasteleria.webp" alt="Pastelera de Blossom preparando postres">
                <figcaption>Pastelería casera</figcaption>
            </figure>
            <figure class="rollover-item">
                <img src="<%= request.getContextPath() %>/img/atencion-cliente.webp" alt="Equipo de sala de Blossom atendiendo mesas">
                <figcaption>Atención en sala</figcaption>
            </figure>
        </div>
    </div>
</section>
<%@ include file="footer.jsp" %>