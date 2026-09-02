<%@ page pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!DOCTYPE html>
<html lang="es">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <meta name="robots" content="noindex, nofollow">
    <title>Ingresar · Panel admin · Blossom</title>
    <link rel="icon" href="<%= request.getContextPath() %>/img/favicon.svg" type="image/svg+xml">
    <link rel="stylesheet" href="<%= request.getContextPath() %>/css/style.css">
</head>
<body class="admin-body">
<main class="admin-login">
    <div class="admin-login-caja">
        <a class="logo" href="<%= request.getContextPath() %>/">
            <img src="<%= request.getContextPath() %>/img/logo.svg" alt="Logo de Blossom" width="40" height="40">
            <span>Blossom</span>
        </a>
        <h1>Panel administrativo</h1>
        <p class="seccion-lead">Ingresá con tu usuario para gestionar el menú, los eventos y las reservas.</p>

        <c:if test="${not empty error}">
            <p class="mensaje-error">${error}</p>
        </c:if>

        <form method="post" action="<%= request.getContextPath() %>/admin/login">
            <label for="usuario">Usuario</label>
            <input type="text" id="usuario" name="usuario" required autofocus>

            <label for="password">Contraseña</label>
            <input type="password" id="password" name="password" required>

            <button type="submit" class="boton">Ingresar</button>
        </form>
    </div>
</main>
</body>
</html>