package sn.iage.isi.microfinance.controller;

import jakarta.servlet.RequestDispatcher;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import sn.iage.isi.microfinance.dto.PageResult;
import sn.iage.isi.microfinance.model.Client;
import sn.iage.isi.microfinance.service.ClientService;

import java.io.IOException;
import java.time.LocalDate;

/**
 * Gère la liste, la recherche, la pagination, la création, la modification,
 * la suppression et le détail des clients (§7-10).
 */
@WebServlet({"/clients", "/clients/*"})
public class ClientServlet extends HttpServlet {

    private final ClientService clientService = new ClientService();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        String pathInfo = request.getPathInfo();

        try {
            if (pathInfo == null || pathInfo.equals("/")) {
                list(request, response);
            } else if (pathInfo.equals("/new")) {
                showForm(request, response, null);
            } else if (pathInfo.equals("/edit")) {
                showEditForm(request, response);
            } else if (pathInfo.equals("/details")) {
                details(request, response);
            } else if (pathInfo.equals("/delete")) {
                delete(request, response);
            } else {
                response.sendError(HttpServletResponse.SC_NOT_FOUND);
            }
        } catch (IllegalArgumentException e) {
            request.setAttribute("error", e.getMessage());
            list(request, response);
        }
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        String pathInfo = request.getPathInfo();

        if ("/create".equals(pathInfo)) {
            create(request, response);
        } else if ("/update".equals(pathInfo)) {
            update(request, response);
        } else {
            response.sendError(HttpServletResponse.SC_NOT_FOUND);
        }
    }

    /**
     * Afficher la liste des clients, avec recherche (§9) et pagination (§10).
     */
    private void list(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        // Récupérer un éventuel message d'erreur transmis via la session
        // (cas d'une suppression échouée suivie d'une redirection).
        HttpSession session = request.getSession(false);

        if (session != null && session.getAttribute("error") != null) {
            request.setAttribute("error", session.getAttribute("error"));
            session.removeAttribute("error");
        }

        String search = request.getParameter("search");

        int page = parseIntOrDefault(request.getParameter("page"), 0);
        int size = parseIntOrDefault(request.getParameter("size"), 10);

        PageResult<Client> result = clientService.listClients(search, page, size);

        request.setAttribute("pageResult", result);
        request.setAttribute("search", search);

        RequestDispatcher dispatcher =
                request.getRequestDispatcher("/WEB-INF/views/clients/list.jsp");

        dispatcher.forward(request, response);
    }

    /**
     * Afficher le formulaire (vide pour une création, pré-rempli pour une édition).
     */
    private void showForm(HttpServletRequest request, HttpServletResponse response, Client client)
            throws ServletException, IOException {

        request.setAttribute("client", client);

        RequestDispatcher dispatcher =
                request.getRequestDispatcher("/WEB-INF/views/clients/form.jsp");

        dispatcher.forward(request, response);
    }

    /**
     * Charger un client existant puis afficher le formulaire pré-rempli.
     */
    private void showEditForm(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        Long id = parseLong(request.getParameter("id"));
        Client client = clientService.findById(id);

        if (client == null) {
            throw new IllegalArgumentException("Client introuvable.");
        }

        showForm(request, response, client);
    }

    /**
     * Afficher le détail d'un client, avec ses comptes.
     */
    private void details(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        Long id = parseLong(request.getParameter("id"));
        Client client = clientService.findByIdWithAccounts(id);

        if (client == null) {
            throw new IllegalArgumentException("Client introuvable.");
        }

        request.setAttribute("client", client);

        RequestDispatcher dispatcher =
                request.getRequestDispatcher("/WEB-INF/views/clients/details.jsp");

        dispatcher.forward(request, response);
    }

    /**
     * Créer un nouveau client à partir des champs du formulaire (POST /clients/create).
     */
    private void create(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        try {
            clientService.createClient(
                    request.getParameter("nom"),
                    request.getParameter("prenom"),
                    parseDate(request.getParameter("dateNaissance")),
                    request.getParameter("telephone"),
                    request.getParameter("email"),
                    request.getParameter("adresse"),
                    request.getParameter("numeroPiece")
            );

            response.sendRedirect(request.getContextPath() + "/clients");

        } catch (IllegalArgumentException e) {
            request.setAttribute("error", e.getMessage());
            showForm(request, response, buildClientFromRequest(request, null));
        }
    }

    /**
     * Modifier un client existant à partir des champs du formulaire (POST /clients/update).
     */
    private void update(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        Long id = parseLong(request.getParameter("id"));

        try {
            clientService.updateClient(
                    id,
                    request.getParameter("nom"),
                    request.getParameter("prenom"),
                    parseDate(request.getParameter("dateNaissance")),
                    request.getParameter("telephone"),
                    request.getParameter("email"),
                    request.getParameter("adresse"),
                    request.getParameter("numeroPiece")
            );

            response.sendRedirect(request.getContextPath() + "/clients");

        } catch (IllegalArgumentException e) {
            request.setAttribute("error", e.getMessage());
            showForm(request, response, buildClientFromRequest(request, id));
        }
    }

    /**
     * Supprimer un client puis revenir à la liste (GET /clients/delete?id=...).
     */
    private void delete(HttpServletRequest request, HttpServletResponse response)
            throws IOException {

        Long id = parseLong(request.getParameter("id"));

        try {
            clientService.deleteClient(id);
        } catch (IllegalArgumentException e) {
            request.getSession().setAttribute("error", e.getMessage());
        }

        response.sendRedirect(request.getContextPath() + "/clients");
    }

    /**
     * Reconstruire un Client à partir des champs soumis, pour réafficher
     * le formulaire avec les valeurs saisies en cas d'erreur de validation.
     */
    private Client buildClientFromRequest(HttpServletRequest request, Long id) {

        Client client = new Client();

        client.setId(id);
        client.setNom(request.getParameter("nom"));
        client.setPrenom(request.getParameter("prenom"));
        client.setDateNaissance(parseDate(request.getParameter("dateNaissance")));
        client.setTelephone(request.getParameter("telephone"));
        client.setEmail(request.getParameter("email"));
        client.setAdresse(request.getParameter("adresse"));
        client.setNumeroPiece(request.getParameter("numeroPiece"));

        return client;
    }

    private LocalDate parseDate(String value) {
        return (value == null || value.isBlank()) ? null : LocalDate.parse(value);
    }

    private Long parseLong(String value) {
        try {
            return Long.parseLong(value);
        } catch (Exception e) {
            throw new IllegalArgumentException("Identifiant invalide.");
        }
    }

    private int parseIntOrDefault(String value, int defaultValue) {
        try {
            return Integer.parseInt(value);
        } catch (Exception e) {
            return defaultValue;
        }
    }
}