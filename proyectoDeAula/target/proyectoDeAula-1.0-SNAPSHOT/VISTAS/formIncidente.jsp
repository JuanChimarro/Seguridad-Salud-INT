<%@page contentType="text/html" pageEncoding="UTF-8"%>
<!DOCTYPE html>
<html lang="es">
    <head>
        <meta charset="UTF-8">
        <title>Registro de Incidente - INT</title>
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
                    <div class="d-flex gap-2">
                        <a class="btn btn-outline-light btn-sm rounded-pill px-3" href="${pageContext.request.contextPath}/navegacion?action=home">
                            <i class="fas fa-home me-1"></i> Inicio
                        </a>
                        <a class="btn btn-dark btn-sm rounded-pill px-3 border-0" href="${pageContext.request.contextPath}/navegacion?action=logout">
                            <i class="fas fa-sign-out-alt me-1"></i> Salir
                        </a>
                    </div>
                </div>
            </nav>

            <div class="container mt-5 mb-5 flex-grow-1">
                <div class="row justify-content-center">
                    <div class="col-lg-10">

                        <div class="form-card">

                            <h2 class="text-center fw-bold mb-4 text-dark">
                                <i class="fas fa-file-medical text-int-red me-2"></i>
                                Registro de Incidentes
                            </h2>
                            <p class="text-center text-muted mb-4">Complete la información del evento ocurrido.</p>

                            <form action="${pageContext.request.contextPath}/IncidenteServlet" method="POST" enctype="multipart/form-data">

                                <h6 class="section-title"><i class="fas fa-user-lock me-2"></i>1. Datos del Reportante</h6>
                                <div class="row g-3">
                                    <div class="col-md-6">
                                        <label class="form-label fw-bold small">Nombres y Apellidos</label>
                                        <input type="text" name="nombreApellido" class="form-control input-bloqueado" 
                                               value="${usuario.nombreApellido}" readonly>
                                    </div>
                                    <div class="col-md-6">
                                        <label class="form-label fw-bold small">Cédula</label>
                                        <input type="text" name="cedula" class="form-control input-bloqueado" 
                                               value="${usuario.cedula}" readonly>
                                    </div>
                                    <div class="col-md-4">
                                        <label class="form-label fw-bold small">Correo Institucional</label>
                                        <input type="email" name="correo" class="form-control input-bloqueado" 
                                               value="${usuario.correoInstituto}" readonly>
                                    </div>
                                    <div class="col-md-4">
                                        <label class="form-label fw-bold small">Carrera</label>
                                        <input type="text" name="carrera" class="form-control input-bloqueado" 
                                               value="${usuario.carrera}" readonly>
                                    </div>
                                    <div class="col-md-4">
                                        <label class="form-label fw-bold small">Cargo / Rol</label>
                                        <select name="cargo" class="form-select" required>
                                            <option>Docente titular</option>
                                            <option>Docente ocasional</option>
                                            <option>Docente por horas</option>
                                            <option>Administrativo</option>
                                            <option>Estudiante</option>
                                        </select>
                                    </div>
                                </div>

                                <h6 class="section-title"><i class="fas fa-clock me-2"></i>2. Información del Evento</h6>
                                <div class="row g-3">
                                    <div class="col-md-4">
                                        <label class="form-label fw-bold small">Tipo de evento</label>
                                        <select name="tipoEvento" class="form-select" required>
                                            <option>Accidente laboral</option>
                                            <option>Incidente sin lesión</option>
                                            <option>Casi-accidente</option>
                                        </select>
                                    </div>
                                    <div class="col-md-4">
                                        <label class="form-label fw-bold small">Fecha</label>
                                        <input type="date" name="fechaEvento" class="form-control" required>
                                    </div>
                                    <div class="col-md-4">
                                        <label class="form-label fw-bold small">Hora</label>
                                        <input type="time" name="horaEvento" class="form-control" required>
                                    </div>
                                    <div class="col-12">
                                        <label class="form-label fw-bold small">Lugar del suceso</label>
                                        <select name="lugarEvento" class="form-select" required>
                                            <option value="" disabled selected>Seleccione lugar...</option>
                                            <option>Aula de Clases</option>
                                            <option>Laboratorio de Cómputo</option>
                                            <option>Oficina Docente</option>
                                            <option>Pasillos / Áreas Comunes</option>
                                            <option>Áreas Externas</option>
                                        </select>
                                    </div>
                                </div>

                                <h6 class="section-title"><i class="fas fa-align-left me-2"></i>3. Descripción Detallada</h6>
                                <div class="mb-3">
                                    <label class="form-label fw-bold small">Actividad que realizaba</label>
                                    <textarea name="actividad" class="form-control" rows="2" required placeholder="Ej: Estaba impartiendo clases..."></textarea>
                                </div>
                                <div class="mb-3">
                                    <label class="form-label fw-bold small">Descripción del evento</label>
                                    <textarea name="descripcion" class="form-control" rows="3" required placeholder="Describa cómo sucedió el evento..."></textarea>
                                </div>
                                <div class="row g-3 align-items-end">
                                    <div class="col-md-3">
                                        <label class="form-label fw-bold small">¿Hubo testigos?</label>
                                        <select name="testigos" class="form-select">
                                            <option>No</option>
                                            <option>Sí</option>
                                        </select>
                                    </div>
                                    <div class="col-md-9">
                                        <label class="form-label fw-bold small">Nombre del testigo (Si aplica)</label>
                                        <input type="text" name="nombreTestigo" class="form-control" placeholder="Nombre completo">
                                    </div>
                                </div>

                                <h6 class="section-title"><i class="fas fa-user-injured me-2"></i>4. Consecuencias</h6>
                                <div class="row g-3">
                                    <div class="col-md-6">
                                        <label class="form-label fw-bold small">Tipo de Lesión</label>
                                        <select name="lesiones" class="form-select">
                                            <option>No hubo lesiones</option>
                                            <option>Lesión leve (Golpe, corte sup.)</option>
                                            <option>Lesión grave (Fractura, quemadura)</option>
                                        </select>
                                    </div>
                                    <div class="col-md-6">
                                        <label class="form-label fw-bold small d-block">Parte del cuerpo afectada</label>
                                        <div class="form-check form-check-inline">
                                            <input class="form-check-input" type="checkbox" name="parteCuerpo" value="Cabeza">
                                            <label class="form-check-label">Cabeza</label>
                                        </div>
                                        <div class="form-check form-check-inline">
                                            <input class="form-check-input" type="checkbox" name="parteCuerpo" value="Manos">
                                            <label class="form-check-label">Extrem. Sup.</label>
                                        </div>
                                        <div class="form-check form-check-inline">
                                            <input class="form-check-input" type="checkbox" name="parteCuerpo" value="Piernas">
                                            <label class="form-check-label">Extrem. Inf.</label>
                                        </div>
                                        <div class="form-check form-check-inline">
                                            <input class="form-check-input" type="checkbox" name="parteCuerpo" value="Tronco">
                                            <label class="form-check-label">Tronco</label>
                                        </div>
                                    </div>
                                </div>
                                <div class="row g-3 mt-1">
                                    <div class="col-md-4">
                                        <label class="form-label fw-bold small">Atención Médica</label>
                                        <select name="atencion" class="form-select">
                                            <option>No requirió atención</option>
                                            <option>Primeros auxilios (Botiquín)</option>
                                            <option>Traslado a Centro Médico</option>
                                        </select>
                                    </div>
                                    <div class="col-md-8">
                                        <label class="form-label fw-bold small">Detalle de la atención</label>
                                        <input type="text" name="descripcionAtencion" class="form-control" placeholder="Ej: Se limpió la herida, se llamó al 911...">
                                    </div>
                                </div>

                                <h6 class="section-title"><i class="fas fa-search me-2"></i>5. Análisis de Causas</h6>
                                <div class="mb-3">
                                    <label class="form-label fw-bold small d-block">Factores contribuyentes</label>
                                    <div class="form-check form-check-inline">
                                        <input class="form-check-input" type="checkbox" name="factores" value="Piso mojado">
                                        <label class="form-check-label">Piso mojado/resbaloso</label>
                                    </div>
                                    <div class="form-check form-check-inline">
                                        <input class="form-check-input" type="checkbox" name="factores" value="Equipos defectuosos">
                                        <label class="form-check-label">Equipos defectuosos</label>
                                    </div>
                                    <div class="form-check form-check-inline">
                                        <input class="form-check-input" type="checkbox" name="factores" value="Iluminación inadecuada">
                                        <label class="form-check-label">Falta de iluminación</label>
                                    </div>
                                    <div class="form-check form-check-inline">
                                        <input class="form-check-input" type="checkbox" name="factores" value="Descuido">
                                        <label class="form-check-label">Distracción/Descuido</label>
                                    </div>
                                </div>
                                <div class="row g-3">
                                    <div class="col-md-4">
                                        <label class="form-label fw-bold small">¿Pudo evitarse?</label>
                                        <select name="pudoEvitar" class="form-select">
                                            <option>Sí pudo evitarse</option>
                                            <option>No pudo evitarse</option>
                                        </select>
                                    </div>
                                    <div class="col-md-8">
                                        <label class="form-label fw-bold small">Causa Principal</label>
                                        <input type="text" name="causaPrincipal" class="form-control" placeholder="Causa raíz del problema">
                                    </div>
                                </div>

                                <h6 class="section-title"><i class="fas fa-clipboard-check me-2"></i>6. Medidas Correctivas</h6>
                                <div class="mb-3">
                                    <label class="form-label fw-bold small">Medidas recomendadas</label>
                                    <textarea name="medidas" class="form-control" rows="2" placeholder="Acciones para que no vuelva a ocurrir"></textarea>
                                </div>
                                <div class="row g-3">
                                    <div class="col-md-4">
                                        <label class="form-label fw-bold small">Reportado a Coordinación</label>
                                        <select name="reporte" class="form-select">
                                            <option>Sí se reportó</option>
                                            <option>No se reportó</option>
                                        </select>
                                    </div>
                                    <div class="col-md-8">
                                        <label class="form-label fw-bold small">Nombre del Coordinador/Responsable</label>
                                        <input type="text" name="nombreCoordinador" class="form-control">
                                    </div>
                                </div>

                                <h6 class="section-title"><i class="fas fa-camera me-2"></i>7. Evidencias</h6>
                                <div class="mb-4">
                                    <label class="form-label small">Adjuntar fotos o documentos</label>
                                    <input type="file" name="evidencias" class="form-control" multiple>
                                    <div class="form-text">
                                        Mantenga presionada la tecla Ctrl para seleccionar varios archivos.
                                        <strong class="text-danger"> (Máximo 10MB por archivo)</strong>
                                    </div>
                                </div>

                                <hr class="my-4">
                                <div class="d-grid gap-2 col-md-6 mx-auto">
                                    <button type="submit" class="btn-save-custom shadow">
                                        <i class="fas fa-save me-2"></i> Guardar Incidente
                                    </button>
                                </div>

                            </form>
                        </div> 

                    </div>
                </div>  
            </div>

        </div> 

    </body>
</html>