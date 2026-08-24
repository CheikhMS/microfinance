package sn.iage.isi.microfinance.controller;

import com.lowagie.text.DocumentException;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import sn.iage.isi.microfinance.model.Account;
import sn.iage.isi.microfinance.model.Client;
import sn.iage.isi.microfinance.model.Operation;
import sn.iage.isi.microfinance.model.User;
import sn.iage.isi.microfinance.service.AccountService;
import sn.iage.isi.microfinance.service.ClientService;
import sn.iage.isi.microfinance.service.OperationService;
import java.io.IOException;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

@WebServlet({"/accounts", "/accounts/*"})
public class AccountServlet extends HttpServlet {

    private final AccountService accountService = new AccountService();
    private final ClientService clientService = new ClientService();
    private final OperationService operationService = new OperationService();

    @Override
    protected void doGet(HttpServletRequest request,
                         HttpServletResponse response)
            throws ServletException, IOException {

        String path = request.getPathInfo();

        if (path == null || path.equals("/")) {
            listAccounts(request, response);

        } else if (path.equals("/new")) {
            showCreateForm(request, response);

        } else if (path.equals("/edit")) {
            showEditForm(request, response);

        } else if (path.equals("/details")) {
            showDetails(request, response);

        } else if (path.equals("/block")) {
            blockAccount(request, response);

        } else if (path.equals("/activate")) {
            activateAccount(request, response);

        } else if (path.equals("/close")) {
            closeAccount(request, response);

        } else if (path.equals("/delete")) {
            deleteAccount(request, response);

        } else if (path.equals("/statement")) {
            generateStatement(request, response);
        }
        else {
            response.sendError(HttpServletResponse.SC_NOT_FOUND);
        }
    }

    @Override
    protected void doPost(HttpServletRequest request,
                          HttpServletResponse response)
            throws ServletException, IOException {

        request.setCharacterEncoding("UTF-8");

        String path = request.getPathInfo();

        if ("/create".equals(path)) {
            createAccount(request, response);

        } else if ("/update".equals(path)) {
            updateAccount(request, response);

        } else {
            response.sendError(HttpServletResponse.SC_NOT_FOUND);
        }
    }

    private void listAccounts(HttpServletRequest request,
                              HttpServletResponse response)
            throws ServletException, IOException {

        String clientIdParam = request.getParameter("clientId");

        List<Account> accounts;

        if (clientIdParam != null && !clientIdParam.isBlank()) {

            try {
                Long clientId = Long.parseLong(clientIdParam);
                accounts = accountService.findByClientId(clientId);

                Client client = clientService.findById(clientId);

                request.setAttribute("client", client);

            } catch (NumberFormatException e) {
                response.sendError(
                        HttpServletResponse.SC_BAD_REQUEST,
                        "Identifiant client invalide"
                );
                return;
            }

        } else {
            accounts = accountService.findAll();
        }

        request.setAttribute("accounts", accounts);

        request.getRequestDispatcher(
                "/WEB-INF/views/accounts/list.jsp"
        ).forward(request, response);
    }

    private void showCreateForm(HttpServletRequest request,
                                HttpServletResponse response)
            throws ServletException, IOException {

        String clientIdParam = request.getParameter("clientId");

        List<Client> clients = clientService.findAll();

        request.setAttribute("clients", clients);

        if (clientIdParam != null && !clientIdParam.isBlank()) {

            try {
                Long clientId = Long.parseLong(clientIdParam);

                Client client = clientService.findById(clientId);

                if (client == null) {
                    response.sendError(
                            HttpServletResponse.SC_NOT_FOUND,
                            "Client introuvable"
                    );
                    return;
                }

                request.setAttribute("selectedClientId", clientId);

            } catch (NumberFormatException e) {
                response.sendError(
                        HttpServletResponse.SC_BAD_REQUEST,
                        "Identifiant client invalide"
                );
                return;
            }
        }

        request.setAttribute("account", null);

        request.getRequestDispatcher(
                "/WEB-INF/views/accounts/form.jsp"
        ).forward(request, response);
    }

    private void showEditForm(HttpServletRequest request,
                              HttpServletResponse response)
            throws ServletException, IOException {

        Long id = parseId(request, response);

        if (id == null) {
            return;
        }

        Account account = accountService.findById(id);

        if (account == null) {
            response.sendError(
                    HttpServletResponse.SC_NOT_FOUND,
                    "Compte introuvable"
            );
            return;
        }

        List<Client> clients = clientService.findAll();

        request.setAttribute("account", account);
        request.setAttribute("clients", clients);
        request.setAttribute("returnUrl", request.getHeader("Referer"));

        request.getRequestDispatcher(
                "/WEB-INF/views/accounts/form.jsp"
        ).forward(request, response);
    }

    private void showDetails(HttpServletRequest request,
                             HttpServletResponse response)
            throws ServletException, IOException {

        Long id = parseId(request, response);

        if (id == null) {
            return;
        }

        Account account = accountService.findById(id);

        if (account == null) {
            response.sendError(
                    HttpServletResponse.SC_NOT_FOUND,
                    "Compte introuvable"
            );
            return;
        }

        List<Operation> operations = operationService.findByAccountId(id);
        request.setAttribute("account", account);
        request.setAttribute("operations", operations);

        request.getRequestDispatcher(
                "/WEB-INF/views/accounts/details.jsp"
        ).forward(request, response);
    }

    private void createAccount(HttpServletRequest request,
                               HttpServletResponse response)
            throws ServletException, IOException {

        try {
            Long clientId = Long.parseLong(
                    request.getParameter("clientId")
            );

            Client client = clientService.findById(clientId);

            if (client == null) {
                throw new IllegalArgumentException(
                        "Le client sélectionné n'existe pas."
                );
            }

            String numeroCompte = request.getParameter("numeroCompte");
            String type = request.getParameter("type");
            String montantInitialParam =
                    request.getParameter("montantInitial");

            BigDecimal montantInitial = parseAmount(
                    montantInitialParam
            );



            Account savedAccount = accountService.createAccount(
                    client,
                    numeroCompte,
                    type
            );

            /*
             * Le dépôt initial est traité comme une opération
             * bancaire classique.
             */
            if (montantInitial.compareTo(BigDecimal.ZERO) > 0) {

                User user = (User) request.getSession().getAttribute("user");

                operationService.deposit(
                        savedAccount.getId(),
                        montantInitial,
                        user,
                        "Dépôt initial"
                );
            }

            response.sendRedirect(
                    request.getContextPath()
                            + "/accounts/details?id="
                            + savedAccount.getId()
            );

        } catch (Exception e) {

            request.setAttribute("error", e.getMessage());

            try {
                request.setAttribute(
                        "clients",
                        clientService.findAll()
                );
            } catch (Exception ignored) {
            }

            request.getRequestDispatcher(
                    "/WEB-INF/views/accounts/form.jsp"
            ).forward(request, response);
        }
    }

    private void updateAccount(HttpServletRequest request,
                               HttpServletResponse response)
            throws ServletException, IOException {

        try {
            Long id = Long.parseLong(
                    request.getParameter("id")
            );

            Account account = accountService.findById(id);

            if (account == null) {
                response.sendError(
                        HttpServletResponse.SC_NOT_FOUND,
                        "Compte introuvable"
                );
                return;
            }

            Long clientId = Long.parseLong(
                    request.getParameter("clientId")
            );

            Client client = clientService.findById(clientId);

            if (client == null) {
                throw new IllegalArgumentException(
                        "Le client sélectionné n'existe pas."
                );
            }

            account.setNumeroCompte(
                    request.getParameter("numeroCompte")
            );

            account.setType(
                    request.getParameter("type")
            );

            account.setClient(client);

            accountService.update(account);

            String returnUrl = request.getParameter("returnUrl");

            if (returnUrl != null && !returnUrl.isBlank()) {
                response.sendRedirect(returnUrl);
            } else {
                response.sendRedirect(
                        request.getContextPath()
                                + "/accounts/details?id="
                                + id
                );
            }

        } catch (Exception e) {

            request.setAttribute("error", e.getMessage());

            try {
                request.setAttribute("clients", clientService.findAll());
            } catch (Exception ignored) {
            }

            request.getRequestDispatcher(
                    "/WEB-INF/views/accounts/form.jsp"
            ).forward(request, response);
        }
    }

    private void blockAccount(HttpServletRequest request,
                              HttpServletResponse response)
            throws IOException {

        Long id = parseId(request, response);

        if (id == null) {
            return;
        }

        try {
            accountService.blockAccount(id);

            response.sendRedirect(
                    request.getContextPath()
                            + "/accounts/details?id="
                            + id
            );

        } catch (Exception e) {
            response.sendError(
                    HttpServletResponse.SC_BAD_REQUEST,
                    e.getMessage()
            );
        }
    }

    private void activateAccount(HttpServletRequest request,
                                 HttpServletResponse response)
            throws IOException {

        Long id = parseId(request, response);

        if (id == null) {
            return;
        }

        try {
            accountService.activateAccount(id);

            response.sendRedirect(
                    request.getContextPath()
                            + "/accounts/details?id="
                            + id
            );

        } catch (Exception e) {
            response.sendError(
                    HttpServletResponse.SC_BAD_REQUEST,
                    e.getMessage()
            );
        }
    }

    private void closeAccount(HttpServletRequest request,
                              HttpServletResponse response)
            throws IOException {

        Long id = parseId(request, response);

        if (id == null) {
            return;
        }

        try {
            accountService.closeAccount(id);

            response.sendRedirect(
                    request.getContextPath()
                            + "/accounts/details?id="
                            + id
            );

        } catch (Exception e) {
            response.sendError(
                    HttpServletResponse.SC_BAD_REQUEST,
                    e.getMessage()
            );
        }
    }

    private void deleteAccount(HttpServletRequest request,
                               HttpServletResponse response)
            throws IOException {

        Long id = parseId(request, response);

        if (id == null) {
            return;
        }

        try {
            accountService.deleteAccount(id);

            response.sendRedirect(
                    request.getContextPath()
                            + "/accounts"
            );

        } catch (Exception e) {
            response.sendError(
                    HttpServletResponse.SC_BAD_REQUEST,
                    e.getMessage()
            );
        }
    }

    private Long parseId(HttpServletRequest request,
                         HttpServletResponse response)
            throws IOException {

        String idParam = request.getParameter("id");

        if (idParam == null || idParam.isBlank()) {
            response.sendError(
                    HttpServletResponse.SC_BAD_REQUEST,
                    "Identifiant manquant"
            );
            return null;
        }

        try {
            return Long.parseLong(idParam);

        } catch (NumberFormatException e) {
            response.sendError(
                    HttpServletResponse.SC_BAD_REQUEST,
                    "Identifiant invalide"
            );
            return null;
        }
    }

    private BigDecimal parseAmount(String value) {

        if (value == null || value.isBlank()) {
            return BigDecimal.ZERO;
        }

        BigDecimal amount = new BigDecimal(
                value.replace(",", ".")
        );

        if (amount.compareTo(BigDecimal.ZERO) < 0) {
            throw new IllegalArgumentException(
                    "Le montant initial ne peut pas être négatif."
            );
        }

        return amount;
    }

    /**
     * Générer le relevé de compte au format PDF (§20).
     */
    private void generateStatement(HttpServletRequest request, HttpServletResponse response)
            throws IOException {

        Long id = parseId(request, response);

        if (id == null) {
            return;
        }

        Account account = accountService.findById(id);

        if (account == null) {
            response.sendError(HttpServletResponse.SC_NOT_FOUND, "Compte introuvable");
            return;
        }

        LocalDate dateDebut = parseDateOrNull(request.getParameter("dateDebut"));
        LocalDate dateFin = parseDateOrNull(request.getParameter("dateFin"));

        List<Operation> operations = operationService.findForStatement(id, dateDebut, dateFin);

        try {
            byte[] pdf = sn.iage.isi.microfinance.util.PdfGenerator.generateAccountStatement(account, operations, dateDebut, dateFin);

            response.setContentType("application/pdf");
            response.setHeader(
                    "Content-Disposition",
                    "attachment; filename=releve_" + account.getNumeroCompte() + ".pdf"
            );
            response.setContentLength(pdf.length);
            response.getOutputStream().write(pdf);
            response.getOutputStream().flush();

        } catch (DocumentException e) {
            response.sendError(
                    HttpServletResponse.SC_INTERNAL_SERVER_ERROR,
                    "Erreur lors de la génération du PDF : " + e.getMessage()
            );
        }
    }

    private LocalDate parseDateOrNull(String value) {
        try {
            return (value == null || value.isBlank()) ? null : LocalDate.parse(value);
        } catch (Exception e) {
            return null;
        }
    }
}