<%@ page pageEncoding="UTF-8" %>
<% request.setAttribute("tituloPagina", "Inicio"); %>
<%@ include file="header.jsp" %>

<section id="hero" class="hero">
    <div class="container hero-inner">
        <div class="hero-texto">
            <p class="eyebrow">Bahía Blanca</p>
            <h1>Café de especialidad, hecho con calma.</h1>
            <p class="hero-lead">
                En Blossom preparamos café artesanal, desayunos caseros y meriendas para
                que encuentres tu lugar tranquilo en medio del día.
            </p>
            <nav class="hero-toc" aria-label="Ir a secciones de esta página">
                <a href="#propuesta">Nuestra propuesta</a>
                <a href="#menu-destacado">Lo más pedido</a>
                <a href="#ubicacion">Horarios y ubicación</a>
            </nav>
            <div class="hero-acciones">
                <a class="boton" href="<%= request.getContextPath() %>/menu">Ver el menú</a>
                <a class="boton boton-secundario" href="<%= request.getContextPath() %>/contacto">Reservar una mesa</a>
                <a class="boton boton-secundario" href="<%= request.getContextPath() %>/eventos">Ver eventos</a>
            </div>
        </div>
        <div class="hero-imagen">
            <img src="<%= request.getContextPath() %>/img/hero.webp" alt="Interior cálido de la cafetería Blossom con mesas de madera y luz natural">
            <img class="hero-sello" src="<%= request.getContextPath() %>/img/logo-sello.svg" alt="Sello de Blossom Cafetería, Bahía Blanca" width="170" height="170">
        </div>
    </div>
</section>

<section id="propuesta" class="seccion propuesta">
    <div class="container">
        <h2>Nuestra propuesta</h2>
        <div class="tarjetas-3">
            <article class="tarjeta">
                <img src="<%= request.getContextPath() %>/img/icon-cafe.svg" alt="" width="48" height="48">
                <h3>Café de especialidad</h3>
                <p>Granos seleccionados, tostado en pequeños lotes y preparado a la vista.</p>
            </article>
            <article class="tarjeta">
                <img src="<%= request.getContextPath() %>/img/icon-desayuno.svg" alt="" width="48" height="48">
                <h3>Desayunos caseros</h3>
                <p>Tostados, panes y dulces hechos en casa todos los días.</p>
            </article>
            <article class="tarjeta">
                <img src="<%= request.getContextPath() %>/img/icon-evento.svg" alt="" width="48" height="48">
                <h3>Eventos y degustaciones</h3>
                <p>Catas de café y noches temáticas para disfrutar en comunidad.</p>
            </article>
        </div>
    </div>
</section>

<section id="novedades" class="seccion novedades">
    <div class="container">
        <h2>Más que un café</h2>
        <div class="novedades-grid">
            <a class="novedad-card" href="<%= request.getContextPath() %>/recomendador">
                <span class="novedad-icono" aria-hidden="true">✨</span>
                <h3>¿Qué me pido hoy?</h3>
                <p>Respondé cinco preguntas y armamos un combo de la carta a tu medida: para tomar, para comer y hasta para compartir.</p>
                <span class="ver-detalle">Armar mi combo →</span>
            </a>
            <a class="novedad-card" href="<%= request.getContextPath() %>/pasaporte">
                <span class="novedad-icono" aria-hidden="true">🌸</span>
                <h3>Pasaporte Blossom</h3>
                <p>Cada visita suma un sello. Con 5 sellos, un postre de regalo, y además insignias y niveles para coleccionar.</p>
                <span class="ver-detalle">Ver mi pasaporte →</span>
            </a>
            <a class="novedad-card" href="<%= request.getContextPath() %>/contacto">
                <span class="novedad-icono" aria-hidden="true">📲</span>
                <h3>Tu mesa, con QR</h3>
                <p>Reservá en un minuto y recibí un pase con código QR: lo mostrás al llegar y sumás sello automáticamente.</p>
                <span class="ver-detalle">Reservar →</span>
            </a>
        </div>
    </div>
</section>

<section id="menu-destacado" class="seccion menu-destacado">
    <div class="container">
        <h2>Lo más pedido</h2>
        <p class="seccion-lead">Una probadita de nuestro menú digital completo.</p>
        <div class="galeria-rollover">
            <figure class="rollover-item">
                <img src="<%= request.getContextPath() %>/img/cafe-mas-pedido.webp" alt="Café de especialidad Blossom">
                <figcaption>Café de especialidad</figcaption>
            </figure>
            <figure class="rollover-item">
                <img src="<%= request.getContextPath() %>/img/tostadas.webp" alt="Tostado casero de Blossom">
                <figcaption>Tostado casero</figcaption>
            </figure>
            <figure class="rollover-item">
                <img src="<%= request.getContextPath() %>/img/torta-del-dia.webp" alt="Porción de torta casera de Blossom">
                <figcaption>Torta del día</figcaption>
            </figure>
        </div>
        <a class="boton" href="<%= request.getContextPath() %>/menu">Ver menú completo</a>
    </div>
</section>

<section id="ubicacion" class="seccion ubicacion">
    <div class="container ubicacion-grid">
        <div>
            <h2>Horarios y ubicación</h2>
            <p><strong>Dirección:</strong> Bahía Blanca, Buenos Aires</p>
            <p><strong>Horario:</strong> De Lunes a Sabados de 8:30 a 20:30 hs</p>
            <p><strong>Reservas:</strong> elegí el día y el horario que prefieras y confirmá tu mesa en menos de un minuto.</p>
            <a class="boton boton-secundario" href="<%= request.getContextPath() %>/contacto">Reservá tu mesa</a>
        </div>
        <div class="mapa-embed">
            <iframe
                title="Ubicación de Blossom Cafetería en Bahía Blanca"
                src="https://www.google.com/maps/embed?pb=!1m18!1m12!1m3!1d6226.22963654069!2d-62.2592393!3d-38.7151728!2m3!1f0!2f0!3f0!3m2!1i1024!2i768!4f13.1!3m3!1m2!1s0x95eda35320f5ed69%3A0x29e4668a902e13e4!2sBlossom!5e0!3m2!1ses!2sar!4v1785164307738!5m2!1ses!2sar"
                loading="lazy"
                referrerpolicy="no-referrer-when-downgrade">
            </iframe>
        </div>
    </div>
</section>
<%@ include file="footer.jsp" %>