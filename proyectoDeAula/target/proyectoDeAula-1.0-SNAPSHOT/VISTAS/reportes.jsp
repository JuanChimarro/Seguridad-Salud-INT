<%@page contentType="text/html" pageEncoding="UTF-8"%>
<%@taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core"%>

<!DOCTYPE html>
<html lang="es">
    <head>
        <meta charset="UTF-8">
        <title>Reportes - Instituto Nelson Torres</title>
        <meta name="viewport" content="width=device-width, initial-scale=1">
        
        <link href="${pageContext.request.contextPath}/bootstrap/css/bootstrap.min.css" rel="stylesheet"/>
        <link rel="stylesheet" href="https://cdnjs.cloudflare.com/ajax/libs/font-awesome/6.0.0/css/all.min.css">
        <script src="${pageContext.request.contextPath}/bootstrap/js/bootstrap.bundle.min.js"></script>
        
        <link href="${pageContext.request.contextPath}/css/main.css?v=3" rel="stylesheet"/>
    </head>

    <body>

        <div class="overlay">

            <nav class="navbar navbar-expand-lg navbar-dark bg-int-red shadow px-4 no-imprimir">
                <div class="container-fluid">
                    <a class="navbar-brand d-flex align-items-center gap-2" href="#">
                        <img src="${pageContext.request.contextPath}/img/INT.jpg" alt="Logo" width="45" height="45" class="rounded-circle border border-2 border-white bg-white">
                        <div class="d-flex flex-column">
                            <span class="fw-bold lh-1" style="font-size: 1.1rem;">SIGUES</span>
                            <small style="font-size: 0.75rem; opacity: 0.9;">Instituto Nelson Torres</small>
                        </div>
                    </a>
                    <div class="d-flex gap-2">
                        <span class="navbar-text text-white me-2 small">
                            Hola, ${sessionScope.usuario != null ? sessionScope.usuario.nombreApellido : 'Invitado'}
                        </span>
                        
                        <a href="${pageContext.request.contextPath}/navegacion?action=home" class="btn btn-outline-light btn-sm rounded-pill px-3">
                            <i class="fas fa-home me-1"></i> Inicio
                        </a>
                        <a href="${pageContext.request.contextPath}/navegacion?action=logout" class="btn btn-dark btn-sm rounded-pill px-3 border-0">
                            <i class="fas fa-sign-out-alt me-1"></i> Salir
                        </a>
                    </div>
                </div>
            </nav>

            <div class="container mt-5 mb-5 flex-grow-1">
                
                <div class="form-card">

                    <h3 class="fw-bold text-center mb-2 text-dark">Panel de Reportes</h3>
                    <p class="text-center text-muted mb-4 no-imprimir">Seleccione una categoría para generar el informe.</p>

                    <div class="row g-3 mb-5 no-imprimir justify-content-center">
                        
                        <div class="col-md-3">
                            <a href="${pageContext.request.contextPath}/navegacion?action=reporteIncidentes" class="text-decoration-none">
                                <div class="card card-menu h-100 shadow-sm text-center py-3">
                                    <div class="card-body">
                                        <div class="icon-circle mx-auto mb-3 text-int-red bg-light-gray">
                                            <i class="fas fa-exclamation-triangle"></i>
                                        </div>
                                        <h6 class="fw-bold text-dark">Incidentes</h6>
                                        <span class="small text-muted">Generar Listado</span>
                                    </div>
                                </div>
                            </a>
                        </div>

                        <div class="col-md-3">
                            <a href="${pageContext.request.contextPath}/navegacion?action=reporteBotiquines" class="text-decoration-none">
                                <div class="card card-menu h-100 shadow-sm text-center py-3">
                                    <div class="card-body">
                                        <div class="icon-circle mx-auto mb-3 text-int-red bg-light-gray">
                                            <i class="fas fa-medkit"></i>
                                        </div>
                                        <h6 class="fw-bold text-dark">Botiquines</h6>
                                        <span class="small text-muted">Generar Listado</span>
                                    </div>
                                </div>
                            </a>
                        </div>

                        <div class="col-md-3">
                            <a href="${pageContext.request.contextPath}/navegacion?action=reporteExtintores" class="text-decoration-none">
                                <div class="card card-menu h-100 shadow-sm text-center py-3">
                                    <div class="card-body">
                                        <div class="icon-circle mx-auto mb-3 text-int-red bg-light-gray">
                                            <i class="fas fa-fire-extinguisher"></i>
                                        </div>
                                        <h6 class="fw-bold text-dark">Extintores</h6>
                                        <span class="small text-muted">Generar Listado</span>
                                    </div>
                                </div>
                            </a>
                        </div>

                        <div class="col-md-3">
                            <a href="${pageContext.request.contextPath}/navegacion?action=reporteUsuarios" class="text-decoration-none">
                                <div class="card card-menu h-100 shadow-sm text-center py-3">
                                    <div class="card-body">
                                        <div class="icon-circle mx-auto mb-3 text-dark bg-light-gray">
                                            <i class="fas fa-users"></i>
                                        </div>
                                        <h6 class="fw-bold text-dark">Usuarios</h6>
                                        <span class="small text-muted">Generar Listado</span>
                                    </div>
                                </div>
                            </a>
                        </div>
                    </div>

                    <hr class="no-imprimir my-4">

                    <c:choose>
                        <%-- CASO 1: Si hay un tipo de reporte seleccionado --%>
                        <c:when test="${not empty tipoReporte and not empty listaReporte}">
                            
                            <div class="d-flex justify-content-between align-items-center mb-3">
                                <h5 class="fw-bold text-uppercase m-0">
                                    <i class="fas fa-table me-2 text-int-red no-imprimir"></i> Reporte de ${tipoReporte}
                                </h5>
                                <button onclick="window.print()" class="btn btn-int-black btn-sm no-imprimir shadow-sm">
                                    <i class="fas fa-print me-2"></i> Imprimir Reporte
                                </button>
                            </div>

                            <div class="table-responsive">
                                <table class="table table-bordered table-striped text-center align-middle">
                                    <thead class="text-white" style="background-color: #a81818;">
                                        <tr>
                                            <%-- CABECERAS DINÁMICAS --%>
                                            <c:choose>
                                                <c:when test="${tipoReporte == 'incidentes'}">
                                                    <th>ID</th><th>Tipo</th><th>Fecha</th><th>Hora</th><th>Lugar</th><th class="no-imprimir">Acción</th>
                                                </c:when>
                                                <c:when test="${tipoReporte == 'extintores'}">
                                                    <th>N°</th><th>Código</th><th>Ubicación</th><th>Custodio</th><th>Prox. Recarga</th><th class="no-imprimir">Acción</th>
                                                </c:when>
                                                <c:when test="${tipoReporte == 'botiquines'}">
                                                    <th>ID</th><th>Curso</th><th>Aula</th><th>Código</th><th>Tutor</th><th class="no-imprimir">Acción</th>
                                                </c:when>
                                                <c:when test="${tipoReporte == 'usuarios'}">
                                                    <th>ID</th><th>Usuario</th><th>Rol</th><th>Estado</th><th class="no-imprimir">Acción</th>
                                                </c:when>
                                            </c:choose>
                                        </tr>
                                    </thead>
                                    <tbody>
                                        <%-- CUERPO DE LA TABLA: Iteramos sobre la lista sin importar clases java --%>
                                        <c:forEach var="item" items="${listaReporte}">
                                            <tr>
                                                <c:choose>
                                                    <%-- FILAS INCIDENTES --%>
                                                    <c:when test="${tipoReporte == 'incidentes'}">
                                                        <td>${item.idIncidente}</td>
                                                        <td>${item.tipoIncidente}</td>
                                                        <td>${item.fecha}</td>
                                                        <td>${item.hora}</td>
                                                        <td>${item.lugar}</td>
                                                        <td class="no-imprimir">
                                                            <a href="navegacion?action=verDetalle&tipo=incidente&id=${item.idIncidente}" class="btn btn-sm btn-outline-dark border-0"><i class="fas fa-eye"></i></a>
                                                        </td>
                                                    </c:when>

                                                    <%-- FILAS EXTINTORES --%>
                                                    <c:when test="${tipoReporte == 'extintores'}">
                                                        <td>${item.nroExtintor}</td>
                                                        <td>${item.codigoInventario}</td>
                                                        <td>${item.ubicacionAula}</td>
                                                        <td>${item.nombreCustodio}</td>
                                                        <td class="${not empty item.fechaProximaRecarga ? 'text-danger fw-bold' : ''}">
                                                            ${item.fechaProximaRecarga}
                                                        </td>
                                                        <td class="no-imprimir">
                                                            <a href="navegacion?action=verDetalle&tipo=extintor&id=${item.idExtintor}" class="btn btn-sm btn-outline-dark border-0"><i class="fas fa-eye"></i></a>
                                                        </td>
                                                    </c:when>

                                                    <%-- FILAS BOTIQUINES --%>
                                                    <c:when test="${tipoReporte == 'botiquines'}">
                                                        <td>${item.idRegistro}</td>
                                                        <td>${item.cursoParalelo}</td>
                                                        <td>${item.aula}</td>
                                                        <td>${item.codigoBotiquin}</td>
                                                        <td>${item.recibeTutor}</td>
                                                        <td class="no-imprimir">
                                                            <a href="navegacion?action=verDetalle&tipo=botiquin&id=${item.idRegistro}" class="btn btn-sm btn-outline-dark border-0"><i class="fas fa-eye"></i></a>
                                                        </td>
                                                    </c:when>

                                                    <%-- FILAS USUARIOS --%>
                                                    <c:when test="${tipoReporte == 'usuarios'}">
                                                        <td>${item.idUsuario}</td>
                                                        <td>${item.usuario}</td>
                                                        <td><span class="badge bg-light text-dark border">${item.rol}</span></td>
                                                        <td>
                                                            <c:choose>
                                                                <c:when test="${item.estado == 'ACTIVO'}">
                                                                    <span class="text-success fw-bold small">ACTIVO</span>
                                                                </c:when>
                                                                <c:otherwise>
                                                                    <span class="text-danger fw-bold small">INACTIVO</span>
                                                                </c:otherwise>
                                                            </c:choose>
                                                        </td>
                                                        <td class="no-imprimir">
                                                            <a href="navegacion?action=verDetalle&tipo=usuario&id=${item.idUsuario}" class="btn btn-sm btn-outline-dark border-0"><i class="fas fa-edit"></i></a>
                                                        </td>
                                                    </c:when>
                                                </c:choose>
                                            </tr>
                                        </c:forEach>
                                    </tbody>
                                </table>
                            </div>
                        </c:when>
                        
                        <%-- CASO 2: Lista vacía pero reporte seleccionado --%>
                        <c:when test="${not empty tipoReporte and empty listaReporte}">
                            <div class="alert alert-warning text-center">
                                No se encontraron registros para <strong>${tipoReporte}</strong> en la base de datos.
                            </div>
                        </c:when>

                        <%-- CASO 3: Nada seleccionado (Estado inicial) --%>
                        <c:otherwise>
                            <div class="text-center py-5 text-muted no-imprimir">
                                <i class="fas fa-chart-pie fa-4x mb-3 opacity-25"></i>
                                <h5>Seleccione una categoría arriba para visualizar el reporte.</h5>
                            </div>
                        </c:otherwise>
                    </c:choose>

                </div> 
            </div>
        </div> 
    </body>
</html>