/**
 * ARCHIVO: js/funcionesUsuario.js
 * DESCRIPCIÓN: Controla la lógica de la gestión de usuarios, eliminaciones, buscador y modales.
 */

// ==========================================
// 1. LÓGICA DEL BUSCADOR (Para buscarAdmin.jsp)
// ==========================================
function configurarBuscador() {
    var tipoSelect = document.getElementById("tipoSelect");
    var input = document.getElementById("criterioInput");
    var ayuda = document.getElementById("textoAyuda");

    if (!tipoSelect || !input) return;

    var tipo = tipoSelect.value;

    if (tipo === "incidente") {
        input.placeholder = "Ej: Caída, Laboratorio...";
        if (ayuda) ayuda.innerHTML = "Busca por tipo, lugar o descripción.";
    } else if (tipo === "extintor") {
        input.placeholder = "Ej: EXT-01, Rectorado...";
        if (ayuda) ayuda.innerHTML = "Busca por código o ubicación.";
    } else if (tipo === "botiquin") {
        input.placeholder = "Ej: Primero A, Aula 3...";
        if (ayuda) ayuda.innerHTML = "Busca por curso, aula o tutor.";
    } else if (tipo === "usuario") {
        input.placeholder = "Ej: Juan, admin@intsuperior...";
        if (ayuda) ayuda.innerHTML = "Busca por nombre, apellido o correo institucional.";
    }
}

document.addEventListener("DOMContentLoaded", function() {
    configurarBuscador();
});


// ==========================================
// 2. VALIDACIÓN DE REGISTRO (Para registra.jsp)
// ==========================================
function validarRegistro() {
    var cedula = document.querySelector('input[name="cedula"]');
    var correo = document.querySelector('input[name="correo"]');
    var pass = document.querySelector('input[name="pass"]');
    
    if (cedula && (cedula.value.length !== 10 || isNaN(cedula.value))) {
        alert("La cédula debe tener 10 dígitos numéricos.");
        cedula.focus();
        cedula.style.border = "2px solid red";
        return false;
    } else if (cedula) {
        cedula.style.border = "";
    }

    if (correo && !correo.value.includes("@")) {
        alert("Por favor, ingrese un correo institucional válido.");
        correo.focus();
        correo.style.border = "2px solid red";
        return false;
    } else if (correo) {
        correo.style.border = "";
    }

    if (pass && pass.value.length < 4) {
        alert("La contraseña es muy corta (mínimo 4 caracteres).");
        pass.focus();
        pass.style.border = "2px solid red";
        return false;
    }

    return true;
}


// ==========================================
// 3. LÓGICA DE ELIMINACIÓN (TODOS LOS MÓDULOS)
// ==========================================

// 3.1 Eliminar Usuario
function confirmarEliminarUsuario(idUsuario) {
    if (confirm("¿Está seguro de que desea eliminar este USUARIO?\nEsta acción no se puede deshacer.")) {
        window.location.href = "navegacion?action=eliminarUsuario&idUsuario=" + idUsuario;
    }
}

// 3.2 Eliminar Incidente (Registro completo)
function confirmarEliminarIncidente(id) {
    if (confirm("¿Está seguro de que desea eliminar este INCIDENTE? (ID: " + id + ")\nSe borrará el registro y todas sus evidencias adjuntas.")) {
        window.location.href = "IncidenteServlet?action=eliminar&id=" + id;
    }
}

// 3.3 Eliminar Extintor
function confirmarEliminarExtintor(id) {
    if (confirm("¿Está seguro de que desea eliminar este EXTINTOR?\nEsta acción no se puede deshacer.")) {
        window.location.href = "navegacion?action=eliminarExtintor&id=" + id;
    }
}

// 3.4 Eliminar Botiquín (REGISTRO COMPLETO)
function confirmarEliminarBotiquin(id) {
    if (!confirm("¡ADVERTENCIA CRÍTICA!\n\n¿Estás seguro de eliminar TODO este registro de botiquín? (ID: "+id+")\nSe borrarán permanentemente:\n- Los datos del aula\n- El inventario de insumos asociado\n- Todos los archivos adjuntos")) {
        return;
    }

    // Creamos un formulario dinámico para enviar la petición POST
    var form = document.createElement("form");
    form.method = "POST";
    form.action = "BotiquinServlet";

    var inputAction = document.createElement("input");
    inputAction.type = "hidden";
    inputAction.name = "action";
    inputAction.value = "eliminarRegistro"; 

    var inputId = document.createElement("input");
    inputId.type = "hidden";
    inputId.name = "idRegistro";
    inputId.value = id;

    form.appendChild(inputAction);
    form.appendChild(inputId);
    document.body.appendChild(form);
    form.submit();
}

// 3.5 Eliminar Archivo de Botiquín (PDF individual)
function eliminarArchivoBotiquin(idArchivo, idRegistro) {
    if(confirm('¿Estás seguro de eliminar este archivo permanentemente?')) {
        window.location.href = 'BotiquinServlet?action=eliminarArchivo&idArchivo=' + idArchivo + '&idRegistro=' + idRegistro;
    }
}

// 3.6 Eliminar Evidencia de Incidente (NUEVO - Para verDetalle.jsp)
// 3.6 Eliminar Evidencia de Incidente (CORREGIDO PARA POST)
function eliminarEvidencia(idEvidencia, idIncidente) {
    if(confirm('¿Estás seguro de eliminar esta evidencia permanentemente?')) {
        
        // Creamos un formulario invisible
        var form = document.createElement("form");
        form.method = "POST";
        form.action = "IncidenteServlet";
        // Importante: Para que el Servlet @MultipartConfig no falle, indicamos el enctype
        form.enctype = "multipart/form-data"; 

        // Input 1: Action
        var inputAction = document.createElement("input");
        inputAction.type = "hidden";
        inputAction.name = "action";
        inputAction.value = "eliminarEvidencia";
        form.appendChild(inputAction);

        // Input 2: ID Evidencia
        var inputIdEv = document.createElement("input");
        inputIdEv.type = "hidden";
        inputIdEv.name = "idEvidencia";
        inputIdEv.value = idEvidencia;
        form.appendChild(inputIdEv);

        // Input 3: ID Incidente (para volver a la pagina correcta)
        var inputIdInc = document.createElement("input");
        inputIdInc.type = "hidden";
        inputIdInc.name = "idIncidente";
        inputIdInc.value = idIncidente;
        form.appendChild(inputIdInc);

        // Agregamos al cuerpo y enviamos
        document.body.appendChild(form);
        form.submit();
    }
}
// Alias para compatibilidad (por si acaso se usa en otro JSP)
function confirmarEliminacionRegistro(id) {
    confirmarEliminarBotiquin(id);
}


// ==========================================
// 4. UTILIDADES DE INTERFAZ (MODALES, VISTA PREVIA)
// ==========================================

/**
 * Abre el modal de vista previa para archivos (PDFs o Imágenes)
 * @param {string} ruta - URL del archivo a mostrar
 * @param {string} nombre - Nombre del archivo para el título
 */
function verArchivoEnModal(ruta, nombre) {
    // 1. Asignar nombre al título
    var titulo = document.getElementById('tituloModalArchivo');
    if (titulo) {
        titulo.innerHTML = '<i class="fas fa-file-alt me-2 text-danger"></i> ' + nombre;
    }
    
    // 2. Cargar archivo en el iframe
    var iframe = document.getElementById('iframeVisor');
    if (iframe) {
        iframe.src = ruta;
    }
    
    // 3. Mostrar Modal (Requiere Bootstrap 5 cargado)
    var modalElement = document.getElementById('modalVistaArchivo');
    if (modalElement) {
        // Usamos la instancia de Bootstrap ya cargada en la ventana
        var myModal = new bootstrap.Modal(modalElement);
        myModal.show();
        
        // 4. Limpiar al cerrar para liberar memoria/detener carga
        modalElement.addEventListener('hidden.bs.modal', function () {
            if (iframe) iframe.src = "";
        });
    }
}