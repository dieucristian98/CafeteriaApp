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
    <meta name="robots" content="noindex, nofollow">
    <title><%= (request.getAttribute("tituloPagina") != null ? request.getAttribute("tituloPagina") + " · " : "") %>Panel admin · Blossom</title>
    <link rel="icon" href="<%= ctx %>/img/favicon.svg" type="image/svg+xml">
    <link rel="stylesheet" href="<%= ctx %>/css/style.css">
</head>
<body class="admin-body">

<header class="admin-header">
    <div class="container admin-header-inner">
        <a class="logo" href="<%= ctx %>/admin">
            <img src="<%= ctx %>/img/logo.svg" alt="Logo de Blossom" width="44" height="44">
            <span>Blossom · Admin</span>
        </a>
        <nav class="admin-nav" aria-label="Navegación del panel admin">
            <a href="<%= ctx %>/admin"              class="<%= uri.endsWith("/admin") ? "activo" : "" %>">Panel</a>
            <a href="<%= ctx %>/admin/menu"          class="<%= uri.endsWith("/admin/menu") ? "activo" : "" %>">Menú</a>
            <a href="<%= ctx %>/admin/eventos"       class="<%= uri.endsWith("/admin/eventos") ? "activo" : "" %>">Eventos</a>
            <a href="<%= ctx %>/admin/checkin"       class="<%= uri.endsWith("/admin/checkin") ? "activo" : "" %>">Check-in</a>
            <a href="<%= ctx %>/admin/reservas"      class="<%= uri.endsWith("/admin/reservas") ? "activo" : "" %>">Reservas</a>
            <a href="<%= ctx %>/admin/cierres"       class="<%= uri.endsWith("/admin/cierres") ? "activo" : "" %>">Días cerrados</a>
            <a href="<%= ctx %>/admin/suscriptores"  class="<%= uri.endsWith("/admin/suscriptores") ? "activo" : "" %>">Suscriptores</a>
            <a href="<%= ctx %>/" target="_blank" rel="noopener">Ver sitio ↗</a>
            <a href="<%= ctx %>/admin/logout" class="boton-nav">Cerrar sesión</a>
        </nav>
    </div>
</header>

<main class="admin-main">
    <div class="container">
