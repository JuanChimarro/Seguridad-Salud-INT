package proyectoDeAula.CONTROLADOR;

import proyectoDeAula.MODELO.*;
import java.io.IOException;
import java.sql.SQLException;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.*;

@WebServlet(name = "RegistroServlet", urlPatterns = {"/RegistroServlet"})
public class RegistroServlet extends HttpServlet {

    private DAOusuario dao;

    @Override
    public void init() throws ServletException {
        try {
            String url = getServletContext().getInitParameter("jdbcURL");
            String user = getServletContext().getInitParameter("jdbcUSERName");
            String pass = getServletContext().getInitParameter("jdbcPassword");
            dao = new DAOusuario(url, user, pass);
        } catch (SQLException ex) {
            throw new ServletException(ex);
        }
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        
        request.setCharacterEncoding("UTF-8");

        // 1. Validar Sesión
        HttpSession session = request.getSession(false);
        if (session == null || session.getAttribute("rol") == null || !"ADMIN".equals(session.getAttribute("rol"))) {
            response.sendRedirect("index.jsp");
            return;
        }

        // 2. Construir Objeto Usuario
        users u = new users();
        
        // Asignamos los parámetros con los nombres CORRECTOS del HTML
        u.setNombreApellido(request.getParameter("nombreApellido")); 
        u.setCorreoInstituto(request.getParameter("correoInstituto")); 
        u.setCarrera(request.getParameter("carrera")); 
        u.setPassword(request.getParameter("password")); 
        u.setRolUsuario(request.getParameter("rolUsuario")); 
        
        try {
            u.setCedula(Integer.parseInt(request.getParameter("cedula")));
        } catch (NumberFormatException e) {
            u.setCedula(0);
        }

        // 3. Llamar al DAO
        String resultado = dao.registrarUsuarioSeguro(u);

        // 4. MANEJO DE MENSAJES (Switch para respuestas específicas)
        switch (resultado) {
            case "EXITO":
                // Éxito: Redirigimos a la lista o home mostrando mensaje verde
                response.sendRedirect("navegacion?action=listar&msj=registro_ok");
                break;

            case "ERROR_CAMPOS_VACIOS":
                enviarError(request, response, u, "Por favor, complete todos los campos obligatorios.");
                break;

            case "ERROR_DUPLICADO":
                enviarError(request, response, u, "El correo institucional o la cédula ya están registrados.");
                break;

            case "ERROR_CEDULA_INVALIDA":
                enviarError(request, response, u, "La cédula ingresada no es válida.");
                break;
            
            case "ERROR_ROL_NO_VALIDO":
                 enviarError(request, response, u, "El rol seleccionado no es válido.");
                 break;

            default:
                // Para errores de SQL o desconocidos
                enviarError(request, response, u, "Ocurrió un error interno: " + resultado);
                break;
        }
    }

    // ==========================================
    // MÉTODO AUXILIAR PARA ENVIAR ERRORES A LA VISTA
    // ==========================================
    private void enviarError(HttpServletRequest request, HttpServletResponse response, users u, String mensaje) 
            throws ServletException, IOException {
        
        // 1. Enviamos el mensaje de error
        request.setAttribute("error", mensaje);
        
        // 2. Enviamos el objeto 'u' para que el formulario NO SE BORRE
        // En tu JSP debes poner value="${usuarioPrevio.nombreApellido}" en los inputs
        request.setAttribute("usuarioPrevio", u); 
        
        // 3. Regresamos al JSP de registro
        request.getRequestDispatcher("/VISTAS/registra.jsp").forward(request, response);
    }
}