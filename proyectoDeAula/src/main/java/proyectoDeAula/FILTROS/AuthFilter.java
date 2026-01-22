package proyectoDeAula.FILTROS;

import java.io.IOException;
import javax.servlet.*;
import javax.servlet.http.*;
import proyectoDeAula.MODELO.users;

public class AuthFilter implements Filter {

    // 🔴 1. MÉTODO OBLIGATORIO: INIT (Se ejecuta al arrancar el servidor)
    @Override
    public void init(FilterConfig filterConfig) throws ServletException {
        // Se puede dejar vacío, pero debe existir.
    }

    @Override
    public void doFilter(ServletRequest req, ServletResponse res, FilterChain chain)
            throws IOException, ServletException {

        HttpServletRequest request = (HttpServletRequest) req;
        HttpServletResponse response = (HttpServletResponse) res;

        String uri = request.getRequestURI();
        String context = request.getContextPath();

        // ===============================
        // 2. PERMITIR RECURSOS PÚBLICOS
        // ===============================
        // Agregué: uri.equals(context + "/") para permitir la raiz y que el welcome-file actúe
        if (uri.equals(context + "/")
                || uri.endsWith("index.jsp")
                || uri.contains("/css/")
                || uri.contains("/img/")
                || uri.contains("/bootstrap/")
                || uri.contains("login")
                || uri.contains("RegistroServlet")) { // Agregué RegistroServlet por si acaso

            chain.doFilter(req, res);
            return;
        }

        // ===============================
        // 3. VALIDAR SESIÓN REAL
        // ===============================
        HttpSession sesion = request.getSession(false);
        users usuario = null;

        if (sesion != null) {
            usuario = (users) sesion.getAttribute("usuario");
        }

        // ===============================
        // 4. SI NO HAY USUARIO → LOGIN
        // ===============================
        if (usuario == null) {
            response.sendRedirect(context + "/index.jsp");
            return;
        }

        // ===============================
        // 5. TODO OK → CONTINÚA
        // ===============================
        chain.doFilter(req, res);
    }

    // 🔴 6. MÉTODO OBLIGATORIO: DESTROY (Se ejecuta al detener el servidor)
    @Override
    public void destroy() {
        // Se puede dejar vacío, pero debe existir.
    }
}
