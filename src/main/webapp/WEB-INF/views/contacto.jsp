<%@ page pageEncoding="UTF-8" %>
<% request.setAttribute("tituloPagina", "Reservas y contacto"); request.setAttribute("usaAgenda", "1"); %>
<%@ include file="header.jsp" %>

<section class="seccion cabecera-pagina">
    <div class="container">
        <p class="breadcrumb"><a href="<%= request.getContextPath() %>/">Home</a> / Reservas y contacto</p>
        <h1>Reservá tu mesa</h1>
        <p class="seccion-lead">Elegí cuántos son, el día y el horario que más te convenga. Ves en tiempo real qué lugares hay disponibles y tu reserva queda confirmada al instante.</p>
    </div>
</section>

<section class="seccion seccion-reserva">
    <div class="container">
        <div id="reserva-app" class="reserva-app">

            <ol class="pasos" aria-label="Pasos de la reserva">
                <li class="actual"><span>1</span> Personas</li>
                <li><span>2</span> Día</li>
                <li><span>3</span> Horario y datos</li>
                <li><span>4</span> Confirmada</li>
            </ol>

            <div class="reserva-grid">

                <div class="reserva-col-agenda">
                    <div class="campo-personas">
                        <label for="reserva-personas">¿Cuántas personas?</label>
                        <div class="stepper">
                            <button type="button" id="personas-menos" aria-label="Una persona menos">−</button>
                            <input type="number" id="reserva-personas" min="1" max="12" value="2" inputmode="numeric">
                            <button type="button" id="personas-mas" aria-label="Una persona más">+</button>
                        </div>
                        <p class="ayuda">Hasta <span id="texto-max-personas">12</span> personas por la web. Para grupos más grandes escribinos por
                            <a href="https://wa.me/5492915088400" target="_blank" rel="noopener">WhatsApp</a>.</p>
                    </div>

                    <div class="calendario" aria-label="Calendario de reservas">
                        <div class="cal-cabecera">
                            <button type="button" id="cal-reserva-prev" class="cal-nav" aria-label="Mes anterior">‹</button>
                            <h2 id="cal-reserva-mes" aria-live="polite">Cargando…</h2>
                            <button type="button" id="cal-reserva-next" class="cal-nav" aria-label="Mes siguiente">›</button>
                        </div>
                        <div id="cal-reserva" class="cal-grilla"></div>
                        <ul class="cal-leyenda" aria-label="Referencias del calendario">
                            <li><span class="leyenda-punto estado-disponible"></span> Disponible</li>
                            <li><span class="leyenda-punto estado-pocos"></span> Pocos lugares</li>
                            <li><span class="leyenda-punto estado-completo"></span> Completo</li>
                            <li><span class="leyenda-punto estado-cerrado"></span> Cerrado</li>
                        </ul>
                    </div>
                </div>

                <div class="reserva-col-detalle">
                    <h2 id="titulo-horarios">Elegí un día</h2>
                    <div id="franjas" class="franjas" aria-live="polite">
                        <p class="franjas-estado">Seleccioná un día disponible en el calendario para ver los horarios.</p>
                    </div>

                    <form id="form-reserva" class="form-reserva" novalidate hidden>
                        <div id="reserva-resumen" class="reserva-resumen"></div>

                        <label for="nombre">Nombre y apellido *</label>
                        <input type="text" id="nombre" name="nombre" required minlength="2" maxlength="150" autocomplete="name">

                        <label for="email">Email *</label>
                        <input type="email" id="email" name="email" required autocomplete="email">

                        <label for="telefono">Teléfono</label>
                        <input type="tel" id="telefono" name="telefono" maxlength="50" autocomplete="tel">

                        <label for="mensaje">Comentarios</label>
                        <textarea id="mensaje" name="mensaje" rows="3" maxlength="500" placeholder="¿Es una ocasión especial? ¿Alguna preferencia o alergia?"></textarea>

                        <button type="submit" class="boton">Confirmar reserva</button>
                        <p id="reserva-mensaje" class="form-mensaje" role="status" aria-live="polite"></p>
                    </form>

                    <div id="reserva-confirmacion" class="reserva-confirmacion" tabindex="-1" hidden></div>
                </div>
            </div>
        </div>
    </div>
</section>

<section class="seccion mi-reserva">
    <div class="container dos-columnas">
        <div>
            <h2>Mi reserva</h2>
            <p class="seccion-lead">¿Necesitás revisar o cancelar? Ingresá el código que recibiste al reservar (empieza con <strong>BLS-</strong> para mesas y <strong>EVT-</strong> para eventos) y el email que usaste.</p>
            <form id="form-mi-reserva" novalidate>
                <label for="mi-codigo">Código de reserva</label>
                <input type="text" id="mi-codigo" name="codigo" placeholder="BLS-XXXXXX" autocomplete="off" maxlength="12">
                <label for="mi-email">Email</label>
                <input type="email" id="mi-email" name="email" autocomplete="email">
                <button type="submit" class="boton boton-secundario">Buscar mi reserva</button>
                <p id="mi-mensaje" class="form-mensaje" role="status" aria-live="polite"></p>
            </form>
            <div id="mi-resultado" aria-live="polite"></div>
        </div>

        <div>
            <h2>Dónde encontrarnos</h2>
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
                <p>🕑 De Lunes a Sábados de 8:30 a 20:30 hs</p>
                <p>📞 <a href="https://wa.me/5492915088400" target="_blank" rel="noopener">WhatsApp: +54 9 291 508-8400</a></p>
                <p>✉️ hola@blossomcafeteria.com.ar</p>
            </div>
        </div>
    </div>
</section>

<%@ include file="footer.jsp" %>
