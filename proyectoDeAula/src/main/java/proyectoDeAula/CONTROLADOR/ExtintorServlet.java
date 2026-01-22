package proyectoDeAula.CONTROLADOR;

import java.io.IOException;
import java.sql.Date;
import java.sql.SQLException;
import javax.servlet.ServletException;
import javax.servlet.annotation.MultipartConfig;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;
import proyectoDeAula.MODELO.DAOExtintor;
import proyectoDeAula.MODELO.Extintor;
import proyectoDeAula.MODELO.users;

@MultipartConfig
@WebServlet(name = "ExtintorServlet", urlPatterns = {"/ExtintorServlet"})
public class ExtintorServlet extends HttpServlet {

    private DAOExtintor dao;

    @Override
    public void init() throws ServletException {
        try {
            String jdbcURL = getServletContext().getInitParameter("jdbcURL");
            String jdbcUsername = getServletContext().getInitParameter("jdbcUSERName");
            String jdbcPassword = getServletContext().getInitParameter("jdbcPassword");
            dao = new DAOExtintor(jdbcURL, jdbcUsername, jdbcPassword);
        } catch (SQLException ex) {
            throw new ServletException(ex);
        }
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        request.setCharacterEncoding("UTF-8");
        String action = request.getParameter("action");
        
        try {
            // ACEPTAR TANTO "registrar" COMO "actualizar"
            if ("actualizar".equals(action) || "registrar".equals(action)) { 
                
                Extintor e = new Extintor();
                
                // 1. ID (Si existe es Update, si no es 0)
                String idStr = request.getParameter("idExtintor");
                if (idStr != null && !idStr.isEmpty()) {
                    e.setIdExtintor(Integer.parseInt(idStr));
                }

                // 2. FK USUARIO
                String idUserStr = request.getParameter("idUsuario");
                if (idUserStr != null && !idUserStr.isEmpty()) {
                    e.setIdUsuario(Integer.parseInt(idUserStr));
                } else {
                    // Fallback a sesión si no viene en el form (raro en admin)
                    HttpSession session = request.getSession(false);
                    users u = (users) session.getAttribute("usuario");
                    e.setIdUsuario(u != null ? u.getIdUsuario() : 1);
                }

                // 3. DATOS GENERALES
                e.setNroExtintor(parsearEntero(request.getParameter("nroExtintor")));
                e.setCapacidadLbs(parsearEntero(request.getParameter("capacidadLbs")));
                e.setCodigoInventario(request.getParameter("codigoInventario"));
                e.setUbicacionAula(request.getParameter("ubicacionAula"));
                
                // 4. FECHAS (Con manejo de errores seguro)
                e.setFechaRecargaActual(parsearFecha(request.getParameter("fechaRecargaActual")));
                e.setFechaProximaRecarga(parsearFecha(request.getParameter("fechaProximaRecarga")));
                e.setFechaRecepcion(parsearFecha(request.getParameter("fechaRecepcion")));

                // 5. ESTADO FÍSICO
                e.setPresion(request.getParameter("presion"));
                e.setSello(request.getParameter("sello"));
                e.setManometro(request.getParameter("manometro"));
                e.setCilindro(request.getParameter("cilindro"));
                e.setManija(request.getParameter("manija"));
                e.setManguera(request.getParameter("manguera"));
                e.setPintura(request.getParameter("pintura"));
                
                // 6. CUSTODIO
                e.setNombreCustodio(request.getParameter("nombreCustodio")); 

                // GUARDAR EN BD
                boolean ok = dao.guardar(e);

                if (ok) {
                    // REDIRECCIÓN INTELIGENTE
                    if ("registrar".equals(action)) {
                        // Nuevo -> Volver al buscador
                        response.sendRedirect("navegacion?action=irBuscarAdmin&tipo=extintor&msj=registro_ok");
                    } else {
                        // Actualizar -> Volver al mismo detalle
                        response.sendRedirect("navegacion?action=verDetalle&tipo=extintor&id=" + e.getIdExtintor() + "&msj=update_ok");
                    }
                } else {
                    response.sendRedirect("navegacion?action=home&error=db_error");
                }
            } else {
                response.sendRedirect("navegacion?action=home");
            }
            
        } catch (Exception ex) {
            ex.printStackTrace();
            response.sendRedirect("navegacion?action=home&error=" + ex.getMessage());
        }
    }

    // --- MÉTODOS AUXILIARES PARA EVITAR ERRORES NULL ---
    private int parsearEntero(String s) {
        try { return Integer.parseInt(s); } catch (Exception e) { return 0; }
    }

    private Date parsearFecha(String s) {
        try { return Date.valueOf(s); } catch (Exception e) { return null; }
    }
}