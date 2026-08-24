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
import java.util.List;

/**
 * Gestion des utilisateurs (§3, §5) — réservé au rôle ADMIN
 * (contrôle d'accès fait dans AuthFilter).
 */
@WebServlet({"/users", "/users/*"})
public class UserServlet extends HttpServlet {

    private final UserService userService = new UserService();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        String path = request.getPathInfo();

        if (path == null || path.equals("/")) {
            listUsers(request, response);
        } else if (path.equals("/new")) {
            showForm(request, response, null);
        } else if (path.equals("/edit")) {
            showEditForm(request, response);
        } else if (path.equals("/activate")) {
            activateUser(request, response);
        } else if (path.equals("/deactivate")) {
            deactivateUser(request, response);
        } else {
            response.sendError(HttpServletResponse.SC_NOT_FOUND);
        }
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        request.setCharacterEncoding("UTF-8");

        String path = request.getPathInfo();

        if ("/create".equals(path)) {
            createUser(request, response);
        } else if ("/update".equals(path)) {
            updateUser(request, response);
        } else {
            response.sendError(HttpServletResponse.SC_NOT_FOUND);
        }
    }

    private void listUsers(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        HttpSession session = request.getSession(false);

        if (session != null && session.getAttribute("error") != null) {
            request.setAttribute("error", session.getAttribute("error"));
            session.removeAttribute("error");
        }

        List<User> users = userService.findAll();

        request.setAttribute("users", users);

        request.getRequestDispatcher(
                "/WEB-INF/views/users/list.jsp"
        ).forward(request, response);
    }

    private void showForm(HttpServletRequest request, HttpServletResponse response, User user)
            throws ServletException, IOException {

        request.setAttribute("editUser", user);

        request.getRequestDispatcher(
                "/WEB-INF/views/users/form.jsp"
        ).forward(request, response);
    }

    private void showEditForm(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        Long id = parseId(request, response);

        if (id == null) {
            return;
        }

        User user = userService.findById(id);

        if (user == null) {
            response.sendError(HttpServletResponse.SC_NOT_FOUND, "Utilisateur introuvable");
            return;
        }

        showForm(request, response, user);
    }

    private void createUser(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        try {
            userService.createUser(
                    request.getParameter("nom"),
                    request.getParameter("prenom"),
                    request.getParameter("login"),
                    request.getParameter("password"),
                    request.getParameter("role")
            );

            response.sendRedirect(request.getContextPath() + "/users");

        } catch (IllegalArgumentException e) {
            request.setAttribute("error", e.getMessage());
            showForm(request, response, null);
        }
    }

    private void updateUser(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        Long id = parseId(request, response);

        if (id == null) {
            return;
        }

        try {
            userService.updateUser(
                    id,
                    request.getParameter("nom"),
                    request.getParameter("prenom"),
                    request.getParameter("login"),
                    request.getParameter("password"),
                    request.getParameter("role")
            );

            response.sendRedirect(request.getContextPath() + "/users");

        } catch (IllegalArgumentException e) {
            request.setAttribute("error", e.getMessage());
            showForm(request, response, userService.findById(id));
        }
    }

    private void activateUser(HttpServletRequest request, HttpServletResponse response)
            throws IOException {

        Long id = parseId(request, response);

        if (id == null) {
            return;
        }

        try {
            userService.activateUser(id);
        } catch (IllegalArgumentException e) {
            request.getSession().setAttribute("error", e.getMessage());
        }

        response.sendRedirect(request.getContextPath() + "/users");
    }

    /**
     * Désactiver un utilisateur. Règle ajoutée (non écrite dans le sujet) :
     * un administrateur ne peut pas se désactiver lui-même.
     */
    private void deactivateUser(HttpServletRequest request, HttpServletResponse response)
            throws IOException {

        Long id = parseId(request, response);

        if (id == null) {
            return;
        }

        User currentUser = (User) request.getSession().getAttribute("user");

        if (currentUser != null && currentUser.getId().equals(id)) {
            request.getSession().setAttribute("error", "Vous ne pouvez pas désactiver votre propre compte.");
            response.sendRedirect(request.getContextPath() + "/users");
            return;
        }

        try {
            userService.deactivateUser(id);
        } catch (IllegalArgumentException e) {
            request.getSession().setAttribute("error", e.getMessage());
        }

        response.sendRedirect(request.getContextPath() + "/users");
    }

    private Long parseId(HttpServletRequest request, HttpServletResponse response) throws IOException {

        String idParam = request.getParameter("id");

        if (idParam == null || idParam.isBlank()) {
            response.sendError(HttpServletResponse.SC_BAD_REQUEST, "Identifiant manquant");
            return null;
        }

        try {
            return Long.parseLong(idParam);
        } catch (NumberFormatException e) {
            response.sendError(HttpServletResponse.SC_BAD_REQUEST, "Identifiant invalide");
            return null;
        }
    }
}