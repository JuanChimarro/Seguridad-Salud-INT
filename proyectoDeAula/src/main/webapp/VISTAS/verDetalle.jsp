<%@page contentType="text/html" pageEncoding="UTF-8"%>
<%@taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@taglib prefix="fn" uri="http://java.sun.com/jsp/jstl/functions" %>
<%@taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>

<!DOCTYPE html>
<html lang="es">
    <head>
        <title>Edición - ${not empty tipoObjeto ? tipoObjeto.toUpperCase() : 'GESTIÓN'} | Nelson Torres</title>
        <meta charset="UTF-8">
        <meta name="viewport" content="width=device-width, initial-scale=1">

        <link href="${pageContext.request.contextPath}/bootstrap/css/bootstrap.min.css" rel="stylesheet"/>
        <link rel="stylesheet" href="https://cdnjs.cloudflare.com/ajax/libs/font-awesome/6.0.0/css/all.min.css">

        <link href="https://cdn.jsdelivr.net/npm/select2@4.1.0-rc.0/dist/css/select2.min.css" rel="stylesheet" />
        <link rel="stylesheet" href="https://cdn.jsdelivr.net/npm/select2-bootstrap-5-theme@1.3.0/dist/select2-bootstrap-5-theme.min.css" />

        <script src="${pageContext.request.contextPath}/bootstrap/js/bootstrap.bundle.min.js"></script>
        <script src="https://code.jquery.com/jquery-3.6.0.min.js"></script>
        <script src="https://cdn.jsdelivr.net/npm/select2@4.1.0-rc.0/dist/js/select2.min.js"></script>

        <script src="${pageContext.request.contextPath}/js/funcionesUsuario.js"></script>
        <script src="${pageContext.request.contextPath}/js/funcionesBotiquin.js"></script>

        <script>
            $(document).ready(function () {
                $('.select-buscador').select2({
                    theme: 'bootstrap-5',
                    width: '100%',
                    placeholder: 'Seleccione una opción'
                });
            });
        </script>
    </head>

    <body class="bg-light d-flex flex-column min-vh-100">

        <nav class="navbar navbar-expand-lg navbar-dark bg-danger shadow px-4">
            <div class="container-fluid">
                <a class="navbar-brand d-flex align-items-center gap-2" href="#">
                    <img src="${pageContext.request.contextPath}/img/INT.jpg" alt="INT" width="45" height="45" class="rounded-circle border border-2 border-white bg-white">
                    <div class="d-flex flex-column">
                        <span class="fw-bold lh-1 fs-5">SIGUES - GESTIÓN</span>
                        <small style="font-size: 0.75rem;" class="text-white-50">Instituto Nelson Torres</small>
                    </div>
                </a>

                <button class="navbar-toggler" type="button" data-bs-toggle="collapse" data-bs-target="#navbarContent">
                    <span class="navbar-toggler-icon"></span>
                </button>

                <div class="collapse navbar-collapse justify-content-end" id="navbarContent">
                    <div class="d-flex gap-2 align-items-center">
                        <a href="${pageContext.request.contextPath}/navegacion?action=home" class="btn btn-outline-light btn-sm rounded-pill px-3">
                            <i class="fas fa-home me-1"></i> Inicio
                        </a>
                        <a href="${pageContext.request.contextPath}/navegacion?action=irBuscarAdmin&tipo=${tipoObjeto}" class="btn btn-dark btn-sm rounded-pill px-3 border-0">
                            <i class="fas fa-arrow-left me-1"></i> Volver
                        </a>
                        <div class="text-white text-end ms-3 border-start border-light ps-3 d-none d-lg-block">
                            <div class="fw-bold small"><c:out value="${sessionScope.usuario.nombreApellido}" default="Usuario"/></div>
                            <span class="badge bg-white text-danger fw-bold" style="font-size: 0.65rem;">
                                <c:out value="${sessionScope.rol}" default="INVITADO"/>
                            </span>
                        </div>
                    </div>
                </div>
            </div>
        </nav>

        <div class="container py-5 flex-grow-1">
            <div class="row justify-content-center">
                <div class="col-lg-11 col-xl-10">

                    <c:if test="${not empty param.msj}">
                        <div class="alert alert-success alert-dismissible fade show shadow-sm rounded-3" role="alert">
                            <i class="fas fa-check-circle me-2"></i> Operación realizada correctamente.
                            <button type="button" class="btn-close" data-bs-dismiss="alert"></button>
                        </div>
                    </c:if>
                    <c:if test="${not empty param.error}">
                        <div class="alert alert-danger alert-dismissible fade show shadow-sm rounded-3" role="alert">
                            <i class="fas fa-exclamation-triangle me-2"></i> ${param.error}
                            <button type="button" class="btn-close" data-bs-dismiss="alert"></button>
                        </div>
                    </c:if>
                    <c:if test="${not empty error}">
                        <div class="alert alert-danger alert-dismissible fade show shadow-sm rounded-3" role="alert">
                            <i class="fas fa-exclamation-circle me-2"></i> ${error}
                            <button type="button" class="btn-close" data-bs-dismiss="alert"></button>
                        </div>
                    </c:if>

                    <c:if test="${not empty detalle or not empty usuarioPrevio}">
                        <div class="card border-0 shadow-lg rounded-4 p-4 bg-white">

                            <c:set var="formAction" value=""/>
                            <c:choose>
                                <c:when test="${tipoObjeto == 'usuario'}"><c:set var="formAction" value="navegacion"/></c:when>
                                <c:when test="${tipoObjeto == 'extintor'}"><c:set var="formAction" value="ExtintorServlet"/></c:when>
                                <c:when test="${tipoObjeto == 'incidente'}"><c:set var="formAction" value="IncidenteServlet"/></c:when>
                                <c:otherwise><c:set var="formAction" value="BotiquinServlet"/></c:otherwise>
                            </c:choose>

                            <form id="formBotiquin" action="${pageContext.request.contextPath}/${formAction}" method="POST" enctype="multipart/form-data" onsubmit="return validarFormulario()">
                                <input type="hidden" name="action" value="${tipoObjeto == 'usuario' ? 'actualizarUsuario' : 'actualizar'}">
                                <input type="hidden" name="tipo" value="${tipoObjeto}">

                                <c:if test="${mantenerEdicion}">
                                    <input type="hidden" id="flag-mantener-edicion" value="true">
                                </c:if>                                    
<%-- ======================== EXTINTOR ======================== --%>
<c:if test="${tipoObjeto == 'extintor'}">
    
    <%-- 1. INPUTS OCULTOS (No abras otro form aquí) --%>
    <%-- El 'action' ya se define en el formulario general arriba --%>
    <input type="hidden" name="idExtintor" value="${not empty detalle ? detalle.idExtintor : '0'}">

    <%-- 2. ENCABEZADO --%>
    <div class="text-center mb-4 pb-2 border-bottom">
        <h2 class="fw-bold text-dark">
            <i class="fas fa-fire-extinguisher text-danger me-2"></i>
            ${not empty detalle ? 'Editar' : 'Registrar'} Extintor
        </h2>
    </div>

    <%-- 3. RESPONSABLE --%>
    <div class="mb-3 ps-3 border-start border-5 border-danger bg-light py-2">
        <h5 class="fw-bold text-dark m-0">1. Responsable del Equipo</h5>
    </div>
    <div class="row g-3 mb-4">
        <div class="col-md-12">
            <label class="form-label fw-bold small text-secondary">Usuario Asignado</label>
            <div class="input-group">
                <span class="input-group-text bg-white text-danger"><i class="fas fa-user"></i></span>
                <select name="idUsuario" class="form-select fw-bold select-buscador" required>
                    <option value="" disabled ${empty detalle.idUsuario ? 'selected' : ''}>Seleccione un usuario...</option>
                    <c:forEach var="u" items="${listaUsuarios}">
                        <option value="${u.idUsuario}" ${u.idUsuario == detalle.idUsuario ? 'selected' : ''}>
                            ${u.nombreApellido} - ${u.rolUsuario}
                        </option>
                    </c:forEach>
                </select>
            </div>
        </div>
    </div>

    <%-- 4. DETALLES TÉCNICOS --%>
    <div class="mb-3 ps-3 border-start border-5 border-danger bg-light py-2">
        <h5 class="fw-bold text-dark m-0">2. Detalles Técnicos</h5>
    </div>
    <div class="row g-3 mb-4">
        <div class="col-md-3">
            <label class="form-label fw-bold small text-secondary">Nro. Extintor</label>
            <input type="number" name="nroExtintor" class="form-control" value="${detalle.nroExtintor}" required>
        </div>
        <div class="col-md-3">
            <label class="form-label fw-bold small text-secondary">Capacidad (Lbs)</label>
            <div class="input-group">
                <input type="number" name="capacidadLbs" class="form-control" value="${detalle.capacidadLbs}" required>
                <span class="input-group-text small">lbs</span>
            </div>
        </div>
        <div class="col-md-3">
            <label class="form-label fw-bold small text-secondary">Código Inventario</label>
            <input type="text" name="codigoInventario" class="form-control" value="${detalle.codigoInventario}">
        </div>
        <div class="col-md-3">
            <label class="form-label fw-bold small text-secondary">Ubicación (Aula)</label>
            <input type="text" name="ubicacionAula" class="form-control" value="${detalle.ubicacionAula}" placeholder="Ej: A-101">
        </div>
    </div>
    
    <%-- 5. MANTENIMIENTO --%>
    <div class="mb-3 mt-4 ps-3 border-start border-5 border-danger bg-light py-2">
        <h5 class="fw-bold text-dark m-0">3. Control de Mantenimiento</h5>
    </div>
    <div class="row g-3 mb-4">
        <div class="col-md-4">
            <label class="form-label fw-bold small text-secondary">Última Recarga</label>
            <input type="date" name="fechaRecargaActual" class="form-control" value="${detalle.fechaRecargaActual}">
        </div>
        <div class="col-md-4">
            <label class="form-label fw-bold small text-secondary">Próxima Recarga</label>
            <input type="date" name="fechaProximaRecarga" class="form-control" value="${detalle.fechaProximaRecarga}">
        </div>
        <div class="col-md-4">
            <label class="form-label fw-bold small text-secondary">Fecha Recepción</label>
            <input type="date" name="fechaRecepcion" class="form-control" value="${detalle.fechaRecepcion}">
        </div>
    </div>
    
    <%-- 6. INSPECCIÓN FÍSICA --%>
    <div class="mb-3 mt-4 ps-3 border-start border-5 border-danger bg-light py-2">
        <h5 class="fw-bold text-dark m-0">4. Inspección Física (Estado de Partes)</h5>
    </div>
    
    <div class="card border-0 shadow-sm mb-4">
        <div class="card-body bg-light rounded">
            <div class="row g-3">
                <div class="col-6 col-md-3">
                    <label class="form-label fw-bold small text-dark">Manómetro</label>
                    <select name="manometro" class="form-select form-select-sm ${detalle.manometro == 'Malo' ? 'border-danger text-danger' : 'border-success text-success'}">
                        <option value="BUENO" ${detalle.manometro == 'BUENO' ? 'selected' : ''}>✅ Bueno</option>
                        <option value="MALO" ${detalle.manometro == 'MALO' ? 'selected' : ''}>❌ Malo</option>
                    </select>
                </div>
                <div class="col-6 col-md-3">
                    <label class="form-label fw-bold small text-dark">Cilindro</label>
                    <select name="cilindro" class="form-select form-select-sm ${detalle.cilindro == 'Malo' ? 'border-danger text-danger' : 'border-success text-success'}">
                        <option value="BUENO" ${detalle.cilindro == 'BUENO' ? 'selected' : ''}>✅ Bueno</option>
                        <option value="MALO" ${detalle.cilindro == 'MALO' ? 'selected' : ''}>❌ Malo</option>
                    </select>
                </div>
                <div class="col-6 col-md-3">
                    <label class="form-label fw-bold small text-dark">Manguera</label>
                    <select name="manguera" class="form-select form-select-sm ${detalle.manguera == 'Malo' ? 'border-danger text-danger' : 'border-success text-success'}">
                        <option value="BUENO" ${detalle.manguera == 'BUENO' ? 'selected' : ''}>✅ Bueno</option>
                        <option value="MALO" ${detalle.manguera == 'MALO' ? 'selected' : ''}>❌ Malo</option>
                    </select>
                </div>
                <div class="col-6 col-md-3">
                    <label class="form-label fw-bold small text-dark">Pintura</label>
                    <select name="pintura" class="form-select form-select-sm ${detalle.pintura == 'Malo' ? 'border-danger text-danger' : 'border-success text-success'}">
                        <option value="BUENO" ${detalle.pintura == 'BUENO' ? 'selected' : ''}>✅ Bueno</option>
                        <option value="MALO" ${detalle.pintura == 'MALO' ? 'selected' : ''}>❌ Malo</option>
                    </select>
                </div>
                <div class="col-6 col-md-3">
                    <label class="form-label fw-bold small text-dark">Presión</label>
                    <select name="presion" class="form-select form-select-sm ${detalle.presion == 'Malo' ? 'border-danger text-danger' : 'border-success text-success'}">
                        <option value="BUENO" ${detalle.presion == 'BUENO' ? 'selected' : ''}>✅ Bueno</option>
                        <option value="MALO" ${detalle.presion == 'MALO' ? 'selected' : ''}>❌ Malo</option>
                    </select>
                </div>
                <div class="col-6 col-md-3">
                    <label class="form-label fw-bold small text-dark">Sello</label>
                    <select name="sello" class="form-select form-select-sm ${detalle.sello == 'Malo' ? 'border-danger text-danger' : 'border-success text-success'}">
                        <option value="BUENO" ${detalle.sello == 'BUENO' ? 'selected' : ''}>✅ Bueno</option>
                        <option value="MALO" ${detalle.sello == 'MALO' ? 'selected' : ''}>❌ Malo</option>
                    </select>
                </div>
                <div class="col-6 col-md-3">
                    <label class="form-label fw-bold small text-dark">Manija</label>
                    <select name="manija" class="form-select form-select-sm ${detalle.manija == 'Malo' ? 'border-danger text-danger' : 'border-success text-success'}">
                        <option value="BUENO" ${detalle.manija == 'BUENO' ? 'selected' : ''}>✅ Bueno</option>
                        <option value="MALO" ${detalle.manija == 'MALO' ? 'selected' : ''}>❌ Malo</option>
                    </select>
                </div>
            </div>
        </div>
    </div>

    <%-- 7. CUSTODIO --%>
    <div class="row mb-5">
        <div class="col-md-12">
            <label class="form-label fw-bold small text-secondary">Nombre del Custodio (Persona a cargo)</label>
            <div class="input-group">
                <span class="input-group-text bg-light"><i class="fas fa-id-card"></i></span>
                <input type="text" name="nombreCustodio" class="form-control fw-bold text-dark" 
                       value="${detalle.nombreCustodio}" placeholder="Nombre de quien recibe/custodia">
            </div>
        </div>
    </div>

    <%-- NO CIERRES EL FORM AQUÍ (</form>) PORQUE SE ABRIÓ ARRIBA EN EL GENERAL --%>
</c:if>       
<c:if test="${tipoObjeto == 'incidente'}">

                                    <%-- ENCABEZADO --%>
                                    <div class="text-center mb-4 pb-2 border-bottom">
                                        <h2 class="fw-bold text-dark"><i class="fas fa-exclamation-triangle text-warning me-2"></i>Gestión de Incidente</h2>
                                        <span class="badge bg-secondary">ID: #${detalle.idIncidente}</span>
                                    </div>

                                    <%-- 1. REPORTANTE --%>
                                    <div class="mb-3 ps-3 border-start border-5 border-danger">
                                        <h5 class="fw-bold text-dark">1. Datos del Reportante</h5>
                                    </div>
                                    <div class="row g-3 mb-4">
                                        <div class="col-md-12">
                                            <label class="form-label fw-bold small text-secondary">Usuario Asignado</label>
                                            <div class="input-group">
                                                <span class="input-group-text bg-white text-danger"><i class="fas fa-user"></i></span>
                                                <select name="idUsuario" class="form-select fw-bold select-buscador" required>
                                                    <c:forEach var="u" items="${listaUsuarios}">
                                                        <option value="${u.idUsuario}" ${u.idUsuario == detalle.idUsuario ? 'selected' : ''}>
                                                            ${u.nombreApellido} - ${u.rolUsuario}
                                                        </option>
                                                    </c:forEach>
                                                </select>
                                            </div>
                                        </div>
                                    </div>

                                    <%-- 2. DATOS DEL EVENTO --%>
                                    <div class="mb-3 ps-3 border-start border-5 border-danger">
                                        <h5 class="fw-bold text-dark">2. Datos del Evento</h5>
                                    </div>
                                    <div class="row g-3 mb-4">
                                        <div class="col-md-6">
                                            <label class="form-label fw-bold small text-secondary">Cargo / Rol</label>
                                            <select name="cargo" class="form-select">
                                                <option value="Docente titular" ${detalle.cargo == 'Docente titular' ? 'selected' : ''}>Docente titular</option>
                                                <option value="Docente ocasional" ${detalle.cargo == 'Docente ocasional' ? 'selected' : ''}>Docente ocasional</option>
                                                <option value="Docente por horas" ${detalle.cargo == 'Docente por horas' ? 'selected' : ''}>Docente por horas</option>
                                                <option value="Administrativo" ${detalle.cargo == 'Administrativo' ? 'selected' : ''}>Administrativo</option>
                                                <option value="Estudiante" ${detalle.cargo == 'Estudiante' ? 'selected' : ''}>Estudiante</option>
                                            </select>
                                        </div>
                                        <div class="col-md-6">
                                            <label class="form-label fw-bold small text-secondary">Tipo de Incidente</label>
                                            <select name="tipoIncidente" class="form-select">
                                                <option value="Accidente laboral" ${detalle.tipoIncidente == 'Accidente laboral' ? 'selected' : ''}>Accidente laboral</option>
                                                <option value="Incidente sin lesión" ${detalle.tipoIncidente == 'Incidente sin lesión' ? 'selected' : ''}>Incidente sin lesión</option>
                                                <option value="Casi-accidente" ${detalle.tipoIncidente == 'Casi-accidente' ? 'selected' : ''}>Casi-accidente</option>
                                            </select>
                                        </div>
                                        <div class="col-md-4">
                                            <label class="form-label fw-bold small text-secondary">Fecha</label>
                                            <input type="date" name="fechaIncidente" class="form-control" value="${detalle.fecha}">
                                        </div>
                                        <div class="col-md-4">
                                            <label class="form-label fw-bold small text-secondary">Hora</label>
                                            <input type="time" name="horaIncidente" class="form-control" value="${detalle.hora}">
                                        </div>
                                        <div class="col-md-4">
                                            <label class="form-label fw-bold small text-secondary">Lugar</label>
                                            <input type="text" name="lugarIncidente" class="form-control" value="${detalle.lugar}">
                                        </div>
                                    </div>

                                    <%-- 3. DESCRIPCIÓN DETALLADA --%>
                                    <div class="mb-3 ps-3 border-start border-5 border-danger">
                                        <h5 class="fw-bold text-dark">3. Descripción Detallada</h5>
                                    </div>
                                    <div class="row g-3 mb-4">
                                        <div class="col-12">
                                            <label class="form-label fw-bold small text-secondary">Actividad que realizaba</label>
                                            <textarea name="actividadRealizada" class="form-control" rows="2">${detalle.actividadRealizada}</textarea>
                                        </div>
                                        <div class="col-12">
                                            <label class="form-label fw-bold small text-secondary">Descripción del evento</label>
                                            <textarea name="descripInsidente" class="form-control" rows="3">${detalle.descripcion}</textarea>
                                        </div>
                                        <div class="col-md-4">
                                            <label class="form-label fw-bold small text-secondary">¿Hubo Testigos?</label>
                                            <select name="huboTestigos" class="form-select">
                                                <option value="No" ${detalle.huboTestigos == 'No' ? 'selected' : ''}>No</option>
                                                <option value="Sí" ${detalle.huboTestigos == 'Sí' ? 'selected' : ''}>Sí</option>
                                            </select>
                                        </div>
                                        <div class="col-md-8">
                                            <label class="form-label fw-bold small text-secondary">Nombre del Testigo</label>
                                            <input type="text" name="nombreTestigo" class="form-control" value="${detalle.nombreTestigo}">
                                        </div>
                                    </div>

                                    <%-- 4. CONSECUENCIAS --%>
                                    <div class="mb-3 ps-3 border-start border-5 border-danger">
                                        <h5 class="fw-bold text-dark">4. Consecuencias</h5>
                                    </div>
                                    <div class="row g-3 mb-4">
                                        <div class="col-md-6">
                                            <label class="form-label fw-bold small text-secondary">Lesiones</label>
                                            <select name="huboLesiones" class="form-select">
                                                <option value="No hubo lesiones" ${detalle.huboLesiones == 'No hubo lesiones' ? 'selected' : ''}>No hubo lesiones</option>
                                                <option value="Lesión leve (Golpe, corte sup.)" ${detalle.huboLesiones == 'Lesión leve (Golpe, corte sup.)' ? 'selected' : ''}>Lesión leve</option>
                                                <option value="Lesión grave (Fractura, quemadura)" ${detalle.huboLesiones == 'Lesión grave (Fractura, quemadura)' ? 'selected' : ''}>Lesión grave</option>
                                            </select>
                                        </div>
                                        <div class="col-md-6">
                                            <label class="form-label fw-bold small text-secondary">Parte del Cuerpo Afectada</label>
                                            <%-- Usamos Input Text para permitir editar la lista separada por comas que viene de la BD --%>
                                            <input type="text" name="parteCuerpo" class="form-control" value="${detalle.parteCuerpoAfec}" placeholder="Ej: Manos, Cabeza">
                                        </div>
                                        <div class="col-md-4">
                                            <label class="form-label fw-bold small text-secondary">Atención Médica</label>
                                            <select name="requirioAtencion" class="form-select">
                                                <option value="No requirió atención" ${detalle.requirioAtencion == 'No requirió atención' ? 'selected' : ''}>No requirió atención</option>
                                                <option value="Primeros auxilios (Botiquín)" ${detalle.requirioAtencion == 'Primeros auxilios (Botiquín)' ? 'selected' : ''}>Primeros auxilios</option>
                                                <option value="Traslado a Centro Médico" ${detalle.requirioAtencion == 'Traslado a Centro Médico' ? 'selected' : ''}>Traslado a Centro Médico</option>
                                            </select>
                                        </div>
                                        <div class="col-md-8">
                                            <label class="form-label fw-bold small text-secondary">Detalle Atención</label>
                                            <input type="text" name="descripAtencion" class="form-control" value="${detalle.descripAtencion}">
                                        </div>
                                    </div>

                                    <%-- 5. ANÁLISIS DE CAUSAS --%>
                                    <div class="mb-3 ps-3 border-start border-5 border-danger">
                                        <h5 class="fw-bold text-dark">5. Análisis de Causas</h5>
                                    </div>
                                    <div class="row g-3 mb-4">
                                        <div class="col-md-12">
                                            <label class="form-label fw-bold small text-secondary">Factores Contribuyentes</label>
                                            <input type="text" name="factoresContribuyentes" class="form-control" value="${detalle.factoresContribuyentes}" placeholder="Ej: Piso mojado, Descuido">
                                        </div>
                                        <div class="col-md-4">
                                            <label class="form-label fw-bold small text-secondary">¿Pudo evitarse?</label>
                                            <select name="pudoEvitar" class="form-select">
                                                <option value="Sí pudo evitarse" ${detalle.pudoEvitar == 'Sí pudo evitarse' ? 'selected' : ''}>Sí pudo evitarse</option>
                                                <option value="No pudo evitarse" ${detalle.pudoEvitar == 'No pudo evitarse' ? 'selected' : ''}>No pudo evitarse</option>
                                            </select>
                                        </div>
                                        <div class="col-md-8">
                                            <label class="form-label fw-bold small text-secondary">Causa Principal</label>
                                            <input type="text" name="causaPrincipal" class="form-control" value="${detalle.causaPrincipal}">
                                        </div>
                                    </div>

                                    <%-- 6. MEDIDAS CORRECTIVAS --%>
                                    <div class="mb-3 ps-3 border-start border-5 border-danger">
                                        <h5 class="fw-bold text-dark">6. Medidas Correctivas</h5>
                                    </div>
                                    <div class="row g-3 mb-4">
                                        <div class="col-12">
                                            <label class="form-label fw-bold small text-secondary">Medidas Recomendadas</label>
                                            <textarea name="medidas" class="form-control" rows="2">${detalle.medidas}</textarea>
                                        </div>
                                        <div class="col-md-4">
                                            <label class="form-label fw-bold small text-secondary">Reportado a Coordinación</label>
                                            <select name="reporte" class="form-select">
                                                <option value="Sí se reportó" ${detalle.reportoCoordina == 'Sí se reportó' ? 'selected' : ''}>Sí se reportó</option>
                                                <option value="No se reportó" ${detalle.reportoCoordina == 'No se reportó' ? 'selected' : ''}>No se reportó</option>
                                            </select>
                                        </div>
                                        <div class="col-md-8">
                                            <label class="form-label fw-bold small text-secondary">Nombre Coordinador</label>
                                            <input type="text" name="nombreCoordinador" class="form-control" value="${detalle.nombreCoordinador}">
                                        </div>
                                    </div>

                                    <%-- 7. EVIDENCIAS (Lógica intacta) --%>
                                    <h6 class="text-uppercase fw-bold text-dark mt-4 mb-3 ps-3 border-start border-5 border-danger">
                                        <i class="fas fa-paperclip me-2"></i>Evidencias
                                    </h6>

                                    <div class="card bg-light border-0 p-3">
                                        <c:if test="${not empty listaEvidencias}">
                                            <c:forEach var="evi" items="${listaEvidencias}">
                                                <div class="row g-2 mb-2 bg-white p-2 rounded border align-items-center shadow-sm">

                                                    <input type="hidden" name="archivoId_${evi.idEvidencia}" value="${evi.idEvidencia}">

                                                    <div class="col-md-4">
                                                        <label class="form-label small text-muted mb-0 fw-bold">Archivo Actual</label>
                                                        <div class="input-group input-group-sm">
                                                            <span class="input-group-text bg-white border-end-0"><i class="fas fa-file"></i></span>
                                                            <input type="text" class="form-control bg-white border-start-0" value="${evi.nombreArchivo}" readonly title="${evi.nombreArchivo}">
                                                            <button type="button" class="btn btn-outline-primary" 
                                                                    onclick="verArchivoEnModal('${pageContext.request.contextPath}/${evi.rutaArchivo}', '${evi.nombreArchivo}')" 
                                                                    title="Ver archivo actual">
                                                                <i class="fas fa-eye"></i>
                                                            </button>
                                                        </div>
                                                    </div>

                                                    <div class="col-md-3">
                                                        <label class="form-label small text-primary mb-0 fw-bold">Mover a Reporte</label>
                                                        <select name="idIncidenteDestino_${evi.idEvidencia}" class="form-select form-select-sm border-primary text-primary fw-bold">
                                                            <c:forEach var="inc" items="${listaIncidentes}">
                                                                <option value="${inc.idIncidente}" ${inc.idIncidente == detalle.idIncidente ? 'selected' : ''}>
                                                                    ${inc.tipoIncidente} - ${inc.lugar}
                                                                </option>
                                                            </c:forEach>
                                                        </select>
                                                    </div>

                                                    <div class="col-md-4">
                                                        <label class="form-label small text-danger mb-0 fw-bold">Reemplazar Archivo</label>
                                                        <input type="file" name="reemplazoArchivo_${evi.idEvidencia}" class="form-control form-control-sm border-danger">
                                                    </div>

                                                    <div class="col-md-1 text-end d-flex align-items-end justify-content-end h-100 mt-3">
                                                        <button type="button" class="btn btn-sm btn-outline-danger" 
                                                                onclick="eliminarEvidencia(${evi.idEvidencia}, ${detalle.idIncidente})" 
                                                                title="Eliminar evidencia permanentemente">
                                                            <i class="fas fa-trash-alt"></i>
                                                        </button>
                                                    </div>
                                                </div>
                                            </c:forEach>
                                        </c:if>

                                        <div class="mt-3 p-2 border-top border-secondary">
                                            <label class="form-label text-success fw-bold small"><i class="fas fa-plus-circle me-1"></i>Agregar Nuevas Evidencias</label>
                                            <input type="file" name="nuevasEvidencias" multiple class="form-control">
                                        </div>
                                    </div>
                                </c:if>

                                <%-- ======================== BOTIQUÍN ======================== --%>
                                <c:if test="${tipoObjeto == 'botiquin'}">

                                    <%-- 1. INPUTS OCULTOS ESPECÍFICOS DEL BOTIQUÍN --%>
                                    <%-- Nota: 'action' ya se define en el formulario general arriba --%>
                                    <input type="hidden" name="idRegistro" value="${detalle.idBotiquinRegistro}">
                                    <input type="hidden" id="tipoGuardado" name="tipoGuardado" value="actualizar">

                                    <%-- 2. ENCABEZADO --%>
                                    <div class="d-flex justify-content-between align-items-center mb-4 pb-2 border-bottom">
                                        <div>
                                            <h2 class="fw-bold text-dark m-0" id="tituloFormulario"><i class="fas fa-medkit text-success me-2"></i>Editar Botiquín</h2>
                                            <p class="text-muted small mt-1 mb-0">Gestión de insumos.</p>
                                        </div>
                                        <%-- (El botón de editar catálogo se eliminó como pediste) --%>
                                    </div>

                                    <%-- 3. DATOS GENERALES --%>
                                    <div id="header-registro">
                                        <div class="mb-3 ps-3 border-start border-5 border-danger">
                                            <h5 class="fw-bold text-dark">Datos Generales</h5>
                                        </div>
                                        <div class="row g-3 mb-4">
                                            <div class="col-md-8">
                                                <label class="form-label fw-bold small text-secondary">Usuario asignado</label>
                                                <select name="idUsuario" class="form-select fw-bold select-buscador" required>
                                                    <c:forEach var="u" items="${listaUsuarios}">
                                                        <option value="${u.idUsuario}" ${u.idUsuario == detalle.idUsuario ? 'selected' : ''}>${u.nombreApellido} - ${u.rolUsuario}</option>
                                                    </c:forEach>
                                                </select>
                                            </div>
                                            <div class="col-md-4"><label class="form-label fw-bold small text-secondary">ID</label><input type="text" class="form-control bg-light" value="${detalle.idBotiquinRegistro}" readonly></div>
                                            <div class="col-md-4"><label class="form-label fw-bold small text-secondary">Curso / Paralelo</label><input type="text" name="cursoParalelo" class="form-control" value="${detalle.cursoParalelo}" required></div>
                                            <div class="col-md-4"><label class="form-label fw-bold small text-secondary">Nro. Aula</label><input type="number" name="aula" class="form-control" value="${detalle.aula}" required></div>
                                            <div class="col-md-4"><label class="form-label fw-bold small text-secondary">Código Botiquín</label><input type="text" name="codigoBotiquin" class="form-control" value="${detalle.codigoBotiquin}" required></div>
                                        </div>
                                    </div>

                                    <%-- 4. TABLA DE INSUMOS --%>
                                    <div class="mb-3 mt-4 ps-3 border-start border-5 border-danger d-flex justify-content-between align-items-center">
                                        <h5 class="fw-bold text-dark m-0"><i class="fas fa-pills me-2"></i>Insumos Médicos</h5>

                                        <%-- BOTÓN PARA AGREGAR NUEVO INSUMO --%>
                                        <button type="button" class="btn btn-sm btn-success rounded-pill shadow-sm" onclick="agregarFilaInsumo()">
                                            <i class="fas fa-plus"></i> Agregar Insumo
                                        </button>
                                    </div>

                                    <div class="table-responsive border rounded-3 shadow-sm mb-4 bg-white">
                                        <table class="table table-bordered align-middle mb-0 table-hover">
                                            <thead class="bg-light text-center small fw-bold text-uppercase">
                                                <tr>
                                                    <th style="min-width: 250px;">Insumo</th>
                                                    <th style="width: 8%;">Adq.</th>
                                                    <th style="width: 8%;">Cons.</th>
                                                    <th style="width: 8%;">Saldo</th>
                                                    <th style="width: 12%;">Vence</th>
                                                    <th style="width: 5%;"></th> <%-- Eliminar --%>
                                                </tr>
                                            </thead>
                                            <tbody id="bodyInsumos">
                                                <%-- Iteramos sobre los insumos QUE YA ESTÁN EN LA DB --%>
                                                <c:forEach var="det" items="${insumos}">
                                                    <tr>
                                                        <td>
                                                            <%-- ID Único de la fila (PK) --%>
                                                            <input type="hidden" name="idItemOriginal" value="${det.idBotiquinDetalle}">

                                                            <%-- Select para cambiar el insumo --%>
                                                            <select name="idItemNuevo_${det.idBotiquinDetalle}" class="form-select form-select-sm fw-bold">
                                                                <c:forEach var="cat" items="${listaCatalogo}">
                                                                    <option value="${cat.idBotiquinItem}" ${cat.idBotiquinItem == det.idBotiquinItem ? 'selected' : ''}>
                                                                        ${cat.insumoMedico} - ${cat.presentacion}
                                                                    </option>
                                                                </c:forEach>
                                                            </select>

                                                            <%-- MOVER A OTRO REPORTE (Select Pequeño debajo del nombre) --%>
                                                            <div class="mt-1 d-flex align-items-center gap-1">
                                                                <small class="text-muted" style="font-size: 0.7rem;">Mover a:</small>
                                                                <select name="idReporteDestinoInsumo_${det.idBotiquinDetalle}" class="form-select form-select-sm border-0 bg-light py-0" style="font-size: 0.75rem; width: auto;">
                                                                    <c:forEach var="rep" items="${listaReportes}">
                                                                        <option value="${rep.idBotiquinRegistro}" ${rep.idBotiquinRegistro == detalle.idBotiquinRegistro ? 'selected' : ''}>
                                                                            ${rep.cursoParalelo} - Aula ${rep.aula}
                                                                        </option>
                                                                    </c:forEach>
                                                                </select>
                                                            </div>
                                                        </td>
                                                        <td class="p-1">
                                                            <input type="number" name="adquirida_${det.idBotiquinDetalle}" 
                                                                   class="form-control form-control-sm text-center border-0" 
                                                                   value="${det.cantidadAdquirida}" 
                                                                   oninput="calcularSaldo(this)">
                                                        </td>
                                                        <td class="p-1">
                                                            <input type="number" name="consumo_${det.idBotiquinDetalle}" 
                                                                   class="form-control form-control-sm text-center border-0" 
                                                                   value="${det.consumo}" 
                                                                   oninput="calcularSaldo(this)">
                                                        </td>
                                                        <td class="p-1 bg-light">
                                                            <input type="number" name="saldo_${det.idBotiquinDetalle}" 
                                                                   class="form-control form-control-sm text-center border-0 bg-transparent fw-bold" 
                                                                   value="${det.saldo}" readonly>
                                                        </td>
                                                        <td class="p-1">
                                                            <input type="date" name="vence_${det.idBotiquinDetalle}" 
                                                                   class="form-control form-control-sm border-0" 
                                                                   value="${det.fechaExpiracion}">
                                                        </td>
                                                        <td class="text-center">
                                                            <button type="button" class="btn btn-sm btn-outline-danger border-0" onclick="eliminarFila(this)">
                                                                <i class="fas fa-trash"></i>
                                                            </button>
                                                        </td>
                                                    </tr>
                                                </c:forEach>
                                            </tbody>
                                        </table>
                                    </div>

                                    <%-- 5. PLANTILLAS OCULTAS PARA JS --%>
                                    <div style="display:none;">
                                        <%-- Catálogo de Insumos --%>
                                        <select id="templateSelectCatalogo">
                                            <option value="">-- Seleccionar --</option>
                                            <c:forEach var="cat" items="${listaCatalogo}">
                                                <option value="${cat.idBotiquinItem}">${cat.insumoMedico} - ${cat.presentacion}</option>
                                            </c:forEach>
                                        </select>
                                        <%-- Lista de Reportes (Para mover insumos nuevos) --%>
                                        <select id="templateSelectReportes">
                                            <c:forEach var="rep" items="${listaReportes}">
                                                <option value="${rep.idBotiquinRegistro}" ${rep.idBotiquinRegistro == detalle.idBotiquinRegistro ? 'selected' : ''}>
                                                    ${rep.cursoParalelo} - Aula ${rep.aula}
                                                </option>
                                            </c:forEach>
                                        </select>
                                    </div>

                                    <%-- 6. FOOTER Y ARCHIVOS --%>
                                    <div id="footer-registro">
                                        <div class="row g-3">
                                            <div class="col-md-6"><label class="form-label fw-bold small text-secondary">Recibe Conforme</label><input type="text" name="recibeTutor" class="form-control" value="${detalle.recibeTutor}" required></div>
                                        </div>

                                        <div class="mb-3 mt-4 ps-3 border-start border-5 border-danger">
                                            <h5 class="fw-bold text-dark"><i class="fas fa-paperclip me-2"></i>Archivos y Evidencias</h5>
                                        </div>

                                        <div class="card bg-light border-0 p-3">
                                            <c:if test="${not empty archivos}">
                                                <c:forEach var="arch" items="${archivos}">
                                                    <div class="row g-2 mb-2 bg-white p-2 rounded border align-items-center shadow-sm">

                                                        <%-- Inputs ocultos de archivo --%>
                                                        <input type="hidden" name="archivoId_${arch.idBotiquinArchivo}" value="${arch.idBotiquinArchivo}">
                                                        <input type="hidden" name="nombreArchivo_${arch.idBotiquinArchivo}" value="${arch.nombreArchivo}">
                                                        <input type="hidden" name="rutaArchivo_${arch.idBotiquinArchivo}" value="${arch.rutaArchivo}">
                                                        <input type="hidden" name="tipoArchivo_${arch.idBotiquinArchivo}" value="${arch.tipoArchivo}">

                                                        <%-- Ver Archivo --%>
                                                        <div class="col-md-3">
                                                            <label class="form-label small text-muted mb-0 fw-bold">Archivo Actual</label>
                                                            <div class="input-group input-group-sm">
                                                                <span class="input-group-text bg-white border-end-0">
                                                                    <c:choose>
                                                                        <c:when test="${fn:contains(arch.tipoArchivo, 'image')}"><i class="fas fa-file-image text-primary"></i></c:when>
                                                                        <c:otherwise><i class="fas fa-file-pdf text-danger"></i></c:otherwise>
                                                                    </c:choose>
                                                                </span>
                                                                <input type="text" class="form-control bg-white border-start-0" value="${arch.nombreArchivo}" readonly title="${arch.nombreArchivo}">
                                                                <button type="button" class="btn btn-outline-primary" 
                                                                        onclick="verArchivoEnModal('${pageContext.request.contextPath}/${arch.rutaArchivo}', '${arch.nombreArchivo}')"
                                                                        title="Ver archivo">
                                                                    <i class="fas fa-eye"></i>
                                                                </button>
                                                            </div>
                                                        </div>

                                                        <%-- Mover --%>
                                                        <div class="col-md-3">
                                                            <label class="form-label small text-primary mb-0 fw-bold">Mover a otro Botiquín</label>
                                                            <select name="idRegistroDestinoArchivo_${arch.idBotiquinArchivo}" class="form-select form-select-sm border-primary text-primary fw-bold">
                                                                <c:forEach var="rep" items="${listaReportes}">
                                                                    <option value="${rep.idBotiquinRegistro}" ${rep.idBotiquinRegistro == detalle.idBotiquinRegistro ? 'selected' : ''}>
                                                                        ${rep.cursoParalelo} - ${rep.aula}
                                                                    </option>
                                                                </c:forEach>
                                                            </select>
                                                        </div>

                                                        <%-- Reemplazar --%>
                                                        <div class="col-md-4">
                                                            <label class="form-label small text-danger mb-0 fw-bold">Reemplazar Archivo</label>
                                                            <input type="file" name="reemplazoArchivo_${arch.idBotiquinArchivo}" 
                                                                   class="form-control form-control-sm border-danger" 
                                                                   accept="application/pdf, image/*">
                                                        </div>

                                                        <%-- Eliminar --%>
                                                        <div class="col-md-2 text-end d-flex align-items-end justify-content-end h-100 mt-3">
                                                            <button type="button" class="btn btn-sm btn-outline-danger" 
                                                                    onclick="eliminarArchivoBotiquin('${arch.idBotiquinArchivo}', '${detalle.idBotiquinRegistro}')"
                                                                    title="Eliminar permanentemente">
                                                                <i class="fas fa-trash-alt me-1"></i> Eliminar
                                                            </button>
                                                        </div>
                                                    </div>
                                                </c:forEach>
                                            </c:if>

                                            <%-- Subir Nuevos --%>
                                            <div class="mt-3 p-2 border-top border-secondary">
                                                <label class="form-label text-success fw-bold small"><i class="fas fa-plus-circle me-1"></i>Agregar Nuevos Archivos</label>
                                                <input type="file" name="nuevosArchivos" multiple class="form-control" accept="application/pdf, image/*">
                                            </div>
                                        </div>
                                    </div>    
                                    <%-- IMPORTACIÓN DE SCRIPTS --%>
                                    <script src="${pageContext.request.contextPath}/js/funcionesBotiquin.js"></script>
                                    <script src="${pageContext.request.contextPath}/js/funcionesUsuario.js"></script>
                                </c:if>                                       
                                <%-- ======================== USUARIO ======================== --%>
                                <c:if test="${tipoObjeto == 'usuario'}">
                                    <c:set var="datos" value="${not empty usuarioPrevio ? usuarioPrevio : detalle}" />
                                    <input type="hidden" name="idUsuario" value="${datos.idUsuario}">

                                    <div class="text-center mb-4 pb-2 border-bottom">
                                        <h2 class="fw-bold text-dark"><i class="fas fa-user-circle text-primary me-2"></i>Perfil de Usuario</h2>
                                    </div>

                                    <div class="row g-3">
                                        <div class="col-md-6">
                                            <label class="form-label fw-bold small text-secondary">Nombre</label>
                                            <input type="text" name="nombreApellido" class="form-control" value="${datos.nombreApellido}">
                                        </div>
                                        <div class="col-md-6">
                                            <label class="form-label fw-bold small text-secondary">Cédula</label>
                                            <input type="text" name="cedula" class="form-control bg-light" value="${datos.cedula}" ${not empty detalle.cedula ? 'readonly' : ''}>
                                        </div>
                                        <div class="col-md-6">
                                            <label class="form-label fw-bold small text-secondary">Correo</label>
                                            <input type="email" name="correoInstituto" class="form-control" value="${datos.correoInstituto}">
                                        </div>
                                        <div class="col-md-6">
                                            <label class="form-label fw-bold small text-secondary">Carrera</label>
                                            <select name="carrera" class="form-select" required>
                                                <option value="" disabled ${datos.carrera == null ? 'selected' : ''}>Seleccione...</option>
                                                <option value="desarrolloSoftware" ${datos.carrera == 'desarrolloSoftware' ? 'selected' : ''}>Desarrollo de Software</option>
                                                <option value="diseñoGrafico" ${datos.carrera == 'diseñoGrafico' ? 'selected' : ''}>Diseño Gráfico</option>
                                                <option value="administración" ${datos.carrera == 'administración' ? 'selected' : ''}>Administración</option>
                                                <option value="inteligenciaArtificial" ${datos.carrera == 'inteligenciaArtificial' ? 'selected' : ''}>Inteligencia Artificial</option>
                                                <option value="contabilidadAsesoria" ${datos.carrera == 'contabilidadAsesoria' ? 'selected' : ''}>Contabilidad y Asesoría Tributaria</option>
                                                <option value="economiaPopular" ${datos.carrera == 'economiaPopular' ? 'selected' : ''}>Economía Popular y Solidaria, MYPES</option>
                                            </select>
                                        </div>
                                        <div class="col-md-6">
                                            <label class="form-label fw-bold small text-secondary">Rol</label>
                                            <select name="rolUsuario" class="form-select">
                                                <option value="ADMIN" ${datos.rolUsuario == 'ADMIN' ? 'selected' : ''}>ADMINISTRADOR</option>
                                                <option value="DOCENTE" ${datos.rolUsuario == 'DOCENTE' ? 'selected' : ''}>DOCENTE</option>
                                                <option value="ESTUDIANTE" ${datos.rolUsuario == 'ESTUDIANTE' ? 'selected' : ''}>ESTUDIANTE</option>
                                            </select>
                                        </div>
                                        <div class="col-md-6">
                                            <label class="form-label fw-bold small text-secondary">Estado</label>
                                            <select name="estadoUsuario" class="form-select">
                                                <option value="ACTIVO" ${datos.estadoUsuario == 'ACTIVO' ? 'selected' : ''}>ACTIVO</option>
                                                <option value="INACTIVO" ${datos.estadoUsuario == 'INACTIVO' ? 'selected' : ''}>INACTIVO</option>
                                            </select>
                                        </div>
                                        <div class="col-md-12">
                                            <label class="form-label fw-bold small text-secondary">Contraseña</label>
                                            <input type="text" name="password" class="form-control" value="${datos.password}" placeholder="Dejar vacío para no cambiar">
                                        </div>
                                    </div>
                                </c:if>

                                <div class="mt-5 text-center">
                                    <button type="submit" class="btn btn-danger btn-lg rounded-pill px-5 py-3 fw-bold shadow-lg">
                                        <i class="fas fa-save me-2"></i> <span id="btn-guardar-texto">GUARDAR CAMBIOS</span>
                                    </button>
                                </div>

                            </form>
                        </div> 
                    </c:if>

                </div>
            </div>
        </div>

        <footer class="text-center py-4 bg-white border-top mt-auto">
            <small class="text-muted fw-bold">Instituto Tecnológico Superior Nelson Torres &copy; 2026</small>
        </footer>

        <div class="modal fade" id="modalVistaArchivo" tabindex="-1" aria-hidden="true">
            <div class="modal-dialog modal-xl modal-dialog-centered">
                <div class="modal-content shadow-lg border-0">
                    <div class="modal-header bg-dark text-white py-2">
                        <h6 class="modal-title fw-bold" id="tituloModalArchivo"><i class="fas fa-file-alt me-2"></i>Vista Previa</h6>
                        <button type="button" class="btn-close btn-close-white" data-bs-dismiss="modal"></button>
                    </div>
                    <div class="modal-body p-0 bg-light">
                        <div class="ratio ratio-16x9">
                            <iframe id="iframeVisor" src="" class="w-100 h-100 border-0" allowfullscreen></iframe>
                        </div>
                    </div>
                </div>
            </div>
        </div>

    </body>
</html>