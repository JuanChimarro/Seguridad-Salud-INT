<%@page contentType="text/html" pageEncoding="UTF-8"%>
<!DOCTYPE html>
<html lang="es">
    <head>
        <title>Recepción de Extintores - INT</title>
        <meta charset="UTF-8">
        <meta name="viewport" content="width=device-width, initial-scale=1">

        <link href="${pageContext.request.contextPath}/bootstrap/css/bootstrap.min.css" rel="stylesheet">
        <link rel="stylesheet" href="https://cdnjs.cloudflare.com/ajax/libs/font-awesome/6.0.0/css/all.min.css">
        <script src="${pageContext.request.contextPath}/bootstrap/js/bootstrap.bundle.min.js"></script>

        <link href="${pageContext.request.contextPath}/css/main.css?v=2" rel="stylesheet"/>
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
                                <i class="fas fa-fire-extinguisher text-int-red me-2"></i>
                                Control de Extintores
                            </h2>
                            <p class="text-center text-muted mb-4">Inspección y recepción de equipos contra incendios.</p>

                            <form action="${pageContext.request.contextPath}/ExtintorServlet" method="post">
                                
                                <input type="hidden" name="action" value="registrar">

                                <h6 class="section-title"><i class="fas fa-info-circle me-2"></i>1. Datos del Equipo</h6>
                                <div class="row g-3">
                                    <div class="col-md-2">
                                        <label class="form-label fw-bold small">Nro.</label>
                                        <input type="number" name="nroExtintor" class="form-control" required placeholder="#">
                                    </div>
                                    <div class="col-md-3">
                                        <label class="form-label fw-bold small">Código Inventario</label>
                                        <input type="text" name="codigoInventario" class="form-control" required placeholder="Ej: EXT-001">
                                    </div>
                                    <div class="col-md-3">
                                        <label class="form-label fw-bold small">Capacidad (Lbs)</label>
                                        <div class="input-group">
                                            <input type="number" name="capacidadLbs" class="form-control" required>
                                            <span class="input-group-text bg-light">lbs</span>
                                        </div>
                                    </div>
                                    <div class="col-md-4">
                                        <label class="form-label fw-bold small">Ubicación / Aula</label>
                                        <input type="text" name="ubicacionAula" class="form-control" required placeholder="Ej: Laboratorio 1">
                                    </div>

                                    <div class="col-md-6">
                                        <label class="form-label fw-bold small">Fecha Recarga Actual</label>
                                        <input type="date" name="fechaRecargaActual" class="form-control" required>
                                    </div>
                                    <div class="col-md-6">
                                        <label class="form-label fw-bold small text-int-red">Fecha Próxima Recarga</label>
                                        <input type="date" name="fechaProximaRecarga" class="form-control border-danger" required>
                                    </div>
                                </div>

                                <h6 class="section-title"><i class="fas fa-clipboard-check me-2"></i>2. Lista de Chequeo (Inspección)</h6>

                                <div class="row g-3 p-3 bg-light rounded-3 border">
                                    <div class="col-md-3">
                                        <label class="fw-bold small d-block mb-1">Presión</label>
                                        <div class="form-check form-check-inline">
                                            <input class="form-check-input" type="radio" name="presion" value="BUENO" id="presion1" required>
                                            <label class="form-check-label" for="presion1">Bueno</label>
                                        </div>
                                        <div class="form-check form-check-inline">
                                            <input class="form-check-input" type="radio" name="presion" value="MALO" id="presion2">
                                            <label class="form-check-label" for="presion2">Malo</label>
                                        </div>
                                    </div>

                                    <div class="col-md-3">
                                        <label class="fw-bold small d-block mb-1">Sello de Seguridad</label>
                                        <div class="form-check form-check-inline">
                                            <input class="form-check-input" type="radio" name="sello" value="BUENO" id="sello1" required>
                                            <label class="form-check-label" for="sello1">Bueno</label>
                                        </div>
                                        <div class="form-check form-check-inline">
                                            <input class="form-check-input" type="radio" name="sello" value="MALO" id="sello2">
                                            <label class="form-check-label" for="sello2">Malo</label>
                                        </div>
                                    </div>

                                    <div class="col-md-3">
                                        <label class="fw-bold small d-block mb-1">Manómetro</label>
                                        <div class="form-check form-check-inline">
                                            <input class="form-check-input" type="radio" name="manometro" value="BUENO" id="mano1" required>
                                            <label class="form-check-label" for="mano1">Bueno</label>
                                        </div>
                                        <div class="form-check form-check-inline">
                                            <input class="form-check-input" type="radio" name="manometro" value="MALO" id="mano2">
                                            <label class="form-check-label" for="mano2">Malo</label>
                                        </div>
                                    </div>

                                    <div class="col-md-3">
                                        <label class="fw-bold small d-block mb-1">Estado Cilindro</label>
                                        <div class="form-check form-check-inline">
                                            <input class="form-check-input" type="radio" name="cilindro" value="BUENO" id="cil1" required>
                                            <label class="form-check-label" for="cil1">Bueno</label>
                                        </div>
                                        <div class="form-check form-check-inline">
                                            <input class="form-check-input" type="radio" name="cilindro" value="MALO" id="cil2">
                                            <label class="form-check-label" for="cil2">Malo</label>
                                        </div>
                                    </div>

                                    <div class="col-12"><hr class="my-1 text-muted"></div>

                                    <div class="col-md-3">
                                        <label class="fw-bold small d-block mb-1">Manija</label>
                                        <div class="form-check form-check-inline">
                                            <input class="form-check-input" type="radio" name="manija" value="BUENO" id="manija1" required>
                                            <label class="form-check-label" for="manija1">Bueno</label>
                                        </div>
                                        <div class="form-check form-check-inline">
                                            <input class="form-check-input" type="radio" name="manija" value="MALO" id="manija2">
                                            <label class="form-check-label" for="manija2">Malo</label>
                                        </div>
                                    </div>

                                    <div class="col-md-3">
                                        <label class="fw-bold small d-block mb-1">Manguera</label>
                                        <div class="form-check form-check-inline">
                                            <input class="form-check-input" type="radio" name="manguera" value="BUENO" id="manguera1" required>
                                            <label class="form-check-label" for="manguera1">Bueno</label>
                                        </div>
                                        <div class="form-check form-check-inline">
                                            <input class="form-check-input" type="radio" name="manguera" value="MALO" id="manguera2">
                                            <label class="form-check-label" for="manguera2">Malo</label>
                                        </div>
                                    </div>

                                    <div class="col-md-3">
                                        <label class="fw-bold small d-block mb-1">Pintura</label>
                                        <div class="form-check form-check-inline">
                                            <input class="form-check-input" type="radio" name="pintura" value="BUENO" id="pintura1" required>
                                            <label class="form-check-label" for="pintura1">Bueno</label>
                                        </div>
                                        <div class="form-check form-check-inline">
                                            <input class="form-check-input" type="radio" name="pintura" value="MALO" id="pintura2">
                                            <label class="form-check-label" for="pintura2">Malo</label>
                                        </div>
                                    </div>
                                </div>

                                <h6 class="section-title"><i class="fas fa-user-check me-2"></i>3. Datos de Recepción</h6>
                                <div class="row g-3">
                                    <div class="col-md-4">
                                        <label class="form-label fw-bold small">Fecha Recepción</label>
                                        <input type="date" name="fechaRecepcion" class="form-control" required>
                                    </div>
                                    <div class="col-md-8">
                                        <label class="form-label fw-bold small">Nombre del Custodio / Responsable</label>
                                        <input type="text" name="nombreCustodio" class="form-control" required placeholder="Persona que recibe el equipo">
                                    </div>
                                </div>

                                <hr class="my-4">
                                <div class="d-grid gap-2 col-md-6 mx-auto">
                                    <button type="submit" class="btn-save-custom shadow">
                                        <i class="fas fa-save me-2"></i> Guardar Registro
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