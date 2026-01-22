package proyectoDeAula.CONTROLADOR;

import proyectoDeAula.MODELO.*;
import java.io.IOException;
import java.sql.SQLException;
import java.util.List;
import javax.servlet.*;
import javax.servlet.annotation.MultipartConfig; // <--- AGREGA ESTO ARRIBA
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.*;

@WebServlet(name = "navegacion", urlPatterns = {"/navegacion"})
@MultipartConfig
public class navegacion extends HttpServlet {

    // Rutas JSP Constantes
    private static final String LOGIN = "/index.jsp";
    private static final String HOME = "/VISTAS/home.jsp";
    private static final String FORM_INCIDENTE = "/VISTAS/formIncidente.jsp";
    private static final String BUSCAR_ADMIN = "/VISTAS/buscarAdmin.jsp";
    private static final String BOTIQUIN_ESTUDIANTE = "/VISTAS/formBotiquinEstudiante.jsp";
    private static final String EXTINTORES = "/VISTAS/formExtintores.jsp";
    private static final String VER_DETALLE = "/VISTAS/verDetalle.jsp";
    private static final String VER_REPORTES = "/VISTAS/reportes.jsp";
    private static final String FORM_REGISTRO = "/VISTAS/registra.jsp";

    // DAOs
    private DAOIncidente daoIncidente;
    private DAOExtintor daoExtintor;
    private DAOBotiquin daoBotiquin;
    private DAOusuario daoUsuario;
    private DAOBotiquinItem daoBotiquinItem;

    @Override
    public void init() throws ServletException {
        try {
            String url = getServletContext().getInitParameter("jdbcURL");
            String user = getServletContext().getInitParameter("jdbcUSERName");
            String pass = getServletContext().getInitParameter("jdbcPassword");

            daoIncidente = new DAOIncidente(url, user, pass);
            daoExtintor = new DAOExtintor(url, user, pass);
            daoBotiquin = new DAOBotiquin(url, user, pass);
            daoUsuario = new DAOusuario(url, user, pass);
            daoBotiquinItem = new DAOBotiquinItem(url, user, pass);
        } catch (SQLException ex) {
            throw new ServletException("Error conectando DAOs: " + ex.getMessage());
        }
    }

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        doPost(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        request.setCharacterEncoding("UTF-8");
        HttpSession sesion = request.getSession(false);

        if (sesion == null || sesion.getAttribute("rol") == null) {
            response.sendRedirect(request.getContextPath() + LOGIN);
            return;
        }

        String action = request.getParameter("action");
        
        // BANDERILLA GLOBAL
        System.out.println(">>>>> SERVLET: Acción recibida = " + action);
        
        if (action == null || action.isEmpty()) {
            action = "home";
        }

        try {
            switch (action) {
                // === NAVEGACIÓN BÁSICA ===
                case "home":
                    request.getRequestDispatcher(HOME).forward(request, response);
                    break;
                case "logout":
                    sesion.invalidate();
                    response.sendRedirect(request.getContextPath() + LOGIN);
                    break;
                case "nuevoIncidente":
                    request.getRequestDispatcher(FORM_INCIDENTE).forward(request, response);
                    break;

                case "botiquinEstudiante":
                    List<BotiquinItem> catalogo = daoBotiquin.listarCatalogo();
                    request.setAttribute("listaCatalogo", catalogo);
                    String rolActual = (String) sesion.getAttribute("rol");
                    request.setAttribute("isAdmin", "ADMIN".equals(rolActual));
                    request.getRequestDispatcher(BOTIQUIN_ESTUDIANTE).forward(request, response);
                    break;

                case "extintores":
                    request.getRequestDispatcher(EXTINTORES).forward(request, response);
                    break;
                case "reporte":
                    request.getRequestDispatcher(VER_REPORTES).forward(request, response);
                    break;

                // === GESTIÓN ADMIN (VISTAS) ===
                case "irBuscarAdmin":
                    if (validarAdmin(sesion, response)) {
                        String tipo = request.getParameter("tipo");
                        if ("usuario".equals(tipo)) {
                            request.setAttribute("lista", daoUsuario.buscarUsuarios(""));
                        }
                        request.setAttribute("tipoSeleccionado", tipo);
                        request.getRequestDispatcher(BUSCAR_ADMIN).forward(request, response);
                    }
                    break;

                case "irRegistro":
                    if (validarAdmin(sesion, response)) {
                        request.getRequestDispatcher(FORM_REGISTRO).forward(request, response);
                    }
                    break;

                // === BÚSQUEDA CENTRALIZADA ===
                case "realizarBusqueda":
                    if (validarAdmin(sesion, response)) {
                        procesarBusqueda(request);
                        request.getRequestDispatcher(BUSCAR_ADMIN).forward(request, response);
                    }
                    break;

                // === VER DETALLE ===
                case "verDetalle":
                    if (validarAdmin(sesion, response)) {
                        procesarDetalle(request, response);
                    }
                    break;

                // === CRUD USUARIOS ===
                case "registrarUsuarioAdmin":
                    if (validarAdmin(sesion, response)) {
                        procesarRegistroUsuarioAdmin(request, response);
                    }
                    break;

                case "actualizarUsuario": // <--- AQUÍ ENTRA TU FORMULARIO
                    System.out.println(">>>>> SERVLET: Entrando al CASE actualizarUsuario");
                    if (validarAdmin(sesion, response)) {
                        procesarActualizacionUsuario(request, response);
                    }
                    break;

                case "eliminarUsuario":
                    if (validarAdmin(sesion, response)) {
                        try {
                            int id = Integer.parseInt(request.getParameter("idUsuario"));
                            String resultado = daoUsuario.eliminarUsuarioSeguro(id);

                            if ("EXITO".equals(resultado)) {
                                response.sendRedirect("navegacion?action=irBuscarAdmin&tipo=usuario&msj=delete_ok");
                            } else {
                                response.sendRedirect("navegacion?action=verDetalle&tipo=usuario&id=" + id + "&error=" + resultado);
                            }
                        } catch (NumberFormatException e) {
                            response.sendRedirect("navegacion?action=home&error=id_invalido");
                        }
                    }
                    break;

                // === ELIMINAR OTROS ===
                case "eliminarExtintor":
                    if (validarAdmin(sesion, response)) {
                        try {
                            int id = Integer.parseInt(request.getParameter("id"));
                            boolean ok = daoExtintor.eliminar(id);
                            if (ok) {
                                response.sendRedirect("navegacion?action=irBuscarAdmin&tipo=extintor&msj=delete_ok");
                            } else {
                                response.sendRedirect("navegacion?action=irBuscarAdmin&tipo=extintor&error=no_eliminado");
                            }
                        } catch (Exception e) {
                            e.printStackTrace();
                            response.sendRedirect("navegacion?action=irBuscarAdmin&tipo=extintor&error=sql");
                        }
                    }
                    break;

                // === REPORTES ===
                case "reporteIncidentes":
                    if (validarAdmin(sesion, response)) {
                        request.setAttribute("listaReporte", daoIncidente.listar());
                        request.setAttribute("tipoReporte", "incidentes");
                        request.getRequestDispatcher(VER_REPORTES).forward(request, response);
                    }
                    break;

                case "reporteBotiquines":
                    if (validarAdmin(sesion, response)) {
                        request.setAttribute("listaReporte", daoBotiquin.buscarRegistros(""));
                        request.setAttribute("tipoReporte", "botiquines");
                        request.getRequestDispatcher(VER_REPORTES).forward(request, response);
                    }
                    break;

                case "reporteExtintores":
                    if (validarAdmin(sesion, response)) {
                        request.setAttribute("listaReporte", daoExtintor.listar());
                        request.setAttribute("tipoReporte", "extintores");
                        request.getRequestDispatcher(VER_REPORTES).forward(request, response);
                    }
                    break;

                case "reporteUsuarios":
                    if (validarAdmin(sesion, response)) {
                        request.setAttribute("listaReporte", daoUsuario.buscarUsuarios(""));
                        request.setAttribute("tipoReporte", "usuarios");
                        request.getRequestDispatcher(VER_REPORTES).forward(request, response);
                    }
                    break;

                default:
                    System.out.println(">>>>> SERVLET: Acción desconocida ("+action+"), yendo a HOME");
                    request.getRequestDispatcher(HOME).forward(request, response);
            }
        } catch (SQLException e) {
            e.printStackTrace();
            response.sendRedirect(request.getContextPath() + "/navegacion?action=home&error=sql");
        }
    }

    // ==========================================
    // MÉTODO CON BANDERILLAS: procesarActualizacionUsuario
    // ==========================================
// EN EL ARCHIVO: proyectoDeAula.CONTROLADOR.navegacion.java

private void procesarActualizacionUsuario(HttpServletRequest request, HttpServletResponse response) throws IOException, ServletException, SQLException {
    System.out.println(">>>>> [SERVLET] 1. Iniciando actualización de usuario...");

    users u = new users();
    
    // --- BANDERILLA 1: VERIFICAR EL ID ---
    String idStr = request.getParameter("idUsuario");
    System.out.println(">>>>> [SERVLET] 2. ID recibido del HTML (name='idUsuario'): '" + idStr + "'");

    try {
        if (idStr == null || idStr.trim().isEmpty()) {
            System.out.println(">>>>> [SERVLET] ¡ALERTA! El ID es NULO o VACÍO. El formulario no lo está enviando.");
            u.setIdUsuario(0);
        } else {
            u.setIdUsuario(Integer.parseInt(idStr));
            System.out.println(">>>>> [SERVLET] ID convertido a entero: " + u.getIdUsuario());
        }
    } catch (NumberFormatException e) {
        System.out.println(">>>>> [SERVLET] ¡ERROR! El ID no es un número válido: " + e.getMessage());
        u.setIdUsuario(0);
    }

    // --- BANDERILLA 2: VERIFICAR DATOS DE TEXTO ---
    u.setNombreApellido(request.getParameter("nombreApellido"));
    u.setCorreoInstituto(request.getParameter("correoInstituto"));
    u.setCarrera(request.getParameter("carrera"));
    u.setRolUsuario(request.getParameter("rolUsuario"));
    u.setEstadoUsuario(request.getParameter("estadoUsuario"));

    System.out.println(">>>>> [SERVLET] 3. Datos recibidos:");
    System.out.println("      - Nombre: " + u.getNombreApellido());
    System.out.println("      - Correo: " + u.getCorreoInstituto());
    System.out.println("      - Carrera: " + u.getCarrera()); // <-- Fíjate si esto llega null
    System.out.println("      - Rol: " + u.getRolUsuario());

    // Cédula
    try {
        String ced = request.getParameter("cedula");
        u.setCedula(Integer.parseInt(ced));
    } catch (Exception e) {
        u.setCedula(0);
        System.out.println(">>>>> [SERVLET] Cédula inválida o vacía");
    }

    // Contraseña
    String pass = request.getParameter("password");
    if (pass != null && !pass.trim().isEmpty()) {
        u.setPassword(pass);
        System.out.println(">>>>> [SERVLET] Se solicitó cambio de contraseña.");
    } else {
        u.setPassword(""); 
        System.out.println(">>>>> [SERVLET] Contraseña vacía (se mantiene la anterior).");
    }

    // --- BANDERILLA 3: LLAMANDO AL DAO ---
    System.out.println(">>>>> [SERVLET] 4. Enviando objeto al DAO...");
    String res = daoUsuario.actualizarUsuarioSeguro(u);
    System.out.println(">>>>> [SERVLET] 5. Respuesta del DAO: " + res);

    if ("EXITO".equals(res)) {
        response.sendRedirect("navegacion?action=irBuscarAdmin&tipo=usuario&msj=update_ok");
    } else {
        request.setAttribute("error", "Error detectado: " + res);
        request.setAttribute("detalle", u);
        request.setAttribute("tipoObjeto", "usuario");
        request.getRequestDispatcher(VER_DETALLE).forward(request, response);
    }
}    
    // ... Resto de métodos privados sin cambios, solo para que compile ...
    
    private void procesarRegistroUsuarioAdmin(HttpServletRequest request, HttpServletResponse response) throws IOException {
        users u = new users();
        u.setNombreApellido(request.getParameter("nombreApellido"));
        u.setCorreoInstituto(request.getParameter("correoInstituto"));
        u.setCarrera(request.getParameter("carrera"));
        u.setPassword(request.getParameter("password"));
        u.setRolUsuario(request.getParameter("rolUsuario"));
        try {
            u.setCedula(Integer.parseInt(request.getParameter("cedula")));
        } catch (Exception e) {
            u.setCedula(0);
        }

        String res = daoUsuario.registrarUsuarioSeguro(u);

        if ("EXITO".equals(res)) {
            response.sendRedirect("navegacion?action=irBuscarAdmin&tipo=usuario&msj=registro_ok");
        } else {
            response.sendRedirect("navegacion?action=irRegistro&error=" + res);
        }
    }

    private boolean validarAdmin(HttpSession sesion, HttpServletResponse response) throws IOException {
        String rol = (String) sesion.getAttribute("rol");
        if (!"ADMIN".equalsIgnoreCase(rol)) {
            response.sendRedirect("navegacion?action=home");
            return false;
        }
        return true;
    }

    private void procesarBusqueda(HttpServletRequest request) throws SQLException {
        String tipo = request.getParameter("tipo");
        String criterio = request.getParameter("criterio");
        if (tipo == null) tipo = "incidente";
        if (criterio == null) criterio = "";
        criterio = criterio.trim();

        List<?> lista = null;
        switch (tipo) {
            case "incidente":
                lista = (criterio.isEmpty()) ? daoIncidente.listar() : daoIncidente.buscarPorCriterio(criterio);
                break;
            case "extintor":
                lista = (criterio.isEmpty()) ? daoExtintor.listar() : daoExtintor.buscarPorCriterio(criterio);
                break;
            case "botiquin":
                lista = daoBotiquin.buscarRegistros(criterio);
                break;
            case "usuario":
                lista = daoUsuario.buscarUsuarios(criterio);
                break;
        }
        request.setAttribute("lista", lista);
        request.setAttribute("tipoSeleccionado", tipo);
        request.setAttribute("criterioBuscado", criterio);
    }

    private void procesarDetalle(HttpServletRequest request, HttpServletResponse response) throws SQLException, ServletException, IOException {
        String tipoDetalle = request.getParameter("tipo");
        int id = 0;
        try {
            id = Integer.parseInt(request.getParameter("id"));
        } catch (NumberFormatException e) {
        }

        switch (tipoDetalle) {
            case "incidente":
                request.setAttribute("detalle", daoIncidente.obtenerPorId(id));
                request.setAttribute("listaEvidencias", daoIncidente.obtenerEvidenciasPorIncidente(id));
                request.setAttribute("listaUsuarios", daoUsuario.listarUsuarios());
                request.setAttribute("listaIncidentes", daoIncidente.listar());
                break;

            case "extintor":
                request.setAttribute("detalle", daoExtintor.obtenerPorId(id));
                request.setAttribute("listaUsuarios", daoUsuario.listarUsuarios());
                break;

            case "botiquin":
                BotiquinRegistro registro = daoBotiquin.obtenerRegistroPorId(id);
                List<BotiquinDetalle> detalles = daoBotiquin.listarDetallePorRegistro(id);

                request.setAttribute("detalle", registro);
                request.setAttribute("insumos", detalles);
                if (registro != null) {
                    request.setAttribute("archivos", registro.getListaArchivos());
                }
                request.setAttribute("listaUsuarios", daoUsuario.listarUsuarios());
                request.setAttribute("listaCatalogo", daoBotiquin.listarCatalogo());
                request.setAttribute("listaReportes", daoBotiquin.buscarRegistros(""));
                break;

            case "usuario":
                request.setAttribute("detalle", daoUsuario.obtenerPorId(id));
                break;
        }

        request.setAttribute("tipoObjeto", tipoDetalle);
        request.getRequestDispatcher(VER_DETALLE).forward(request, response);
    }
}