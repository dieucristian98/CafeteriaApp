</main>

<footer class="site-footer">
    <div class="container footer-grid">

        <div class="footer-col">
            <a class="logo logo-principal logo-footer" href="<%= request.getContextPath() %>/" aria-label="Blossom Cafetería, ir al inicio">
                <img src="<%= request.getContextPath() %>/img/logo.svg" alt="" width="84" height="84">
                <span class="logo-texto">
                    <strong>Blossom</strong>
                    <small>Cafetería · Bahía Blanca</small>
                </span>
            </a>
            <p>Café de especialidad, desayunos y meriendas caseras en Bahía Blanca.</p>
        </div>

        <div class="footer-col">
            <h3>Navegación</h3>
            <ul class="footer-links">
                <li><a href="<%= request.getContextPath() %>/">Home</a></li>
                <li><a href="<%= request.getContextPath() %>/nosotros">Nosotros</a></li>
                <li><a href="<%= request.getContextPath() %>/menu">Menú</a></li>
                <li><a href="<%= request.getContextPath() %>/galeria">Galería</a></li>
                <li><a href="<%= request.getContextPath() %>/eventos">Eventos</a></li>
                <li><a href="<%= request.getContextPath() %>/recomendador">¿Qué me pido?</a></li>
                <li><a href="<%= request.getContextPath() %>/pasaporte">Pasaporte Blossom</a></li>
                <li><a href="<%= request.getContextPath() %>/contacto">Reservá tu mesa</a></li>
            </ul>
        </div>

        <div class="footer-col">
            <h3>Encontranos</h3>
            <p>📍 Portugal 467, Bahía Blanca</p>
            <p>🕑 Lun a Sab · 8:30 a 20:30</p>
            <div class="redes-sociales">
                <a href="https://www.instagram.com/blossombahia" target="_blank" rel="noopener" aria-label="Instagram de Blossom">
                    <img src="<%= request.getContextPath() %>/img/ic-instagram.svg" alt="" width="24" height="24"> Instagram
                </a>
                <a href="https://www.facebook.com/Blossom.bhi" target="_blank" rel="noopener" aria-label="Facebook de Blossom">
                    <img src="<%= request.getContextPath() %>/img/ic-facebook.svg" alt="" width="24" height="24"> Facebook
                </a>
                <a href="https://wa.me/5492915088400" target="_blank" rel="noopener" aria-label="WhatsApp de Blossom">
                    <img src="<%= request.getContextPath() %>/img/ic-whatsapp.svg" alt="" width="24" height="24"> WhatsApp
                </a>
            </div>
        </div>

        <div class="footer-col">
            <h3>Newsletter</h3>
            <p>Enterate primero de promos y eventos de degustación.</p>
            <form id="form-newsletter" class="form-newsletter" novalidate>
                <label for="newsletter-email" class="visually-hidden">Tu email</label>
                <input type="email" id="newsletter-email" name="email" placeholder="tu@email.com" required>
                <button type="submit" class="boton">Suscribirme</button>
            </form>
            <p id="newsletter-mensaje" class="form-mensaje" role="status" aria-live="polite"></p>
        </div>

    </div>

    <div class="container footer-bottom">
        <p>© <%= java.time.Year.now() %> Blossom Cafetería · Bahía Blanca, Argentina
            · <a href="<%= request.getContextPath() %>/admin">Panel administrativo</a></p>
    </div>
</footer>

<button id="btn-volver-arriba" class="btn-volver-arriba" aria-label="Volver al inicio de la página">↑</button>

<div id="popup-promo" class="popup-overlay" hidden>
    <div class="popup-caja" role="dialog" aria-modal="true" aria-labelledby="popup-titulo">
        <button id="popup-cerrar" class="popup-cerrar" aria-label="Cerrar aviso de promoción">×</button>
        <img src="<%= request.getContextPath() %>/img/logo.svg" alt="" width="72" height="72">
        <h3 id="popup-titulo">¡Café de bienvenida! ☕</h3>
        <p>Mostrá esta pantalla en el local y te invitamos un café con tu desayuno.</p>
        <a class="boton" href="<%= request.getContextPath() %>/contacto">Quiero reservar</a>
    </div>
</div>

<script src="<%= request.getContextPath() %>/js/main.js"></script>
<% if (request.getAttribute("usaAgenda") != null) { %>
<script src="<%= request.getContextPath() %>/js/qrcode.min.js"></script>
<script src="<%= request.getContextPath() %>/js/agenda.js"></script>
<% } %>
<% if (request.getAttribute("usaPasaporte") != null) { %>
<script src="<%= request.getContextPath() %>/js/pasaporte.js"></script>
<% } %>
<% if (request.getAttribute("usaRecomendador") != null) { %>
<script src="<%= request.getContextPath() %>/js/recomendador.js"></script>
<% } %>
</body>
</html>