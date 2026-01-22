<%@page contentType="text/html" pageEncoding="UTF-8"%>
<%@taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>

<!DOCTYPE html>
<html lang="es">
    <head>
        <meta charset="UTF-8">
        <title>Registrar Usuario - INT</title>
        <meta name="viewport" content="width=device-width, initial-scale=1">
        
        <link href="${pageContext.request.contextPath}/bootstrap/css/bootstrap.min.css" rel="stylesheet">
        <link rel="stylesheet" href="https://cdnjs.cloudflare.com/ajax/libs/font-awesome/6.0.0/css/all.min.css">
        <script src="${pageContext.request.contextPath}/bootstrap/js/bootstrap.bundle.min.js"></script>
        
        <link href="${pageContext.request.contextPath}/css/main.css?v=3" rel="stylesheet"/>
    </head>
    
    <body>

        <div class="overlay">

            <nav class="navbar navbar-expand-lg navbar-dark bg-int-red shadow px-4">
                <div class="container-fluid">
                    <a class="navbar-brand d-flex align-items-center gap-2" href="#">
                        <img src="${pageContext.request.contextPath}/img/INT.jpg" alt="INT" width="45" height="45" class="rounded-circle border border-2 border-white bg-white">
                        <div class="d-flex flex-column">
                            <span class="fw-bold lh-1" style="font-size: 1.1rem;">SIGUES</span>
                            <small style="font-size: 0.75rem; opacity: 0.9;">Instituto Nelson Torres</small>
                        </div>
                    </a>

                    <button class="navbar-toggler" type="button" data-bs-toggle="collapse" data-bs-target="#navbarContent">
                        <span class="navbar-toggler-icon"></span>
                    </button>

                    <div class="collapse navbar-collapse justify-content-end" id="navbarContent">
                        <ul class="navbar-nav align-items-center gap-3">
                            <li class="nav-item text-white text-end d-none d-lg-block">
                                <div class="fw-bold">
                                    <c:out value="${sessionScope.usuario.nombreApellido}" default="Usuario"/>
                                </div>
                                <span class="badge bg-white text-dark fw-bold" style="font-size: 0.7rem;">
                                    <c:out value="${sessionScope.rol}" default="INVITADO"/>
                                </span>
                            </li>
                            <li class="nav-item">
                                <a href="${pageContext.request.contextPath}/navegacion?action=home" class="btn btn-outline-light btn-sm rounded-pill px-3 me-2">
                                    <i class="fas fa-home me-1"></i> Inicio
                                </a>
                                <a href="${pageContext.request.contextPath}/navegacion?action=logout" class="btn btn-dark btn-sm rounded-pill px-3 border-0">
                                    <i class="fas fa-sign-out-alt me-1"></i> Salir
                                </a>
                            </li>
                        </ul>
                    </div>
                </div>
            </nav>

            <div class="container mt-5 mb-5 flex-grow-1">
                <div class="row justify-content-center">
                    <div class="col-lg-8 col-md-10">
                        
                        <div class="form-card">

                            <div class="text-center mb-4">
                                <h2 class="fw-bold text-dark">
                                    <i class="fas fa-user-plus text-int-red me-2"></i>
                                    Registrar Nuevo Usuario
                                </h2>
                                <p class="text-muted">Complete los datos para crear una nueva cuenta en el sistema.</p>
                            </div>

                            <c:if test="${not empty error}">
                                <div class="alert alert-danger text-center shadow-sm border-0 border-start border-danger border-4">
                                    <i class="fas fa-exclamation-circle me-2"></i> <c:out value="${error}"/>
                                </div>
                            </c:if>

                            <form action="${pageContext.request.contextPath}/RegistroServlet" method="POST">                      
                                <h6 class="section-title"><i class="fas fa-id-card me-2"></i>1. Información Personal</h6>
                                <div class="row g-3 mb-4">
                                    <div class="col-md-12">
                                        <label class="form-label fw-bold small">Nombres y Apellidos</label>
                                        <input type="text" name="nombreApellido" class="form-control" placeholder="Ej: Michael Enrique Garcia Tocain" required>
                                    </div>
                                    <div class="col-md-6">
                                        <label class="form-label fw-bold small">Cédula de Identidad</label>
                                        <input type="text" name="cedula" class="form-control" placeholder="Ej: 1712345678" required>
                                    </div>
                                    <div class="col-md-6">
                                        <label class="form-label fw-bold small">Carrera</label>
                                        <select name="carrera" class="form-select" required>
                                            <option value="" disabled selected>Seleccione...</option>
                                            <option value="desarrolloSoftware">Desarrollo de Software</option>
                                            <option value="diseñoGrafico">Diseño Gráfico y Multimedia</option>
                                            <option value="administración">Administración</option>
                                            <option value="inteligenciaArtificial">Inteligencia Artificial</option>
                                            <option value="contabilidadAsesoria">Contabilidad y Asesoría Tributaria</option>
                                            <option value="economiaPopular">Economía Popular y Solidaria, MYPES</option>
                                        </select>
                                    </div>
                                </div>

                                <h6 class="section-title"><i class="fas fa-shield-alt me-2"></i>2. Cuenta y Seguridad</h6>
                                <div class="row g-3">
                                    <div class="col-md-12">
                                        <label class="form-label fw-bold small">Correo Institucional (Usuario)</label>
                                        <div class="input-group">
                                            <span class="input-group-text bg-light"><i class="fas fa-envelope text-muted"></i></span>
                                            <input type="text" name="correoInstituto" class="form-control" placeholder="nombre.apellido@intsuperior.edu.ec" required>
                                        </div>
                                        <div class="form-text text-muted small ps-1">Este correo se usará como nombre de usuario para el acceso.</div>
                                    </div>

                                    <div class="col-md-6">
                                        <label class="form-label fw-bold small">Contraseña</label>
                                        <div class="input-group">
                                            <span class="input-group-text bg-light"><i class="fas fa-lock text-muted"></i></span>
                                            <input type="password" name="password" class="form-control" placeholder="********" required>
                                        </div>
                                    </div>

                                    <div class="col-md-6">
                                        <label class="form-label fw-bold small">Rol en el Sistema</label>
                                        <select name="rolUsuario" class="form-select" required>
                                            <option value="" disabled selected>Seleccione Rol...</option>
                                            <option value="ESTUDIANTE">ESTUDIANTE</option>
                                            <option value="DOCENTE">DOCENTE</option>
                                            <option value="ADMIN">ADMINISTRADOR</option>
                                        </select>   
                                    </div>
                                </div>

                                <hr class="my-4">

                                <div class="row justify-content-center">
                                    <div class="col-md-6 d-grid mb-2 mb-md-0">
                                        <button type="submit" class="btn-save-custom shadow">
                                            <i class="fas fa-save me-2"></i> Guardar Usuario
                                        </button>
                                    </div>
                                    <div class="col-md-4 d-grid">
                                        <a href="${pageContext.request.contextPath}/navegacion?action=home" class="btn btn-outline-dark rounded-pill fw-bold" style="padding: 12px;">
                                            Cancelar
                                        </a>
                                    </div>
                                </div>

                            </form>
                        </div> 
                    </div>
                </div>
            </div>

        </div> 
    </body>
</html>