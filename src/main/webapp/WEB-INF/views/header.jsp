<%@ page contentType="text/html;charset=UTF-8" %>
<%
    String ctx = request.getContextPath();
    String uri = request.getRequestURI();
%>
<!DOCTYPE html>
<html lang="es">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <meta name="csrf-token" content="${csrfToken}">
    <title><%= (request.getAttribute("tituloPagina") != null ? request.getAttribute("tituloPagina") + " · " : "") %>Blossom Cafetería</title>
    <meta name="description" content="Blossom, cafetería de especialidad en Bahía Blanca: café artesanal, desayunos, meriendas y postres caseros.">
    <link rel="icon" href="<%= ctx %>/img/favicon.svg" type="image/svg+xml">
    <link rel="stylesheet" href="<%= ctx %>/css/style.css">
    <meta property="og:title" content="Blossom Cafetería">
    <meta property="og:description" content="Café de especialidad, desayunos y meriendas en Bahía Blanca.">
    <meta property="og:image" content="<%= ctx %>/img/hero.webp">
    <meta property="og:type" content="website">
</head>
<body>

<a class="skip-link" href="#contenido">Saltar al contenido</a>

<header class="site-header">
    <div class="container header-inner">
        <a class="logo logo-principal" href="<%= ctx %>/" aria-label="Blossom Cafetería, ir al inicio">
            <img src="<%= ctx %>/img/logo.svg" alt="" width="68" height="68">
            <span class="logo-texto">
                <strong>Blossom</strong>
                <small>Cafetería · Bahía Blanca</small>
            </span>
        </a>

        <button id="menu-toggle" class="menu-toggle" aria-label="Abrir menú de navegación" aria-expanded="false" aria-controls="nav-principal">
            <span></span><span></span><span></span>
        </button>

        <nav id="nav-principal" class="nav-principal">
            <ul>
                <li><a href="<%= ctx %>/"        class="<%= uri.equals(ctx + "/") ? "activo" : "" %>">Home</a></li>
                <li><a href="<%= ctx %>/nosotros" class="<%= uri.endsWith("/nosotros") ? "activo" : "" %>">Nosotros</a></li>
                <li><a href="<%= ctx %>/menu"     class="<%= uri.endsWith("/menu") ? "activo" : "" %>">Menú</a></li>
                <li><a href="<%= ctx %>/galeria"  class="<%= uri.endsWith("/galeria") ? "activo" : "" %>">Galería</a></li>
                <li><a href="<%= ctx %>/eventos"  class="<%= uri.endsWith("/eventos") ? "activo" : "" %>">Eventos</a></li>
                <li><a href="<%= ctx %>/recomendador" class="<%= uri.endsWith("/recomendador") ? "activo" : "" %>">¿Qué me pido?</a></li>
                <li><a href="<%= ctx %>/pasaporte" class="<%= uri.endsWith("/pasaporte") ? "activo" : "" %>">Pasaporte</a></li>
                <li><a href="<%= ctx %>/contacto" class="boton-nav <%= uri.endsWith("/contacto") ? "activo" : "" %>">Reservar mesa</a></li>
            </ul>
        </nav>
    </div>
</header>
<main id="contenido">