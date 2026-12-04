<%@ page pageEncoding="UTF-8" %>
<% request.setAttribute("tituloPagina", "¿Qué me pido?"); request.setAttribute("usaRecomendador", "1"); %>
<%@ include file="header.jsp" %>

<section class="seccion cabecera-pagina">
    <div class="container">
        <p class="breadcrumb"><a href="<%= request.getContextPath() %>/">Home</a> / ¿Qué me pido?</p>
        <h1>¿Qué me pido hoy?</h1>
        <p class="seccion-lead">Respondé cinco preguntas rápidas y te armamos un combo de nuestra carta a tu medida.</p>
    </div>
</section>

<section class="seccion">
    <div class="container">
        <div id="quiz-app" class="quiz-app">
            <div class="quiz-progreso" aria-hidden="true"><span id="quiz-barra"></span></div>
            <p id="quiz-contador" class="quiz-contador"></p>
            <div id="quiz-pregunta" class="quiz-pregunta" aria-live="polite"></div>
            <div id="quiz-resultado" class="quiz-resultado" aria-live="polite" hidden></div>
            <noscript><p class="mensaje-error">Para usar el recomendador necesitás activar JavaScript. Mientras tanto, mirá nuestro <a href="<%= request.getContextPath() %>/menu">menú completo</a>.</p></noscript>
        </div>
    </div>
</section>

<%@ include file="footer.jsp" %>
