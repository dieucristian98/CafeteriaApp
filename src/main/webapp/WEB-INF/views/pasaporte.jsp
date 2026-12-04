<%@ page pageEncoding="UTF-8" %>
<% request.setAttribute("tituloPagina", "Pasaporte Blossom"); request.setAttribute("usaPasaporte", "1"); %>
<%@ include file="header.jsp" %>

<section class="seccion cabecera-pagina">
    <div class="container">
        <p class="breadcrumb"><a href="<%= request.getContextPath() %>/">Home</a> / Pasaporte Blossom</p>
        <h1>Tu Pasaporte Blossom</h1>
        <p class="seccion-lead">Cada vez que venís a una mesa o a un evento y te registramos en el local, ganás un sello. Con <strong>5 sellos</strong> te regalamos un postre. No hace falta crear cuenta: abrí tu pasaporte con el código de cualquiera de tus reservas y tu email.</p>
    </div>
</section>

<section class="seccion">
    <div class="container pasaporte-layout">

        <form id="form-pasaporte" class="pasaporte-form" novalidate>
            <h2>Abrir mi pasaporte</h2>
            <label for="pas-codigo">Código de una reserva</label>
            <input type="text" id="pas-codigo" name="codigo" placeholder="BLS-XXXXXX o EVT-XXXXXX" autocomplete="off" maxlength="12">
            <label for="pas-email">Email</label>
            <input type="email" id="pas-email" name="email" autocomplete="email">
            <button type="submit" class="boton">Ver mis sellos</button>
            <p id="pas-mensaje" class="form-mensaje" role="status" aria-live="polite"></p>
            <p class="nota">¿Todavía no tenés un código? <a href="<%= request.getContextPath() %>/contacto">Reservá tu mesa</a> o <a href="<%= request.getContextPath() %>/eventos">anotate a un evento</a>.</p>
        </form>

        <div id="pasaporte-resultado" class="pasaporte-resultado" aria-live="polite">
            <div class="pasaporte-vacio">
                <img src="<%= request.getContextPath() %>/img/logo-sello.svg" alt="" width="120" height="120">
                <p>Acá vas a ver tus sellos, tu nivel y tus insignias.</p>
            </div>
        </div>
    </div>
</section>

<%@ include file="footer.jsp" %>
