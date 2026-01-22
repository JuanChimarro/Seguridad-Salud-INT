<%@page contentType="text/html" pageEncoding="UTF-8"%>
<%@taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>

<!DOCTYPE html>
<html lang="es">
    <head>
        <meta charset="UTF-8">
        <title>Gestión de Botiquín - INT</title>
        <link href="${pageContext.request.contextPath}/bootstrap/css/bootstrap.min.css" rel="stylesheet"/>
        <link rel="stylesheet" href="https://cdnjs.cloudflare.com/ajax/libs/font-awesome/6.0.0/css/all.min.css">
        <link href="${pageContext.request.contextPath}/css/main.css?v=4" rel="stylesheet"/>
        <script src="${pageContext.request.contextPath}/bootstrap/js/bootstrap.bundle.min.js"></script>

        <script src="${pageContext.request.contextPath}/js/funcionesBotiquin.js?v=SOLUCION_DEFINITIVA"></script>    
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

            <div class="container mt-5 mb-5 flex-grow-1">
                <div class="row justify-content-center">
                    <div class="col-12"> 

                        <c:if test="${not empty mensaje}">
                            <div class="alert alert-${tipoAlerta} alert-dismissible fade show shadow-sm mb-4" role="alert">
                                <div class="d-flex align-items-center">
                                    <c:choose>
                                        <c:when test="${tipoAlerta == 'success'}"><i class="fas fa-check-circle fa-2x me-3"></i></c:when>
                                        <c:when test="${tipoAlerta == 'danger'}"><i class="fas fa-exclamation-triangle fa-2x me-3"></i></c:when>
                                        <c:otherwise><i class="fas fa-info-circle fa-2x me-3"></i></c:otherwise>
                                    </c:choose>
                                    <div>
                                        <h5 class="alert-heading fw-bold mb-1">
                                            <c:if test="${tipoAlerta == 'success'}">¡Excelente!</c:if>
                                            <c:if test="${tipoAlerta == 'danger'}">¡Error!</c:if>
                                            <c:if test="${tipoAlerta == 'warning'}">Atención</c:if>
                                            </h5>
                                            <p class="mb-0">${mensaje}</p>
                                    </div>
                                </div>
                                <button type="button" class="btn-close" data-bs-dismiss="alert" aria-label="Close"></button>
                            </div>
                        </c:if>

                        <div class="form-card">
                            <div class="d-flex justify-content-between align-items-center mb-4">
                                <h2 class="fw-bold m-0 text-dark" id="tituloFormulario">
                                    <i class="fas fa-medkit text-int-red me-2"></i> 
                                    Inventario de Insumos Médicos
                                </h2>

                                <c:if test="${isAdmin}">
                                    <div id="btn-editar-container">
                                        <button type="button" class="btn btn-warning btn-sm fw-bold shadow-sm" onclick="habilitarEdicionAdmin()">
                                            <i class="fas fa-edit me-1"></i> Editar Catálogo
                                        </button>
                                    </div>
                                    <button id="btn-agregar-item" type="button" class="btn btn-success btn-sm fw-bold shadow-sm" style="display:none;" data-bs-toggle="modal" data-bs-target="#modalNuevoItem">
                                        <i class="fas fa-plus me-1"></i> Agregar Nuevo Insumo
                                    </button>
                                </c:if>
                            </div>

                            <form id="formBotiquin" action="${pageContext.request.contextPath}/BotiquinServlet" method="POST" enctype="multipart/form-data" novalidate onsubmit="return validarFormulario()">
                                <input type="hidden" name="tipoGuardado" id="tipoGuardado" value="REGISTRO_NORMAL">

                                <div id="header-registro">
                                    <h6 class="section-title"><i class="fas fa-school me-2"></i>1. Datos del Aula</h6>
                                    <div class="row g-3 mb-4">
                                        <div class="col-md-4">       
                                            <label class="form-label fw-bold small">Curso y Paralelo</label>
                                            <input type="text" name="cursoParalelo" class="form-control" placeholder="Ej: Primero H" required>
                                        </div>
                                        <div class="col-md-4">
                                            <label class="form-label fw-bold small">Nro. de Aula</label>
                                            <input type="number" name="aula" class="form-control" placeholder="Ej: 33" required>
                                        </div>
                                        <div class="col-md-4">
                                            <label class="form-label fw-bold small">Código Botiquín</label>
                                            <input type="text" name="codigoBotiquin" class="form-control" placeholder="Ej: BOT-01" required>
                                        </div>
                                    </div>
                                </div>

                                <h6 class="section-title"><i class="fas fa-list-alt me-2"></i>2. Detalle de Insumos</h6>
                                <div class="table-responsive">
                                    <table class="table table-bordered table-hover align-middle">
                                        <thead class="table-light">
                                            <tr class="text-center text-uppercase small fw-bold">
                                                <th style="width: 25%;">Insumo Médico</th>
                                                <th style="width: 15%;">Presentación</th>
                                                <th style="width: 8%;">Req.</th>
                                                <th>Cant. Adquirida</th>
                                                <th>Consumo</th>
                                                <th>Saldo</th>
                                                <th>Fecha Expiración</th>
                                                <th class="columna-accion" style="display:none;">Acción</th>
                                            </tr>
                                        </thead>
                                        <tbody>
                                            <c:choose>
                                                <c:when test="${not empty listaCatalogo}">
                                                    <c:forEach var="item" items="${listaCatalogo}">
                                                        <tr>
                                                            <td class="bg-light p-1">
                                                                <input type="text" name="nombreItem_${item.idBotiquinItem}" value="${item.insumoMedico}" class="input-transparente campo-admin text-start ps-2" readonly>
                                                            </td>
                                                            <td class="bg-light p-1">
                                                                <input type="text" name="presentacion_${item.idBotiquinItem}" value="${item.presentacion}" class="input-transparente campo-admin" readonly>
                                                            </td>
                                                            <td class="bg-light p-1 text-center">
                                                                <input type="number" name="req_${item.idBotiquinItem}" value="${item.cantidadRequerida}" class="input-transparente campo-admin" readonly>
                                                            </td>
                                                            <td class="p-1"><input type="number" name="adquirida_${item.idBotiquinItem}" class="table-input campo-estudiante" oninput="calcularSaldo(this)" required></td>
                                                            <td class="p-1"><input type="number" name="consumo_${item.idBotiquinItem}" class="table-input campo-estudiante" oninput="calcularSaldo(this)" value="0"></td>
                                                            <td class="p-1"><input type="number" name="saldo_${item.idBotiquinItem}" class="table-input bg-light campo-estudiante" readonly></td>
                                                            <td class="p-1"><input type="date" name="vence_${item.idBotiquinItem}" class="table-input campo-estudiante" required></td>

                                                            <td class="p-1 text-center columna-accion" style="display:none;">
                                                                <button type="button" class="btn btn-danger btn-sm" onclick="eliminarFila(this, ${item.idBotiquinItem})" title="Eliminar ítem">
                                                                    <i class="fas fa-trash"></i>
                                                                </button>
                                                            </td>
                                                        </tr>
                                                    </c:forEach>
                                                </c:when>
                                                <c:otherwise>
                                                    <tr>
                                                        <td colspan="8" class="text-danger fw-bold text-center py-4">
                                                            <i class="fas fa-exclamation-circle me-2"></i> No se pudo cargar el catálogo porque está vacío. 
                                                            <c:if test="${isAdmin}">
                                                                <br><a href="#" data-bs-toggle="modal" data-bs-target="#modalNuevoItem" class="fw-bold text-decoration-underline">Haga clic aquí para agregar el primer ítem.</a>
                                                            </c:if>
                                                        </td>
                                                    </tr>
                                                </c:otherwise>
                                            </c:choose>
                                        </tbody>
                                    </table>
                                </div>

                                <div id="footer-registro">
                                    <h6 class="section-title mt-4"><i class="fas fa-user-check me-2"></i>3. Responsables y Evidencia</h6>
                                    <div class="row g-3">
                                        <div class="col-md-6">
                                            <label class="form-label fw-bold small">Recibe conforme (Tutor de curso)</label>
                                            <input type="text" name="tutor" class="form-control" placeholder="Nombre del tutor" required>
                                        </div>
                                        <div class="col-md-6">
                                            <label class="form-label fw-bold small">Evidencias (Archivos PDF)</label>
                                            <input type="file" name="archivoPDF" class="form-control" accept="application/pdf" multiple required>
                                            <div class="form-text">
                                                Mantenga presionada la tecla Ctrl para seleccionar varios archivos. 
                                                <strong class="text-danger"> (Máximo 10MB por archivo)</strong>
                                            </div>
                                        </div>
                                    </div>
                                </div>

                                <hr class="my-4">
                                <div class="row justify-content-center">
                                    <div class="col-md-4 d-grid">
                                        <button type="submit" class="btn-save-custom shadow">
                                            <i class="fas fa-save me-2"></i> <span id="btn-guardar-texto">Guardar Registro</span>
                                        </button>
                                    </div>
                                    <div class="col-md-4 d-grid">
                                        <a href="${pageContext.request.contextPath}/navegacion?action=home" class="btn btn-outline-dark rounded-pill fw-bold" style="padding: 12px;">Cancelar</a>
                                    </div>
                                </div>
                            </form>
                        </div> 
                    </div>
                </div>
            </div>
        </div> 

        <c:if test="${isAdmin}">
            <div class="modal fade" id="modalNuevoItem" tabindex="-1" aria-hidden="true">
                <div class="modal-dialog">
                    <div class="modal-content">
                        <div class="modal-header bg-int-red text-white">
                            <h5 class="modal-title fw-bold">Nuevo Insumo Médico</h5>
                            <button type="button" class="btn-close btn-close-white" data-bs-dismiss="modal" aria-label="Close"></button>
                        </div>
                        <form action="${pageContext.request.contextPath}/BotiquinServlet" method="POST">
                            <div class="modal-body">
                                <input type="hidden" name="action" value="agregarItemCatalogo">
                                <div class="mb-3">
                                    <label class="form-label fw-bold">Nombre del Insumo</label>
                                    <input type="text" name="nuevoNombre" class="form-control" required>
                                </div>
                                <div class="mb-3">
                                    <label class="form-label fw-bold">Presentación</label>
                                    <input type="text" name="nuevaPresentacion" class="form-control" required>
                                </div>
                                <div class="mb-3">
                                    <label class="form-label fw-bold">Cantidad Requerida</label>
                                    <input type="number" name="nuevoReq" class="form-control" required>
                                </div>
                            </div>
                            <div class="modal-footer">
                                <button type="button" class="btn btn-secondary" data-bs-dismiss="modal">Cancelar</button>
                                <button type="submit" class="btn btn-primary">Guardar Insumo</button>
                            </div>
                        </form>
                    </div>
                </div>
            </div>
        </c:if>
               <input type="hidden" id="flag-mantener-edicion" value="${not empty mantenerEdicion ? 'true' : 'false'}">                     
    </body>
</html>