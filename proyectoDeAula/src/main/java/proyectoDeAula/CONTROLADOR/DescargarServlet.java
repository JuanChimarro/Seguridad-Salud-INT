package proyectoDeAula.CONTROLADOR;

import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.OutputStream;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

@WebServlet(name = "DescargarServlet", urlPatterns = {"/DescargarServlet"})
public class DescargarServlet extends HttpServlet {

    // === CONFIGURACIÓN DE RUTAS ===
    // Nota: Asegúrate de que estas carpetas existan en tu disco D:
    private static final String RUTA_BASE = "D:\\SIGUES\\uploads\\";
    
    // Subcarpetas específicas
    private static final String CARPETA_BOTIQUIN = "incidentes\\botiquines\\";
    private static final String CARPETA_INCIDENTES = "incidentes\\"; 

    protected void processRequest(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        String nombreArchivo = request.getParameter("file"); // Solo el nombre, ej: evidencia.pdf
        String tipo = request.getParameter("tipo");          // ej: 'botiquin', 'incidente'

        // 1. Validaciones de Seguridad
        if (nombreArchivo == null || nombreArchivo.trim().isEmpty()) {
            response.sendError(HttpServletResponse.SC_BAD_REQUEST, "Falta el nombre del archivo.");
            return;
        }

        // Evitar "Path Traversal" (Hackeo para leer otros archivos del disco)
        // Rechazamos si tiene ".." o barras de directorio, queremos SOLO el nombre
        if (nombreArchivo.contains("..") || nombreArchivo.contains("/") || nombreArchivo.contains("\\")) {
            response.sendError(HttpServletResponse.SC_FORBIDDEN, "Nombre de archivo inválido por seguridad.");
            return;
        }

        // 2. Construir la ruta absoluta
        String rutaFinal = RUTA_BASE;

        if ("botiquin".equals(tipo)) {
            rutaFinal += CARPETA_BOTIQUIN;
        } else if ("incidente".equals(tipo)) {
            rutaFinal += CARPETA_INCIDENTES;
        } else {
            // Por seguridad, si no coincide el tipo, no dejamos descargar nada o lo mandamos a una carpeta general
            rutaFinal += "otros\\"; 
        }

        // Ruta completa: D:\SIGUES\\uploads\incidentes\botiquines\miArchivo.pdf
        File archivo = new File(rutaFinal + nombreArchivo);

        // 3. Servir el archivo
        if (archivo.exists() && !archivo.isDirectory()) {
            
            // Detectar tipo MIME (PDF, JPG, PNG, etc.) auto-magicamente
            String mimeType = getServletContext().getMimeType(archivo.getAbsolutePath());
            if (mimeType == null) {
                mimeType = "application/octet-stream"; // Tipo genérico binario
            }

            response.setContentType(mimeType);
            response.setContentLength((int) archivo.length());

            // "inline" abre en el navegador (ej: PDF). Cambia a "attachment" para forzar descarga.
            String headerKey = "Content-Disposition";
            String headerValue = String.format("inline; filename=\"%s\"", archivo.getName());
            response.setHeader(headerKey, headerValue);

            // Escribir el archivo en la respuesta
            try (FileInputStream in = new FileInputStream(archivo);
                 OutputStream out = response.getOutputStream()) {

                byte[] buffer = new byte[4096];
                int bytesRead;

                while ((bytesRead = in.read(buffer)) != -1) {
                    out.write(buffer, 0, bytesRead);
                }
            }
        } else {
            response.sendError(HttpServletResponse.SC_NOT_FOUND, "El archivo solicitado no existe en el servidor.");
        }
    }

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        processRequest(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        processRequest(request, response);
    }
}