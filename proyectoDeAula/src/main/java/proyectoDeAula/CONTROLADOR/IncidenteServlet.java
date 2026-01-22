package proyectoDeAula.CONTROLADOR;

import proyectoDeAula.MODELO.*;
import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.StandardCopyOption;
import java.sql.Date;
import java.sql.SQLException;
import java.sql.Time;
import java.util.ArrayList;
import java.util.List;
import javax.servlet.ServletException;
import javax.servlet.annotation.MultipartConfig;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.*;

@WebServlet(name = "IncidenteServlet", urlPatterns = {"/IncidenteServlet"})
@MultipartConfig(
        fileSizeThreshold = 1024 * 1024 * 2,
        maxFileSize = 1024 * 1024 * 10,
        maxRequestSize = 1024 * 1024 * 50
)
public class IncidenteServlet extends HttpServlet {

    private DAOIncidente dao;
    private String rutaDestino;

    @Override
    public void init() throws ServletException {
        this.rutaDestino = getServletContext().getInitParameter("UPLOAD_PATH");
        if (this.rutaDestino == null || this.rutaDestino.isEmpty()) {
            this.rutaDestino = "D:\\SIGUES\\uploads\\incidentes";
        }
        try {
            String jdbcURL = getServletContext().getInitParameter("jdbcURL");
            String jdbcUsername = getServletContext().getInitParameter("jdbcUSERName");
            String jdbcPassword = getServletContext().getInitParameter("jdbcPassword");
            dao = new DAOIncidente(jdbcURL, jdbcUsername, jdbcPassword);
        } catch (SQLException ex) {
            throw new ServletException(ex);
        }
    }
    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        doPost(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        request.setCharacterEncoding("UTF-8");
        String action = request.getParameter("action");

        try {
            if ("eliminar".equalsIgnoreCase(action)) {
                eliminarIncidente(request, response);
            } else if ("actualizar".equalsIgnoreCase(action)) {
                procesarActualizacion(request, response);
            } else if ("eliminarEvidencia".equalsIgnoreCase(action)) {
                eliminarEvidencia(request, response);
            } else {
                HttpSession session = request.getSession(false);
                users usuarioSesion = (session != null) ? (users) session.getAttribute("usuario") : null;
                if (usuarioSesion != null) {
                    registrarIncidente(request, response, usuarioSesion);
                } else {
                    response.sendRedirect("index.jsp");
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
            response.sendRedirect("navegacion?action=home&error=" + e.getMessage());
        }
    }

    private void procesarActualizacion(HttpServletRequest request, HttpServletResponse response) throws Exception {
        Incidente inc = new Incidente();
        inc.setIdIncidente(Integer.parseInt(request.getParameter("idIncidente")));

        String idUserStr = request.getParameter("idUsuario");
        if (idUserStr != null && !idUserStr.isEmpty()) {
            inc.setIdUsuario(Integer.parseInt(idUserStr));
        } else {
            HttpSession s = request.getSession();
            users u = (users) s.getAttribute("usuario");
            inc.setIdUsuario(u.getIdUsuario());
        }

        inc.setTipoIncidente(request.getParameter("tipoIncidente"));
        try { inc.setFecha(Date.valueOf(request.getParameter("fechaIncidente"))); } catch (Exception e) { inc.setFecha(new Date(System.currentTimeMillis())); }
        try {
            String hora = request.getParameter("horaIncidente");
            if (hora.length() == 5) hora += ":00";
            inc.setHora(Time.valueOf(hora));
        } catch (Exception e) { inc.setHora(new Time(System.currentTimeMillis())); }

        inc.setLugar(request.getParameter("lugarIncidente"));
        inc.setActividadRealizada(request.getParameter("actividadRealizada"));
        inc.setDescripcion(request.getParameter("descripInsidente"));
        inc.setHuboTestigos(request.getParameter("huboTestigos"));
        inc.setNombreTestigo(request.getParameter("nombreTestigo"));
        inc.setHuboLesiones(request.getParameter("huboLesiones"));
        inc.setParteCuerpoAfec(request.getParameter("parteCuerpo"));
        inc.setRequirioAtencion(request.getParameter("requirioAtencion"));
        inc.setDescripAtencion(request.getParameter("descripAtencion"));
        inc.setFactoresContribuyentes(request.getParameter("factoresContribuyentes"));
        inc.setPudoEvitar(request.getParameter("pudoEvitar"));
        inc.setCausaPrincipal(request.getParameter("causaPrincipal"));
        inc.setMedidas(request.getParameter("medidas"));
        inc.setReportoCoordina(request.getParameter("reporte"));
        String coord = request.getParameter("nombreCoordinador");
        inc.setNombreCoordinador((coord != null && !coord.isEmpty()) ? coord : "No registrado");
        String cargo = request.getParameter("cargo");
        if (cargo != null) inc.setCargo(cargo);

        boolean ok = dao.actualizarIncidente(inc);

        // =========================================================================
        // LÓGICA NUEVA: REEMPLAZO DE ARCHIVOS Y MOVER EVIDENCIA
        // =========================================================================
        
        File uploadDir = new File(rutaDestino);
        if (!uploadDir.exists()) uploadDir.mkdirs();

        for (Part part : request.getParts()) {
            String partName = part.getName();

            // 1. DETECTAR REEMPLAZO DE ARCHIVO (input name="reemplazoArchivo_ID")
            if (partName.startsWith("reemplazoArchivo_") && part.getSize() > 0) {
                try {
                    int idEvidencia = Integer.parseInt(partName.substring("reemplazoArchivo_".length()));
                    
                    // Guardar nuevo archivo físico
                    String nombreOriginal = getFileName(part);
                    String nombreGuardado = "INC_UPD_" + System.currentTimeMillis() + "_" + nombreOriginal;
                    File archivoDestino = new File(uploadDir, nombreGuardado);
                    try (InputStream input = part.getInputStream()) {
                        Files.copy(input, archivoDestino.toPath(), StandardCopyOption.REPLACE_EXISTING);
                    }

                    // Actualizar BD con datos nuevos (Nombre, Ruta, Tipo)
                    String nuevaRuta = "incidentes/" + nombreGuardado;
                    String nuevoTipo = part.getContentType();
                    
                    dao.reemplazarArchivoEvidencia(idEvidencia, nombreGuardado, nuevaRuta, nuevoTipo);

                } catch (Exception e) {
                    System.out.println("Error reemplazando archivo: " + e.getMessage());
                }
            }
        }

        // 2. DETECTAR MOVIMIENTO DE REPORTE (Selects)
        for (String paramName : request.getParameterMap().keySet()) {
            if (paramName.startsWith("idIncidenteDestino_")) {
                try {
                    String idStr = paramName.substring("idIncidenteDestino_".length());
                    int idEvidencia = Integer.parseInt(idStr);
                    int idNuevoPadre = Integer.parseInt(request.getParameter(paramName));
                    
                    // Si el usuario cambió el ID del incidente en el select
                    if (idNuevoPadre != 0 && idNuevoPadre != inc.getIdIncidente()) {
                         dao.moverEvidencia(idEvidencia, idNuevoPadre);
                    }
                } catch (Exception e) {
                    System.out.println("Error moviendo evidencia: " + e.getMessage());
                }
            }
        }

        // 3. SUBIR NUEVAS EVIDENCIAS (EXTRAS)
        List<Evidencia> nuevasEvidencias = guardarEvidencias(request, "nuevasEvidencias");
        for (Evidencia evi : nuevasEvidencias) {
            dao.agregarEvidencia(inc.getIdIncidente(), evi.getNombreArchivo(), evi.getRutaArchivo(), evi.getTipoArchivo());
        }

        if (ok) {
            response.sendRedirect("navegacion?action=verDetalle&tipo=incidente&id=" + inc.getIdIncidente() + "&msj=update_ok");
        } else {
            response.sendRedirect("navegacion?action=verDetalle&tipo=incidente&id=" + inc.getIdIncidente() + "&error=db_fail");
        }
    }

    private void eliminarEvidencia(HttpServletRequest request, HttpServletResponse response) throws IOException, SQLException {
        int idIncidente = Integer.parseInt(request.getParameter("idIncidente"));
        int idEvidencia = Integer.parseInt(request.getParameter("idEvidencia"));
        dao.eliminarEvidencia(idEvidencia);
        response.sendRedirect("navegacion?action=verDetalle&tipo=incidente&id=" + idIncidente + "&msj=evidencia_deleted");
    }

    private void registrarIncidente(HttpServletRequest request, HttpServletResponse response, users usuario) throws Exception {
        // ... (TU CÓDIGO DE REGISTRO EXISTENTE NO CAMBIA) ...
        // Para ahorrar espacio aquí, asumo que dejas el método registrarIncidente tal cual me lo pasaste
        // Solo asegúrate de que esté dentro de la clase.
        // COPIA PEGA TU METODO registrarIncidente AQUÍ
        Incidente inc = new Incidente();
        String idUserForm = request.getParameter("idUsuario");
        if(idUserForm != null && !idUserForm.isEmpty()) {
             users uTmp = new users();
             uTmp.setIdUsuario(Integer.parseInt(idUserForm));
             usuario = uTmp; 
        }
        try { inc.setFecha(Date.valueOf(request.getParameter("fechaEvento"))); } catch (Exception e) { inc.setFecha(new Date(System.currentTimeMillis())); }
        try { inc.setHora(Time.valueOf(request.getParameter("horaEvento") + ":00")); } catch (Exception e) { inc.setHora(new Time(System.currentTimeMillis())); }
        inc.setTipoIncidente(request.getParameter("tipoEvento"));
        inc.setLugar(request.getParameter("lugarEvento"));
        inc.setActividadRealizada(request.getParameter("actividad"));
        inc.setDescripcion(request.getParameter("descripcion"));
        inc.setHuboTestigos(request.getParameter("testigos"));
        inc.setNombreTestigo(request.getParameter("nombreTestigo"));
        inc.setHuboLesiones(request.getParameter("lesiones"));
        inc.setParteCuerpoAfec(unirValores(request.getParameterValues("parteCuerpo")));
        inc.setRequirioAtencion(request.getParameter("atencion"));
        inc.setDescripAtencion(request.getParameter("descripcionAtencion"));
        inc.setFactoresContribuyentes(unirValores(request.getParameterValues("factores")));
        inc.setPudoEvitar(request.getParameter("pudoEvitar"));
        inc.setCausaPrincipal(request.getParameter("causaPrincipal"));
        inc.setMedidas(request.getParameter("medidas"));
        inc.setReportoCoordina(request.getParameter("reporte"));
        String coord = request.getParameter("nombreCoordinador");
        inc.setNombreCoordinador((coord != null && !coord.isEmpty()) ? coord : "No registrado");
        List<Evidencia> listaEvidencias = guardarEvidencias(request, "evidencias");
        String cargoSeleccionado = request.getParameter("cargo");
        boolean exito = dao.registrarIncidenteCompleto(usuario, cargoSeleccionado, inc, listaEvidencias);
        if (exito) {
            response.sendRedirect("navegacion?action=home&msj=registro_ok");
        } else {
            response.sendRedirect("navegacion?action=nuevoIncidente&error=db_error");
        }
    }

    private void eliminarIncidente(HttpServletRequest request, HttpServletResponse response) throws IOException {
        // ... (TU CÓDIGO ELIMINAR EXISTENTE) ...
        try {
            int id = Integer.parseInt(request.getParameter("id"));
            boolean eliminado = dao.eliminar(id);
            if (eliminado) {
                response.sendRedirect("navegacion?action=irBuscarAdmin&tipo=incidente&msj=delete_ok");
            } else {
                response.sendRedirect("navegacion?action=irBuscarAdmin&tipo=incidente&error=NoSePudoEliminar");
            }
        } catch (Exception e) {
            e.printStackTrace();
            response.sendRedirect("navegacion?action=irBuscarAdmin&tipo=incidente&error=Error_" + e.getMessage());
        }
    }

    private List<Evidencia> guardarEvidencias(HttpServletRequest request, String inputName) throws IOException, ServletException {
        // ... (TU CÓDIGO EXISTENTE) ...
        List<Evidencia> lista = new ArrayList<>();
        File uploadDir = new File(rutaDestino);
        if (!uploadDir.exists()) uploadDir.mkdirs();
        for (Part part : request.getParts()) {
            if (inputName.equals(part.getName()) && part.getSize() > 0 && part.getSubmittedFileName() != null && !part.getSubmittedFileName().isEmpty()) {
                String nombreOriginal = getFileName(part);
                String nombreGuardado = "INC_" + System.currentTimeMillis() + "_" + nombreOriginal;
                File archivoDestino = new File(uploadDir, nombreGuardado);
                try (InputStream input = part.getInputStream()) {
                    Files.copy(input, archivoDestino.toPath(), StandardCopyOption.REPLACE_EXISTING);
                }
                Evidencia evi = new Evidencia();
                evi.setNombreArchivo(nombreGuardado);
                evi.setRutaArchivo("incidentes/" + nombreGuardado); 
                evi.setTipoArchivo(part.getContentType());
                lista.add(evi);
            }
        }
        return lista;
    }

    private String getFileName(Part part) {
        String contentDisp = part.getHeader("content-disposition");
        String[] tokens = contentDisp.split(";");
        for (String token : tokens) {
            if (token.trim().startsWith("filename")) {
                return token.substring(token.indexOf("=") + 2, token.length() - 1).replace("\"", "");
            }
        }
        return "archivo_" + System.currentTimeMillis();
    }

    private String unirValores(String[] valores) {
        if (valores == null || valores.length == 0) return "";
        return String.join(", ", valores);
    }
}