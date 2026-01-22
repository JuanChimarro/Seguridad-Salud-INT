package proyectoDeAula.CONTROLADOR;

import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.StandardCopyOption;
import java.sql.Date;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.Enumeration;
import java.util.List;
import javax.servlet.ServletException;
import javax.servlet.annotation.MultipartConfig;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.Part;
import proyectoDeAula.MODELO.*;

@MultipartConfig(
        fileSizeThreshold = 1024 * 1024 * 2, // 2MB
        maxFileSize = 1024 * 1024 * 10,      // 10MB
        maxRequestSize = 1024 * 1024 * 50    // 50MB
)
@WebServlet(name = "BotiquinServlet", urlPatterns = {"/BotiquinServlet"})
public class BotiquinServlet extends HttpServlet {

    private static final String VISTA_BOTIQUIN = "/VISTAS/formBotiquinEstudiante.jsp";
    private static final String UPLOAD_BASE_PATH = "D:\\SIGUES\\uploads\\botiquines";

    // --- INSTANCIAS DAO ---
    private DAOBotiquin getDAO() throws SQLException {
        String url = getServletContext().getInitParameter("jdbcURL");
        String user = getServletContext().getInitParameter("jdbcUSERName");
        String pass = getServletContext().getInitParameter("jdbcPassword");
        return new DAOBotiquin(url, user, pass);
    }

    private DAOusuario getDAOUsuario() throws SQLException {
        String url = getServletContext().getInitParameter("jdbcURL");
        String user = getServletContext().getInitParameter("jdbcUSERName");
        String pass = getServletContext().getInitParameter("jdbcPassword");
        return new DAOusuario(url, user, pass);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        request.setCharacterEncoding("UTF-8");
        String action = request.getParameter("action");
        String tipoGuardado = request.getParameter("tipoGuardado");

        try {
            DAOBotiquin dao = getDAO();

            // 1. EDICIÓN DEL CATÁLOGO (Solo Admin)
            if ("SOLO_CATALOGO".equals(tipoGuardado) && !"eliminarItemCatalogo".equals(action)) {
                procesarEdicionCatalogo(request, dao);
                request.setAttribute("mantenerEdicion", true);
                cargarDatosVista(request, dao);
                request.getRequestDispatcher(VISTA_BOTIQUIN).forward(request, response);
                return;
            }

            // 2. REGISTRO NUEVO
            if ("REGISTRO_NORMAL".equals(tipoGuardado)) {
                procesarRegistroNormal(request, dao);
                response.sendRedirect(request.getContextPath() + "/navegacion?action=home&msj=registro_ok");

            // 3. ACTUALIZAR (Ver Detalle)
            } else if ("actualizar".equals(action)) {
                procesarActualizacion(request, dao);
                String id = request.getParameter("idRegistro");
                response.sendRedirect(request.getContextPath() + "/navegacion?action=verDetalle&tipo=botiquin&id=" + id + "&msj=update_ok");

            // 4. ELIMINAR REGISTRO COMPLETO
            } else if ("eliminarRegistro".equals(action)) {
                int id = parsearEntero(request.getParameter("idRegistro"));
                dao.eliminarRegistroCompleto(id);
                response.sendRedirect(request.getContextPath() + "/navegacion?action=irBuscarAdmin&tipo=botiquin&msj=delete_ok");

            // 5. ELIMINAR ARCHIVO INDIVIDUAL
            } else if ("eliminarArchivo".equals(action)) {
                int idArch = parsearEntero(request.getParameter("idArchivo"));
                String idReg = request.getParameter("idRegistro");
                dao.eliminarArchivo(idArch);
                response.sendRedirect(request.getContextPath() + "/navegacion?action=verDetalle&tipo=botiquin&id=" + idReg);

            // 6. AGREGAR ÍTEM AL CATÁLOGO
            } else if ("agregarItemCatalogo".equals(action)) {
                BotiquinItem item = new BotiquinItem();
                item.setInsumoMedico(request.getParameter("nuevoNombre"));
                item.setPresentacion(request.getParameter("nuevaPresentacion"));
                item.setCantidadRequerida(parsearEntero(request.getParameter("nuevoReq")));

                boolean guardado = dao.insertarItemCatalogo(item);
                
                request.setAttribute("mensaje", guardado ? "Insumo agregado correctamente." : "No se pudo guardar el insumo.");
                request.setAttribute("tipoAlerta", guardado ? "success" : "danger");
                
                request.setAttribute("mantenerEdicion", true);
                cargarDatosVista(request, dao);
                request.getRequestDispatcher(VISTA_BOTIQUIN).forward(request, response);

            // 7. ELIMINAR ÍTEM DEL CATÁLOGO
            } else if ("eliminarItemCatalogo".equals(action)) {
                int idItem = parsearEntero(request.getParameter("idItem"));
                try {
                    boolean eliminado = dao.eliminarItemCatalogo(idItem);
                    request.setAttribute("mensaje", eliminado ? "Ítem eliminado del catálogo." : "Ítem no encontrado.");
                    request.setAttribute("tipoAlerta", eliminado ? "success" : "warning");
                } catch (SQLException e) {
                    // Traducción específica para error de FK
                    request.setAttribute("mensaje", "No se puede eliminar: El ítem está siendo usado en registros históricos.");
                    request.setAttribute("tipoAlerta", "danger");
                }
                request.setAttribute("mantenerEdicion", true);
                cargarDatosVista(request, dao);
                request.getRequestDispatcher(VISTA_BOTIQUIN).forward(request, response);
            }

        } catch (Exception e) {
            e.printStackTrace();
            // AQUI USAMOS EL TRADUCTOR DE ERRORES
            String mensajeAmigable = obtenerMensajeAmigable(e);
            
            // Si estamos en un flujo que espera redirección (como actualizar), redirigimos con el error en la URL
            if ("actualizar".equals(action) || "REGISTRO_NORMAL".equals(tipoGuardado)) {
                String id = request.getParameter("idRegistro");
                String destino = (id != null) ? 
                    "/navegacion?action=verDetalle&tipo=botiquin&id=" + id + "&error=" + java.net.URLEncoder.encode(mensajeAmigable, "UTF-8") :
                    "/navegacion?action=home&error=" + java.net.URLEncoder.encode(mensajeAmigable, "UTF-8");
                response.sendRedirect(request.getContextPath() + destino);
            } else {
                // Si es una vista directa (como el catálogo), mandamos el atributo
                request.setAttribute("mensaje", mensajeAmigable);
                request.setAttribute("tipoAlerta", "danger");
                if (!response.isCommitted()) {
                    try { cargarDatosVista(request, getDAO()); } catch(Exception ex){}
                    request.getRequestDispatcher(VISTA_BOTIQUIN).forward(request, response);
                }
            }
        }
    }

    // ====================================================================
    // TRADUCTOR DE ERRORES (Hace las alertas entendibles)
    // ====================================================================
    private String obtenerMensajeAmigable(Exception e) {
        String msg = e.getMessage();
        if (msg == null) return "Ocurrió un error inesperado.";

        if (msg.contains("Data too long")) {
            return "Error: El nombre de un archivo o un campo de texto es demasiado largo. Intenta acortar el nombre del archivo.";
        }
        if (msg.contains("foreign key")) {
            return "No se puede realizar la acción porque este registro está vinculado a otros datos del sistema.";
        }
        if (msg.contains("Duplicate entry")) {
            return "Ya existe un registro con ese código o nombre en el sistema.";
        }
        if (msg.contains("Communications link failure")) {
            return "Error de conexión con la base de datos. Verifique su red.";
        }
        if (msg.contains("Access denied")) {
            return "Acceso denegado a la base de datos o carpeta de archivos.";
        }
        // Mensajes personalizados lanzados por nosotros
        if (msg.contains("VALIDACION:")) {
            return msg.replace("VALIDACION:", "").trim();
        }
        
        return "Error del sistema: " + msg;
    }

    // ====================================================================
    // PROCESAMIENTO DE ACTUALIZACIÓN
    // ====================================================================
    private void procesarActualizacion(HttpServletRequest request, DAOBotiquin dao) throws Exception {
        BotiquinRegistro reg = new BotiquinRegistro();
        int idRegistroActual = parsearEntero(request.getParameter("idRegistro"));
        reg.setIdBotiquinRegistro(idRegistroActual);
        reg.setIdUsuario(parsearEntero(request.getParameter("idUsuario")));
        reg.setCursoParalelo(request.getParameter("cursoParalelo"));
        reg.setAula(parsearEntero(request.getParameter("aula")));
        reg.setCodigoBotiquin(request.getParameter("codigoBotiquin"));
        
        String tutor = request.getParameter("recibeTutor");
        if (tutor == null) tutor = request.getParameter("tutor");
        reg.setRecibeTutor((tutor != null && !tutor.trim().isEmpty()) ? tutor : "Pendiente");

        // 1. INSUMOS
        List<BotiquinDetalle> detallesParaGuardar = new ArrayList<>();
        String[] idsOriginales = request.getParameterValues("idItemOriginal");

        if (idsOriginales != null) {
            for (String idOri : idsOriginales) {
                int idFila = parsearEntero(idOri);
                int idProducto = parsearEntero(request.getParameter("idItemNuevo_" + idOri));
                if (idProducto == 0) continue; 

                int idDestinoSeleccionado = parsearEntero(request.getParameter("idReporteDestinoInsumo_" + idOri));
                if (idDestinoSeleccionado == 0) idDestinoSeleccionado = idRegistroActual;

                BotiquinDetalle det = new BotiquinDetalle();
                det.setIdBotiquinDetalle(idFila);
                det.setIdBotiquinItem(idProducto);
                det.setIdBotiquinRegistro(idDestinoSeleccionado);
                det.setCantidadAdquirida(parsearEntero(request.getParameter("adquirida_" + idOri)));
                det.setConsumo(parsearEntero(request.getParameter("consumo_" + idOri)));
                det.setSaldo(parsearEntero(request.getParameter("saldo_" + idOri)));
                
                String fecha = request.getParameter("vence_" + idOri);
                if (fecha != null && !fecha.isEmpty()) {
                    det.setFechaExpiracion(Date.valueOf(fecha));
                } else {
                    det.setFechaExpiracion(new Date(System.currentTimeMillis()));
                }

                if (idDestinoSeleccionado == idRegistroActual) {
                    detallesParaGuardar.add(det);
                } else {
                    if (idFila < 50000) dao.moverInsumo(idFila, idDestinoSeleccionado);
                    else dao.insertarInsumoIndividual(det);
                }
            }
        }

        // 2. ARCHIVOS NUEVOS
        List<BotiquinArchivo> nuevosArchivos = guardarArchivosFisicos(request, "nuevosArchivos", "BOT_");

        // 3. ARCHIVOS EXISTENTES (METADATA)
        List<BotiquinArchivo> archivosEditados = new ArrayList<>();
        Enumeration<String> params = request.getParameterNames();
        while (params.hasMoreElements()) {
            String paramName = params.nextElement();
            if (paramName.startsWith("nombreArchivo_")) { 
                String idArchStr = paramName.substring("nombreArchivo_".length());
                int idArchivo = parsearEntero(idArchStr);
                String nuevoNombre = request.getParameter(paramName);
                String nuevaRuta = request.getParameter("rutaArchivo_" + idArchStr);
                String nuevoTipo = request.getParameter("tipoArchivo_" + idArchStr);
                int nuevoDestino = parsearEntero(request.getParameter("idRegistroDestinoArchivo_" + idArchStr));
                if (nuevoDestino == 0) nuevoDestino = idRegistroActual;

                if (nuevaRuta != null) {
                    BotiquinArchivo arch = new BotiquinArchivo();
                    arch.setIdBotiquinArchivo(idArchivo);
                    arch.setNombreArchivo(nuevoNombre);
                    arch.setRutaArchivo(nuevaRuta);
                    arch.setTipoArchivo(nuevoTipo);
                    arch.setIdRegistroDestino(nuevoDestino);
                    archivosEditados.add(arch);
                }
            }
        }

        dao.actualizarRegistroCompleto(reg, detallesParaGuardar, nuevosArchivos, archivosEditados);

        // 4. REEMPLAZO DE ARCHIVOS FÍSICOS
        procesarReemplazoArchivos(request, dao);
    }

    // ====================================================================
    // GESTIÓN DE ARCHIVOS CON VALIDACIÓN
    // ====================================================================
    
    private void procesarReemplazoArchivos(HttpServletRequest request, DAOBotiquin dao) throws Exception {
        File uploadDir = new File(UPLOAD_BASE_PATH);
        if (!uploadDir.exists()) uploadDir.mkdirs();

        for (Part part : request.getParts()) {
            String partName = part.getName();
            if (partName.startsWith("reemplazoArchivo_") && part.getSize() > 0) {
                int idArchivo = parsearEntero(partName.substring("reemplazoArchivo_".length()));
                
                String nombreOriginal = getFileName(part);
                
                // VALIDACIÓN: Lanzar excepción controlada si el nombre es muy largo
                if (nombreOriginal.length() > 200) {
                    throw new Exception("VALIDACION: El nombre del archivo de reemplazo '" + nombreOriginal + "' es demasiado largo (Máx 200 caracteres). Renómbrelo.");
                }

                String nombreGuardado = "BOT_UPD_" + System.currentTimeMillis() + "_" + nombreOriginal;
                File archivoDestino = new File(uploadDir, nombreGuardado);
                
                try (InputStream input = part.getInputStream()) {
                    Files.copy(input, archivoDestino.toPath(), StandardCopyOption.REPLACE_EXISTING);
                }

                String nuevaRuta = "uploads/botiquines/" + nombreGuardado;
                String nuevoTipo = part.getContentType();
                
                dao.reemplazarArchivoBotiquin(idArchivo, nombreGuardado, nuevaRuta, nuevoTipo);
            }
        }
    }

    private List<BotiquinArchivo> guardarArchivosFisicos(HttpServletRequest request, String inputName, String prefix) throws Exception {
        List<BotiquinArchivo> lista = new ArrayList<>();
        File uploadDir = new File(UPLOAD_BASE_PATH);
        if (!uploadDir.exists()) uploadDir.mkdirs();

        for (Part part : request.getParts()) {
            boolean esInputValido = (part.getName().equals(inputName) || part.getName().equals("archivoPDF"));

            if (esInputValido && part.getSize() > 0 && part.getSubmittedFileName() != null && !part.getSubmittedFileName().isEmpty()) {
                String nombreOriginal = getFileName(part);
                
                // VALIDACIÓN: Control de longitud antes de guardar
                if (nombreOriginal.length() > 200) {
                    throw new Exception("VALIDACION: El archivo '" + nombreOriginal + "' tiene un nombre muy largo (Máx 200 caracteres). Renómbrelo.");
                }

                String nombreGuardado = prefix + System.currentTimeMillis() + "_" + nombreOriginal;
                File archivoDestino = new File(uploadDir, nombreGuardado);

                try (InputStream input = part.getInputStream()) {
                    Files.copy(input, archivoDestino.toPath(), StandardCopyOption.REPLACE_EXISTING);
                }

                BotiquinArchivo a = new BotiquinArchivo();
                a.setNombreArchivo(nombreGuardado);
                a.setRutaArchivo("uploads/botiquines/" + nombreGuardado);
                a.setTipoArchivo(part.getContentType());
                lista.add(a);
            }
        }
        return lista;
    }

    // ====================================================================
    // MÉTODOS DE APOYO
    // ====================================================================

    private void procesarRegistroNormal(HttpServletRequest request, DAOBotiquin dao) throws Exception {
        BotiquinRegistro reg = new BotiquinRegistro();
        reg.setCursoParalelo(request.getParameter("cursoParalelo"));
        reg.setAula(parsearEntero(request.getParameter("aula")));
        reg.setCodigoBotiquin(request.getParameter("codigoBotiquin"));

        String tutor = request.getParameter("tutor");
        if (tutor == null) tutor = request.getParameter("recibeTutor");
        reg.setRecibeTutor((tutor != null && !tutor.trim().isEmpty()) ? tutor : "Pendiente");

        String idUsuarioParam = request.getParameter("idUsuario");
        if (idUsuarioParam != null && !idUsuarioParam.isEmpty()) {
            reg.setIdUsuario(parsearEntero(idUsuarioParam));
        } else {
            users usuarioSesion = (users) request.getSession().getAttribute("usuario");
            reg.setIdUsuario(usuarioSesion != null ? usuarioSesion.getIdUsuario() : 1);
        }

        List<BotiquinDetalle> detalles = new ArrayList<>();
        List<BotiquinItem> catalogo = dao.listarCatalogo();

        for (BotiquinItem item : catalogo) {
            int idItem = item.getIdBotiquinItem();
            String strAdq = request.getParameter("adquirida_" + idItem);

            if (strAdq != null && !strAdq.isEmpty()) {
                BotiquinDetalle det = new BotiquinDetalle();
                det.setIdBotiquinItem(idItem);
                det.setCantidadAdquirida(parsearEntero(strAdq));
                det.setConsumo(parsearEntero(request.getParameter("consumo_" + idItem)));
                det.setSaldo(parsearEntero(request.getParameter("saldo_" + idItem)));
                try {
                    String f = request.getParameter("vence_" + idItem);
                    if (f != null && !f.isEmpty()) {
                        det.setFechaExpiracion(Date.valueOf(f));
                    } else {
                        det.setFechaExpiracion(new Date(System.currentTimeMillis()));
                    }
                } catch (Exception e) {
                    det.setFechaExpiracion(new Date(System.currentTimeMillis()));
                }
                detalles.add(det);
            }
        }

        List<BotiquinArchivo> archivos = guardarArchivosFisicos(request, "nuevosArchivos", "BOT_");
        dao.registrarCompleto(reg, detalles, archivos);
    }

    private void procesarEdicionCatalogo(HttpServletRequest request, DAOBotiquin dao) throws SQLException {
        List<BotiquinItem> itemsActuales = dao.listarCatalogo();
        for (BotiquinItem item : itemsActuales) {
            int id = item.getIdBotiquinItem();
            String nuevoNombre = request.getParameter("nombreItem_" + id);
            String nuevaPres = request.getParameter("presentacion_" + id);
            String nuevoReqStr = request.getParameter("req_" + id);

            if (nuevoNombre != null) {
                BotiquinItem itemUpd = new BotiquinItem();
                itemUpd.setIdBotiquinItem(id);
                itemUpd.setInsumoMedico(nuevoNombre);
                itemUpd.setPresentacion(nuevaPres);
                itemUpd.setCantidadRequerida(parsearEntero(nuevoReqStr));
                dao.actualizarItemCatalogo(itemUpd);
            }
        }
        request.setAttribute("mensaje", "Catálogo actualizado correctamente.");
        request.setAttribute("tipoAlerta", "success");
    }

    private void cargarDatosVista(HttpServletRequest request, DAOBotiquin dao) throws SQLException {
        request.setAttribute("listaCatalogo", dao.listarCatalogo());
        request.setAttribute("listaUsuarios", getDAOUsuario().listarUsuarios());
        request.setAttribute("isAdmin", true);
    }

    private int parsearEntero(String valor) {
        if (valor == null || valor.trim().isEmpty()) return 0;
        try { return Integer.parseInt(valor.trim()); } 
        catch (NumberFormatException e) { return 0; }
    }

    private String getFileName(Part part) {
        String contentDisp = part.getHeader("content-disposition");
        for (String token : contentDisp.split(";")) {
            if (token.trim().startsWith("filename")) {
                return token.substring(token.indexOf("=") + 2, token.length() - 1).replace("\"", "");
            }
        }
        return "archivo_" + System.currentTimeMillis();
    }
}