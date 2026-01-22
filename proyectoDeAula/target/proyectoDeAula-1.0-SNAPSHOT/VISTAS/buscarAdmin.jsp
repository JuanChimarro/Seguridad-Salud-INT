<%@page contentType="text/html" pageEncoding="UTF-8"%>
<%@taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>

<!DOCTYPE html>
<html lang="es">
    <head>
        <meta charset="UTF-8">
        <title>Administración - Buscador</title>
        <meta name="viewport" content="width=device-width, initial-scale=1">

        <link href="${pageContext.request.contextPath}/bootstrap/css/bootstrap.min.css" rel="stylesheet">
        <link rel="stylesheet" href="https://cdnjs.cloudflare.com/ajax/libs/font-awesome/6.0.0/css/all.min.css">
        <script src="${pageContext.request.contextPath}/bootstrap/js/bootstrap.bundle.min.js"></script>

        <link href="${pageContext.request.contextPath}/css/main.css?v=3" rel="stylesheet"/>
        <script src="${pageContext.request.contextPath}/js/funcionesUsuario.js?v=2.0"></script>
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

                <div class="d-flex justify-content-between align-items-center mb-4">
                    <h3 class="fw-bold text-dark m-0 text-uppercase">
                        <i class="fas fa-folder-open text-int-red me-2"></i>
                        Gestión de <c:out value="${tipoSeleccionado}" default="REGISTROS"/>
                    </h3>
                </div>

                <c:if test="${param.msj == 'delete_ok'}">
                    <div class="alert alert-warning alert-dismissible fade show shadow-sm" role="alert">
                        <i class="fas fa-trash-alt me-2"></i> Registro eliminado correctamente.
                        <button type="button" class="btn-close" data-bs-dismiss="alert"></button>
                    </div>
                </c:if>

                <c:if test="${param.msj == 'registro_ok'}">
                    <div class="alert alert-success alert-dismissible fade show shadow-sm" role="alert">
                        <i class="fas fa-check-circle me-2"></i> Operación realizada correctamente.
                        <button type="button" class="btn-close" data-bs-dismiss="alert"></button>
                    </div>
                </c:if>

                <div class="card p-4 mb-4 shadow-sm border-0 rounded-3 bg-white">
                    <form action="${pageContext.request.contextPath}/navegacion" method="POST" class="row g-2" id="searchForm">
                        <input type="hidden" name="action" value="realizarBusqueda">

                        <div class="col-md-3">
                            <select name="tipo" id="tipoSelect" class="form-select select-buscador" onchange="configurarBuscador(); this.form.submit()">
                                <option value="incidente" ${tipoSeleccionado == 'incidente' ? 'selected' : ''}>Incidentes</option>
                                <option value="extintor" ${tipoSeleccionado == 'extintor' ? 'selected' : ''}>Extintores</option>
                                <option value="botiquin" ${tipoSeleccionado == 'botiquin' ? 'selected' : ''}>Botiquines</option>
                                <option value="usuario" ${tipoSeleccionado == 'usuario' ? 'selected' : ''}>Usuarios</option>
                            </select>
                        </div>

                        <div class="col-md-7">
                            <div class="input-group">
                                <span class="input-group-text bg-white border-end-0"><i class="fas fa-search text-muted"></i></span>
                                <input type="text" name="criterio" id="criterioInput" class="form-control border-start-0 ps-0" placeholder="Buscar..." value="${criterioBuscado}">
                            </div>
                        </div>
                        <div class="col-md-2">
                            <button type="submit" class="btn btn-primary w-100 fw-bold btn-buscar">Buscar</button>
                        </div>
                        <div class="text-muted mt-1 small fst-italic ps-2" id="textoAyuda"></div>
                    </form>
                </div>

                <div class="table-responsive shadow border rounded-3 bg-white">
                    <table class="table table-hover align-middle mb-0" style="table-layout: fixed;">

                        <thead class="thead-int">
                            <tr class="text-center align-middle">
                                <%-- CAMBIO: Columna fija de conteo --%>
                                <th style="width: 5%;">#</th>

                                <c:choose>
                                    <c:when test="${tipoSeleccionado == 'usuario'}">
                                        <%-- Se quitó ID --%>
                                        <th class="text-start" style="width: 25%;">Nombre y Apellido</th>
                                        <th style="width: 15%;">Cédula</th>
                                        <th class="text-start" style="width: 22%;">Correo</th>
                                        <th style="width: 10%;">Rol</th>
                                        <th style="width: 10%;">Estado</th>
                                        <th style="width: 10%;">Acciones</th>
                                    </c:when>
                                    <c:when test="${tipoSeleccionado == 'incidente'}">
                                        <%-- Se quitó ID --%>
                                        <th style="width: 15%;">Tipo</th>
                                        <th class="text-start">Lugar / Descripción</th>
                                        <th style="width: 15%;">Fecha</th>
                                        <th style="width: 10%;">Acciones</th>
                                    </c:when>
                                    <c:when test="${tipoSeleccionado == 'extintor'}">
                                        <%-- Se quitó Nro --%>
                                        <th style="width: 15%;">Código</th>
                                        <th class="text-start">Ubicación</th>
                                        <th style="width: 15%;">Recarga</th>
                                        <th style="width: 10%;">Acciones</th>
                                    </c:when>
                                    <c:when test="${tipoSeleccionado == 'botiquin'}">
                                        <%-- Se quitó Reg --%>
                                        <th style="width: 20%;">Curso</th>
                                        <th style="width: 15%;">Aula</th>
                                        <th class="text-start">Tutor</th>
                                        <th style="width: 10%;">Acciones</th>
                                    </c:when>
                                </c:choose>
                            </tr>
                        </thead>

                        <tbody class="bg-white">
                            <c:choose>
                                <c:when test="${not empty lista}">
                                    <%-- CAMBIO: Agregado varStatus="status" --%>
                                    <c:forEach var="item" items="${lista}" varStatus="status">
                                        <tr>
                                            <%-- CAMBIO: Imprimir el contador (1, 2, 3...) --%>
                                            <td class="text-center fw-bold text-muted">${status.count}</td>

                                            <%-- ============ FILA USUARIO ============ --%>
                                            <c:if test="${tipoSeleccionado == 'usuario'}">
                                                <td class="text-start fw-bold text-dark">${item.nombreApellido}</td>
                                                <td class="text-center">${item.cedula}</td>
                                                <td class="text-start text-muted small">${item.correoInstituto}</td>
                                                <td class="text-center"><span class="badge bg-light text-dark border">${item.rolUsuario}</span></td>
                                                <td class="text-center">
                                                    <c:choose>
                                                        <c:when test="${item.estadoUsuario == 'ACTIVO'}"><span class="badge bg-success bg-opacity-75">ACTIVO</span></c:when>
                                                        <c:otherwise><span class="badge bg-danger">INACTIVO</span></c:otherwise>
                                                    </c:choose>
                                                </td>
                                                <td class="text-center">
                                                    <a href="${pageContext.request.contextPath}/navegacion?action=verDetalle&tipo=usuario&id=${item.idUsuario}" class="btn btn-outline-primary btn-action-sm border-0" title="Editar"><i class="fas fa-edit"></i></a>
                                                    <button type="button" onclick="confirmarEliminarUsuario(${item.idUsuario})" class="btn btn-outline-danger btn-action-sm border-0" title="Eliminar">
                                                        <i class="fas fa-trash-alt"></i>
                                                    </button>
                                                </td>
                                            </c:if>

                                            <%-- ============ FILA INCIDENTE ============ --%>
                                            <c:if test="${tipoSeleccionado == 'incidente'}">
                                                <td class="text-center"><span class="badge bg-warning text-dark">${item.tipoIncidente}</span></td>
                                                <td class="text-start text-truncate">${item.lugar}</td>
                                                <td class="text-center small">${item.fecha}</td>
                                                <td class="text-center">
                                                    <a href="${pageContext.request.contextPath}/navegacion?action=verDetalle&tipo=incidente&id=${item.idIncidente}" class="btn btn-outline-primary btn-action-sm border-0" title="Editar"><i class="fas fa-edit"></i></a>
                                                    <button type="button" onclick="confirmarEliminarIncidente(${item.idIncidente})" class="btn btn-outline-danger btn-action-sm border-0" title="Eliminar">
                                                        <i class="fas fa-trash-alt"></i>
                                                    </button>
                                                </td>
                                            </c:if>

                                            <%-- ============ FILA EXTINTOR ============ --%>
                                            <c:if test="${tipoSeleccionado == 'extintor'}">
                                                <td class="text-center"><span class="badge bg-danger bg-opacity-75">${item.codigoInventario}</span></td>
                                                <td class="text-start">${item.ubicacionAula}</td>
                                                <td class="text-center small">${item.fechaProximaRecarga}</td>
                                                <td class="text-center">
                                                    <a href="${pageContext.request.contextPath}/navegacion?action=verDetalle&tipo=extintor&id=${item.idExtintor}" class="btn btn-outline-primary btn-action-sm border-0" title="Editar"><i class="fas fa-edit"></i></a>
                                                    <button type="button" onclick="confirmarEliminarExtintor(${item.idExtintor})" class="btn btn-outline-danger btn-action-sm border-0" title="Eliminar">
                                                        <i class="fas fa-trash-alt"></i>
                                                    </button>
                                                </td>
                                            </c:if>

                                            <%-- ============ FILA BOTIQUIN ============ --%>
                                            <c:if test="${tipoSeleccionado == 'botiquin'}">
                                                <td class="text-center">${item.cursoParalelo}</td>
                                                <td class="text-center">Aula ${item.aula}</td>
                                                <td class="text-start small text-truncate">${item.recibeTutor}</td>
                                                <td class="text-center">
                                                    <a href="${pageContext.request.contextPath}/navegacion?action=verDetalle&tipo=botiquin&id=${item.idBotiquinRegistro}" class="btn btn-outline-primary btn-action-sm border-0" title="Editar"><i class="fas fa-edit"></i></a>
                                                    <button type="button" onclick="confirmarEliminarBotiquin(${item.idBotiquinRegistro})" class="btn btn-outline-danger btn-action-sm border-0" title="Eliminar">
                                                        <i class="fas fa-trash-alt"></i>
                                                    </button>
                                                </td>
                                            </c:if>
                                        </tr>
                                    </c:forEach>
                                </c:when>
                                <c:otherwise>
                                    <tr>
                                        <td colspan="7" class="text-center py-5">
                                            <div class="text-muted opacity-50">
                                                <i class="fas fa-folder-open fa-3x mb-3"></i>
                                                <h5>No se encontraron registros</h5>
                                                <p class="small">Intenta con otra búsqueda o selecciona otra categoría.</p>
                                            </div>
                                        </td>
                                    </tr>
                                </c:otherwise>
                            </c:choose>
                        </tbody>
                    </table>
                </div>
            </div>

        </div> 
    </body>
</html>