<%@page contentType="text/html" pageEncoding="UTF-8"%>
<%@taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>

<!DOCTYPE html>
<html lang="es">
    <head>
        <title>Home - Instituto Nelson Torres</title>
        <meta charset="UTF-8">
        <meta name="viewport" content="width=device-width, initial-scale=1">

        <link href="${pageContext.request.contextPath}/bootstrap/css/bootstrap.min.css" rel="stylesheet"/>
        <link rel="stylesheet" href="https://cdnjs.cloudflare.com/ajax/libs/font-awesome/6.0.0/css/all.min.css">
        <link href="${pageContext.request.contextPath}/css/main.css?v=2" rel="stylesheet" type="text/css"/>
        <script src="${pageContext.request.contextPath}/bootstrap/js/bootstrap.bundle.min.js"></script>
    </head>

    <body>
        <div class="overlay">

            <nav class="navbar navbar-expand-lg navbar-dark bg-int-red shadow px-4">
                <div class="container-fluid">
                    <a class="navbar-brand d-flex align-items-center gap-2" href="#">
                        <img src="${pageContext.request.contextPath}/img/INT.jpg" alt="INT" width="45" height="45" class="rounded-circle border border-2 border-white bg-white">
                        <div class="d-flex flex-column">
                            <span class="fw-bold lh-1" style="font-size: 1.1rem;">Sistema Institucional de Gestión de Seguridad y Riesgos</span>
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
                                <a href="${pageContext.request.contextPath}/navegacion?action=logout" class="btn btn-outline-light btn-sm rounded-pill px-3">
                                    <i class="fas fa-sign-out-alt me-1"></i> Salir
                                </a>
                            </li>
                        </ul>
                    </div>
                </div>
            </nav>

            <div class="container py-5 flex-grow-1">

                <c:if test="${param.msj == 'registro_ok'}">
                    <div class="alert alert-success alert-dismissible fade show shadow-sm" role="alert">
                        <i class="fas fa-check-circle me-2"></i> Usuario registrado correctamente.
                        <button type="button" class="btn-close" data-bs-dismiss="alert"></button>
                    </div>
                </c:if>

                <c:if test="${param.msj == 'delete_ok'}">
                    <div class="alert alert-warning alert-dismissible fade show shadow-sm" role="alert">
                        <i class="fas fa-trash-alt me-2"></i> Usuario eliminado correctamente.
                        <button type="button" class="btn-close" data-bs-dismiss="alert"></button>
                    </div>
                </c:if>

                <div class="row mb-5 text-center">
                    <div class="col-12">
                        <h2 class="fw-bold text-dark display-6">
                            Bienvenido, <c:out value="${sessionScope.usuario.nombreApellido}"/>
                        </h2>
                        <p class="text-muted lead">Panel de Control - SIGUES</p>
                        <span class="badge bg-danger">
                            <c:out value="${sessionScope.rol}"/>
                        </span>
                        <hr class="w-25 mx-auto bg-int-red mt-3" style="height: 4px; opacity: 1; border-radius: 2px;">
                    </div>
                </div>

                <div class="row g-4 justify-content-center">

                    <%-- ======================== ROL: ADMIN ======================== --%>
                    <c:if test="${sessionScope.rol == 'ADMIN'}">

                        <div class="col-12 col-md-6 col-lg-4">
                            <a href="${pageContext.request.contextPath}/navegacion?action=nuevoIncidente" class="text-decoration-none">
                                <div class="card card-menu h-100 shadow-sm p-3">
                                    <div class="d-flex align-items-center gap-3">
                                        <div class="text-int-red fs-2"><i class="fas fa-exclamation-triangle"></i></div>
                                        <div>
                                            <h5 class="fw-bold text-dark mb-0">Incidentes</h5>
                                            <small class="text-muted">Reportar novedades.</small>
                                        </div>
                                    </div>
                                </div>
                            </a>
                        </div>

                        <div class="col-12 col-md-6 col-lg-4">
                            <a href="${pageContext.request.contextPath}/navegacion?action=extintores" class="text-decoration-none">
                                <div class="card card-menu h-100 shadow-sm p-3">
                                    <div class="d-flex align-items-center gap-3">
                                        <div class="text-int-red fs-2"><i class="fas fa-fire-extinguisher"></i></div>
                                        <div>
                                            <h5 class="fw-bold text-dark mb-0">Extintores</h5>
                                            <small class="text-muted">Control de inventario.</small>
                                        </div>
                                    </div>
                                </div>
                            </a>
                        </div>

                        <div class="col-12 col-md-6 col-lg-4">
                            <a href="${pageContext.request.contextPath}/navegacion?action=botiquinEstudiante" class="text-decoration-none">
                                <div class="card card-menu h-100 shadow-sm p-3">
                                    <div class="d-flex align-items-center gap-3">
                                        <div class="text-int-red fs-2"><i class="fas fa-medkit"></i></div>
                                        <div>
                                            <h5 class="fw-bold text-dark mb-0">Botiquines</h5>
                                            <small class="text-muted">Gestión de insumos.</small>
                                        </div>
                                    </div>
                                </div>
                            </a>
                        </div>

                        <div class="col-12 col-md-6 col-lg-4">
                            <a href="${pageContext.request.contextPath}/navegacion?action=irBuscarAdmin" class="text-decoration-none">
                                <div class="card card-menu h-100 shadow-sm p-3">
                                    <div class="d-flex align-items-center gap-3">
                                        <div class="text-dark fs-2"><i class="fas fa-search"></i></div>
                                        <div>
                                            <h5 class="fw-bold text-dark mb-0">Buscador</h5>
                                            <small class="text-muted">Consultar registros.</small>
                                        </div>
                                    </div>
                                </div>
                            </a>
                        </div>

                       

                        <div class="col-12 col-md-6 col-lg-4">
                            <a href="${pageContext.request.contextPath}/navegacion?action=irRegistro" class="text-decoration-none">
                                <div class="card card-menu h-100 shadow-sm p-3">
                                    <div class="d-flex align-items-center gap-3">
                                        <div class="text-dark fs-2"><i class="fas fa-user-plus"></i></div>
                                        <div>
                                            <h5 class="fw-bold text-dark mb-0">Usuarios</h5>
                                            <small class="text-muted">Registrar personal.</small>
                                        </div>
                                    </div>
                                </div>
                            </a>
                        </div>
                    </c:if>
                    <%-- ======================== ROL: DOCENTE ======================== --%>
                    <c:if test="${sessionScope.rol == 'DOCENTE'}">

                        <div class="col-md-6">
                            <a href="${pageContext.request.contextPath}/navegacion?action=nuevoIncidente" class="text-decoration-none">
                                <div class="card card-menu h-100 border-0 shadow bg-white">
                                    <div class="card-body text-center p-5">
                                        <div class="mb-4 text-int-red display-4"><i class="fas fa-exclamation-circle"></i></div>
                                        <h3 class="fw-bold text-dark">Reportar Incidente</h3>
                                        <p class="text-muted">Notificar novedad en el campus.</p>
                                        <button class="btn btn-danger btn-lg mt-3 w-75 rounded-pill shadow-sm bg-int-red border-0">
                                            Reportar
                                        </button>
                                    </div>
                                </div>
                            </a>
                        </div>

                        <div class="col-md-6">
                            <a href="${pageContext.request.contextPath}/navegacion?action=extintores" class="text-decoration-none">
                                <div class="card card-menu h-100 border-0 shadow bg-white">
                                    <div class="card-body text-center p-5">
                                        <div class="mb-4 text-dark display-4"><i class="fas fa-fire-extinguisher"></i></div>
                                        <h3 class="fw-bold text-dark">Extintores</h3>
                                        <p class="text-muted">Revisar estado de equipos.</p>
                                        <button class="btn btn-dark btn-lg mt-3 w-75 rounded-pill shadow-sm">
                                            Acceder
                                        </button>
                                    </div>
                                </div>
                            </a>
                        </div>

                    </c:if>
                    <%-- ======================== ROL: ESTUDIANTE ======================== --%>
                    <c:if test="${sessionScope.rol == 'ESTUDIANTE'}">

                        <div class="col-md-6">
                            <a href="${pageContext.request.contextPath}/navegacion?action=botiquinEstudiante" class="text-decoration-none">
                                <div class="card card-menu h-100 border-0 shadow bg-white">
                                    <div class="card-body text-center p-5">
                                        <div class="mb-4 text-dark display-4"><i class="fas fa-briefcase-medical"></i></div>
                                        <h3 class="fw-bold text-dark">Gestión de Botiquín</h3>
                                        <p class="text-muted">Control de insumos del curso.</p>
                                        <button class="btn btn-dark btn-lg mt-3 w-75 rounded-pill shadow-sm">
                                            Acceder
                                        </button>
                                    </div>
                                </div>
                            </a>
                        </div>

                        <div class="col-md-6">
                            <a href="${pageContext.request.contextPath}/navegacion?action=nuevoIncidente" class="text-decoration-none">
                                <div class="card card-menu h-100 border-0 shadow bg-white">
                                    <div class="card-body text-center p-5">
                                        <div class="mb-4 text-int-red display-4"><i class="fas fa-exclamation-circle"></i></div>
                                        <h3 class="fw-bold text-dark">Reportar Incidente</h3>
                                        <p class="text-muted">Notificar novedad en el campus.</p>
                                        <button class="btn btn-danger btn-lg mt-3 w-75 rounded-pill shadow-sm bg-int-red border-0">
                                            Reportar
                                        </button>
                                    </div>
                                </div>
                            </a>
                        </div>

                    </c:if>

                </div>
            </div>

            <footer class="text-center py-4 text-secondary small mt-auto">
                Instituto Tecnológico Superior Nelson Torres &copy; 2026
            </footer>

        </div> 
    </body>
</html>