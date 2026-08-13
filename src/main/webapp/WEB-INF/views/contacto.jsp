<%@ page pageEncoding="UTF-8" %>
<% request.setAttribute("tituloPagina", "Contacto"); %>
<%@ include file="header.jsp" %>

<section class="seccion cabecera-pagina">
    <div class="container">
        <p class="breadcrumb"><a href="<%= request.getContextPath() %>/">Home</a> / Contacto</p>
        <h1>Contacto y reservas</h1>
        <p class="seccion-lead">Dejanos tu consulta o reservá tu mesa. Te respondemos a la brevedad.</p>
    </div>
</section>

<section class="seccion">
    <div class="container dos-columnas">
        <div>
            <form id="form-contacto" novalidate>
                <input type="hidden" name="csrfToken" value="${csrfToken}">

                <label for="nombre">Nombre y apellido *</label>
                <input type="text" id="nombre" name="nombre" required minlength="2" maxlength="150">

                <label for="email">Email *</label>
                <input type="email" id="email" name="email" required>

                <label for="telefono">Teléfono</label>
                <input type="tel" id="telefono" name="telefono" maxlength="50">

                <label for="fecha">Fecha deseada *</label>
                <input type="date" id="fecha" name="fecha" required>

                <label for="personas">Cantidad de personas *</label>
                <input type="number" id="personas" name="personas" min="1" max="30" value="2" required>

                <label for="mensaje">Mensaje</label>
                <textarea id="mensaje" name="mensaje" rows="4" maxlength="500" placeholder="Contanos si es para una ocasión especial, alguna preferencia, etc."></textarea>

                <button type="submit" class="boton">Enviar consulta</button>
                <p id="contacto-mensaje" class="form-mensaje" role="status" aria-live="polite"></p>
            </form>
        </div>

        <div>
            <div class="mapa-embed">
                <iframe
                    title="Ubicación de Blossom Cafetería en Bahía Blanca"
                    src="https://www.google.com/maps/embed?pb=!1m18!1m12!1m3!1d6226.22963654069!2d-62.2592393!3d-38.7151728!2m3!1f0!2f0!3f0!3m2!1i1024!2i768!4f13.1!3m3!1m2!1s0x95eda35320f5ed69%3A0x29e4668a902e13e4!2sBlossom!5e0!3m2!1ses!2sar!4v1785164307738!5m2!1ses!2sar"
                    loading="lazy"
                    referrerpolicy="no-referrer-when-downgrade">
                </iframe>
            </div>
            <div class="datos-contacto">
                <p>📍 Portugal 467, Bahía Blanca</p>
                <p>🕑 De Lunes a Sabados de 8:30 a 20:30 hs</p>
                <p>📞 <a href="https://wa.me/5492915088400" target="_blank" rel="noopener">WhatsApp: +54 9 291 508-8400</a></p>
                <p>✉️ hola@blossomcafeteria.com.ar</p>
            </div>
        </div>
    </div>
</section>

<%@ include file="footer.jsp" %>