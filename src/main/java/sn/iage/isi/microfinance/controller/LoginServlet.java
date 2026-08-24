package sn.iage.isi.microfinance.controller;

import jakarta.servlet.RequestDispatcher;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import sn.iage.isi.microfinance.model.User;
import sn.iage.isi.microfinance.service.UserService;

import java.io.IOException;

/**
 * Gère l'affichage du formulaire de connexion et le traitement de
 * l'authentification (§5).
 */
@WebServlet("/login")
public class LoginServlet extends HttpServlet {

    private final UserService userService = new UserService();

    /**
     * Afficher le formulaire de connexion (ou rediriger si déjà connecté).
     */
    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        HttpSession session = request.getSession(false);

        if (session != null && session.getAttribute("user") != null) {
            response.sendRedirect(request.getContextPath() + "/dashboard");
            return;
        }

        RequestDispatcher dispatcher =
                request.getRequestDispatcher("/WEB-INF/views/login.jsp");

        dispatcher.forward(request, response);
    }

    /**
     * Traiter la soumission du formulaire de connexion.
     */
    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        String login = request.getParameter("login");
        String password = request.getParameter("password");

        try {
            User user = userService.authenticate(login, password);

            HttpSession session = request.getSession();
            session.setAttribute("user", user);

            response.sendRedirect(request.getContextPath() + "/dashboard");

        } catch (IllegalArgumentException e) {

            request.setAttribute("error", e.getMessage());
            request.setAttribute("login", login);

            RequestDispatcher dispatcher =
                    request.getRequestDispatcher("/WEB-INF/views/login.jsp");

            dispatcher.forward(request, response);
        }
    }
}