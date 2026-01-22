package proyectoDeAula.CONTROLADOR;

import java.io.IOException;
import java.sql.SQLException;
import java.util.logging.Level;
import java.util.logging.Logger;
import javax.servlet.*;
import javax.servlet.http.*;
import javax.servlet.annotation.WebServlet;
import proyectoDeAula.MODELO.DAOusuario;
import proyectoDeAula.MODELO.users;
import proyectoDeAula.MODELO.usuValido; // Importamos la clase de validación

@WebServlet(name = "login", urlPatterns = {"/login"})
public class login extends HttpServlet {

    private final String LOGIN = "/index.jsp";
    private final String HOME = "/VISTAS/home.jsp";

    DAOusuario objdao;

    @Override
    public void init() throws ServletException {
        // Tu código de conexión (sin cambios)
        String jdbcURL = getServletContext().getInitParameter("jdbcURL");
        String jdbcUSERName = getServletContext().getInitParameter("jdbcUSERName");
        String jdbcPassword = getServletContext().getInitParameter("jdbcPassword");

        try {
            objdao = new DAOusuario(jdbcURL, jdbcUSERName, jdbcPassword);
        } catch (SQLException ex) {
            Logger.getLogger(login.class.getName()).log(Level.SEVERE, null, ex);
        }
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        String correo = request.getParameter("usuario");
        String pass = request.getParameter("password");

        // 1. VALIDACIONES BÁSICAS (Vacíos y Dominio)
        if (correo == null || correo.trim().isEmpty() || pass == null || pass.trim().isEmpty()) {
            enviarAlerta(request, response, "Debe llenar todos los campos");
            return;
        }

        if (!correo.endsWith("@intsuperior.edu.ec")) {
            enviarAlerta(request, response, "Acceso denegado: Use su correo institucional.");
            return;
        }

        // 2. VERIFICAR BLOQUEO PREVIO (Antes de consultar BD)
        if (usuValido.estaBloqueado(correo)) {
            enviarAlerta(request, response, "USUARIO BLOQUEADO. Ha excedido el límite de intentos.");
            return;
        }

        // 3. BUSCAR USUARIO EN BD
        users usuarioEncontrado = objdao.seleccionarPorCorreo(correo);

        if (usuarioEncontrado == null) {
            // Opcional: Podrías contar intentos aquí también si quieres evitar enumeración de usuarios,
            // pero por ahora solo alertamos.
            enviarAlerta(request, response, "El correo ingresado no existe.");
            return;
        }

        // 4. VALIDAR CONTRASEÑA (Lógica de Intentos)
        if (!usuarioEncontrado.getPassword().equals(pass)) {
            
            // Registramos el fallo y obtenemos cuántos quedan
            int restantes = usuValido.registrarFallo(correo);

            if (restantes == -1) {
                // Llegó al intento 3
                enviarAlerta(request, response, "USUARIO BLOQUEADO. Ha alcanzado los 3 intentos fallidos.");
            } else {
                // Aún le quedan intentos (restantes = 2 o 1)
                enviarAlerta(request, response, "Contraseña incorrecta. Le quedan " + restantes + " intentos.");
            }
            return;
        }

        // 5. VALIDAR ESTADO (Usuario inactivo)
        if (!"ACTIVO".equalsIgnoreCase(usuarioEncontrado.getEstadoUsuario())) {
            enviarAlerta(request, response, "Su usuario está INACTIVO. Contacte al administrador.");
            return;
        }

        // 6. ÉXITO (Limpiar fallos y entrar)
        usuValido.limpiarFallos(correo); // Reseteamos el contador a 0

        HttpSession session = request.getSession(true);
        session.setAttribute("usuario", usuarioEncontrado);
        session.setAttribute("rol", usuarioEncontrado.getRolUsuario());

        response.sendRedirect(request.getContextPath() + HOME);
    }

    // Método auxiliar para no repetir código de redirección
    private void enviarAlerta(HttpServletRequest request, HttpServletResponse response, String mensaje) 
            throws ServletException, IOException {
        request.setAttribute("alerta", mensaje);
        request.getRequestDispatcher(LOGIN).forward(request, response);
    }
}