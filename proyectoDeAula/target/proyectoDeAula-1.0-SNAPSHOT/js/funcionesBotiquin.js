/**
 * ARCHIVO: js/funcionesBotiquin.js
 * VERSIÓN: FINAL_DINAMICA
 */

// VARIABLE GLOBAL PARA CONTAR FILAS NUEVAS (IDs temporales)
var contadorFilas = 50000;

// 1. CÁLCULO DE SALDOS (Igual que antes)
function calcularSaldo(input) {
    if (input.disabled) return; 

    let row = input.closest('tr');
    
    let inputAdq = row.querySelector('input[name^="adquirida_"][type="number"]');
    let inputCon = row.querySelector('input[name^="consumo_"][type="number"]');
    
    let adq = (inputAdq && inputAdq.value) ? parseInt(inputAdq.value) : 0;
    let con = (inputCon && inputCon.value) ? parseInt(inputCon.value) : 0;
    
    let saldo = adq - con;
    if(saldo < 0) saldo = 0; 
    
    let inputSaldo = row.querySelector('input[name^="saldo_"]');
    if(inputSaldo) inputSaldo.value = saldo;
}

// 2. HABILITAR MODO EDICIÓN (Igual que antes)
function habilitarEdicionAdmin() {
    console.log("Iniciando modo edición...");

    let btnEditarContainer = document.getElementById('btn-editar-container');
    let btnAgregar = document.getElementById('btn-agregar-item');

    if (btnEditarContainer) btnEditarContainer.style.display = 'none';
    if (btnAgregar) {
        btnAgregar.style.display = 'block'; 
        btnAgregar.classList.remove('d-none');
    }

    let titulo = document.getElementById('tituloFormulario');
    if(titulo) titulo.innerHTML = '<i class="fas fa-edit text-warning me-2"></i> Edición de Catálogo';
    
    let inputTipo = document.getElementById('tipoGuardado');
    if(inputTipo) inputTipo.value = 'SOLO_CATALOGO';

    let header = document.getElementById('header-registro');
    let footer = document.getElementById('footer-registro');
    if(header) header.style.display = 'none'; 
    if(footer) footer.style.display = 'none'; 

    let inputsAdmin = document.querySelectorAll('.campo-admin');
    inputsAdmin.forEach(function(input) {
        input.removeAttribute('readonly');
        input.classList.remove('input-transparente'); 
        input.classList.add('form-control', 'bg-white'); 
        input.removeAttribute('disabled'); // Importante para los selects
    });

    let inputsEstudiante = document.querySelectorAll('.campo-estudiante');
    inputsEstudiante.forEach(function(input) {
        input.value = (input.type === "number") ? "0" : ""; 
        input.setAttribute('disabled', 'true'); 
    });

    let columnasAccion = document.querySelectorAll('.columna-accion');
    columnasAccion.forEach(function(col) {
        col.style.display = 'table-cell';
    });
    
    let btnGuardar = document.getElementById('btn-guardar-texto');
    if (btnGuardar) btnGuardar.innerText = 'Guardar Cambios del Catálogo';
}

// 3. ELIMINAR FILA (Lógica mixta: Visual vs BD)
function eliminarFila(boton, idItem) {
    if(!confirm("¿Estás seguro de eliminar este ítem?")) return;

    // Si tiene ID válido, es un item del catálogo (modo edición catálogo)
    // OJO: En modo "Ver Detalle", usamos la eliminación visual porque el DAO hace Delete/Insert
    let tipoGuardado = document.getElementById('tipoGuardado');
    
    if (tipoGuardado && tipoGuardado.value === 'SOLO_CATALOGO' && idItem) {
        // Lógica de borrar del catálogo maestro
        const form = document.createElement('form');
        form.method = 'POST';
        let mainForm = document.getElementById('formBotiquin');
        form.action = mainForm ? mainForm.action : 'BotiquinServlet';

        const actionInput = document.createElement('input');
        actionInput.type = 'hidden';
        actionInput.name = 'action';
        actionInput.value = 'eliminarItemCatalogo';

        const idInput = document.createElement('input');
        idInput.type = 'hidden';
        idInput.name = 'idItem';
        idInput.value = idItem;

        const tipoInput = document.createElement('input');
        tipoInput.type = 'hidden';
        tipoInput.name = 'tipoGuardado'; 
        tipoInput.value = 'SOLO_CATALOGO'; 

        form.appendChild(actionInput);
        form.appendChild(idInput);
        form.appendChild(tipoInput);
        document.body.appendChild(form);
        form.submit();
    } else {
        // En modo edición de reporte (Ver Detalle), solo borramos la fila visual.
        // Al guardar, el DAO borra todo y guarda solo lo que quedó en la tabla.
        let row = boton.closest('tr');
        row.remove();
    }
}

// 4. AGREGAR FILA DINÁMICA (NUEVO - Para Ver Detalle)
function agregarFilaInsumo() {
    contadorFilas++;
    let idTemp = contadorFilas;
    let tbody = document.getElementById("bodyInsumos");
    
    // Buscamos el select oculto en el JSP para clonar sus opciones
    let templateSelect = document.getElementById("templateSelectCatalogo");
    
    if(!templateSelect) {
        console.error("Error: No se encontró el templateSelectCatalogo en el JSP");
        return;
    }

    let fila = document.createElement("tr");
    
    // Construimos la fila. Nota: el nombre 'idItemNuevo_' es clave para el Servlet.
    fila.innerHTML = `
        <td>
            <input type="hidden" name="idItemOriginal" value="` + idTemp + `">
            
            <select name="idItemNuevo_` + idTemp + `" class="form-select form-select-sm fw-bold" required>
                ` + templateSelect.innerHTML + `
            </select>
        </td>
        <td class="p-1">
            <input type="number" name="adquirida_` + idTemp + `" class="form-control form-control-sm text-center border-0 bg-white" value="0" oninput="calcularSaldo(this)">
        </td>
        <td class="p-1">
            <input type="number" name="consumo_` + idTemp + `" class="form-control form-control-sm text-center border-0" value="0" oninput="calcularSaldo(this)">
        </td>
        <td class="p-1 bg-light">
            <input type="number" name="saldo_` + idTemp + `" class="form-control form-control-sm text-center border-0 bg-transparent fw-bold" value="0" readonly>
        </td>
        <td class="p-1">
            <input type="date" name="vence_` + idTemp + `" class="form-control form-control-sm border-0">
        </td>
        <td class="text-center">
            <button type="button" class="btn btn-sm btn-outline-danger border-0" onclick="eliminarFila(this, null)">
                <i class="fas fa-trash"></i>
            </button>
        </td>
    `;
    tbody.appendChild(fila);
}

// 5. VALIDACIÓN (Igual que antes)
function validarFormulario() {
    var formulario = document.getElementById('formBotiquin');
    if (formulario) formulario.enctype = "multipart/form-data";
    return true; 
}

// 6. AUTO-ACTIVACIÓN (Igual que antes)
document.addEventListener("DOMContentLoaded", function() {
    var flagEdicion = document.getElementById("flag-mantener-edicion");
    if (flagEdicion && flagEdicion.value === "true") {
        habilitarEdicionAdmin();
    }
});