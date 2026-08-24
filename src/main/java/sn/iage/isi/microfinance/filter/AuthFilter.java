package sn.iage.isi.microfinance.filter;

import jakarta.servlet.*;
import jakarta.servlet.annotation.WebFilter;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import sn.iage.isi.microfinance.model.User;

import java.io.IOException;

/**
 * Filtre d'authentification (§6). Bloque l'accès aux pages protégées
 * si aucun utilisateur n'est présent en session, et redirige vers /login.
 */
@WebFilter("/*")
public class AuthFilter implements Filter {

    // Chemins accessibles sans être connecté.
    private static final String[] PUBLIC_PATHS = {
            "/login",
            "/index.jsp",
            "/css",
            "/js",
            "/images",
            "/assets"
    };

    @Override
    public void doFilter(ServletRequest req, ServletResponse res, FilterChain chain)
            throws IOException, ServletException {

        HttpServletRequest request = (HttpServletRequest) req;
        HttpServletResponse response = (HttpServletResponse) res;

        String path = request.getRequestURI().substring(request.getContextPath().length());

        // Racine "/" -> laissée passer, index.jsp gère elle-même la redirection.
        if (path.isEmpty() || path.equals("/") || isPublic(path)) {
            chain.doFilter(req, res);
            return;
        }

        HttpSession session = request.getSession(false);
        User user = (session != null) ? (User) session.getAttribute("user") : null;

        if (user == null) {
            response.sendRedirect(request.getContextPath() + "/login");
            return;
        }
        if (path.startsWith("/users") && !"ADMIN".equals(user.getRole())) {
            response.sendError(HttpServletResponse.SC_FORBIDDEN, "Accès réservé aux administrateurs.");
            return;
        }

        chain.doFilter(req, res);
    }

    private boolean isPublic(String path) {
        for (String publicPath : PUBLIC_PATHS) {
            if (path.equals(publicPath) || path.startsWith(publicPath + "/")) {
                return true;
            }
        }
        return false;
    }
}