<%-- 
    Document   : index
    Created on : 8/12/2025, 03:11:59 PM
    Author     : mg846
--%>

<%@page contentType="text/html" pageEncoding="UTF-8"%>
<%@taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>

<!DOCTYPE html>
<html lang="es">
    <head>
        <meta charset="UTF-8">
        <title>Inicio de Sesión - SIGUES</title>
        <meta name="viewport" content="width=device-width, initial-scale=1">

        <link href="${pageContext.request.contextPath}/bootstrap/css/bootstrap.min.css" rel="stylesheet"/>
        <link rel="stylesheet" href="https://cdnjs.cloudflare.com/ajax/libs/font-awesome/6.0.0/css/all.min.css">
        <script src="${pageContext.request.contextPath}/bootstrap/js/bootstrap.bundle.min.js"></script>

        <link href="${pageContext.request.contextPath}/css/main.css?v=3" rel="stylesheet"/>
    </head>

    <body>

        <div class="overlay d-flex justify-content-center align-items-center">

            <div class="form-card shadow-lg p-4 p-md-5" style="width: 100%; max-width: 420px; border-top: 5px solid #E00000;">

                <div class="text-center mb-4">
                    <img src="${pageContext.request.contextPath}/img/INT.jpg" class="rounded-circle border border-3 border-light shadow-sm"
                         style="width: 110px; height: 110px; object-fit: cover;">

                    <h3 class="fw-bold mt-3 mb-1 text-dark">Bienvenido</h3>
                    <p class="text-muted small">Sistema Integrado de Gestión</p>
                </div>

                <c:if test="${not empty alerta}">
                    <div class="alert alert-danger text-center shadow-sm border-0 border-start border-danger border-4 small py-2" role="alert">
                        <i class="fas fa-exclamation-circle me-1"></i> ${alerta}
                    </div>
                </c:if>

                <c:if test="${param.registro == 'exito'}">
                    <div class="alert alert-success text-center shadow-sm border-0 border-start border-success border-4 small py-2" role="alert">
                        <i class="fas fa-check-circle me-1"></i> ¡Registro exitoso!<br>Ingresa con tus credenciales.
                    </div>
                </c:if>

                <form action="login" method="POST">
                    <input type="hidden" name="action" value="login">

                    <div class="form-floating mb-3">
                        <input type="email" class="form-control" name="usuario" id="floatingInput" placeholder="name@example.com" required>
                        <label for="floatingInput" class="text-muted"><i class="fas fa-envelope me-2"></i>Correo Institucional</label>
                    </div>

                    <div class="form-floating mb-4">
                        <input type="password" class="form-control" name="password" id="floatingPassword" placeholder="Password" required>
                        <label for="floatingPassword" class="text-muted"><i class="fas fa-lock me-2"></i>Contraseña</label>
                    </div>

                    <button class="btn-save-custom shadow w-100 py-3" type="submit" style="border-radius: 50px;">
                        INGRESAR <i class="fas fa-arrow-right ms-2"></i>
                    </button>

                    <div class="text-center mt-4">
                        <small class="text-muted">Instituto Tecnológico Superior Nelson Torres &copy; 2026</small>
                    </div>
                </form>

            </div>

        </div>

    </body>
</html>