package sn.iage.isi.microfinance.controller;

import jakarta.servlet.RequestDispatcher;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import sn.iage.isi.microfinance.dto.PageResult;
import sn.iage.isi.microfinance.model.Account;
import sn.iage.isi.microfinance.model.Operation;
import sn.iage.isi.microfinance.model.User;
import sn.iage.isi.microfinance.service.AccountService;
import sn.iage.isi.microfinance.service.OperationService;

import java.io.IOException;
import java.io.PrintWriter;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

/**
 * Gère les opérations bancaires : dépôt, retrait, virement, historique (§14-17).
 */
@WebServlet({"/operations", "/operations/*"})
public class OperationServlet extends HttpServlet {

    private final OperationService operationService = new OperationService();
    private final AccountService accountService = new AccountService();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        String path = request.getPathInfo();

        if (path == null || path.equals("/")) {
            listOperations(request, response);

        } else if (path.equals("/deposit")) {
            showDepositForm(request, response);

        } else if (path.equals("/withdraw")) {
            showWithdrawForm(request, response);

        } else if (path.equals("/transfer")) {
            showTransferForm(request, response);
        } else if (path.equals("/export")) {
            exportCsv(request, response);
        } else {
            response.sendError(HttpServletResponse.SC_NOT_FOUND);
        }
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        request.setCharacterEncoding("UTF-8");

        String path = request.getPathInfo();

        if ("/deposit".equals(path)) {
            doDeposit(request, response);

        } else if ("/withdraw".equals(path)) {
            doWithdraw(request, response);

        } else if ("/transfer".equals(path)) {
            doTransfer(request, response);

        } else {
            response.sendError(HttpServletResponse.SC_NOT_FOUND);
        }
    }

    /**
     * Historique des opérations (§17). Filtré par compte si accountId est fourni,
     * sinon affiche toutes les opérations (utile pour un agent qui supervise tout).
     */
    /**
     * Historique des opérations avec filtres et pagination (§17-19).
     */
    private void listOperations(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        Long accountId = parseLong(request.getParameter("accountId"));
        String type = emptyToNull(request.getParameter("type"));
        LocalDate dateDebut = parseDate(request.getParameter("dateDebut"));
        LocalDate dateFin = parseDate(request.getParameter("dateFin"));
        BigDecimal montantMin = parseAmountOrNull(request.getParameter("montantMin"));
        BigDecimal montantMax = parseAmountOrNull(request.getParameter("montantMax"));

        // Validation des filtres impossibles
        boolean hasError = false;
        if (dateDebut != null && dateFin != null && dateDebut.isAfter(dateFin)) {
            request.setAttribute("error", "La date de début doit être antérieure ou égale à la date de fin.");
            hasError = true;
        } else if (montantMin != null && montantMax != null && montantMin.compareTo(montantMax) > 0) {
            request.setAttribute("error", "Le montant minimum doit être inférieur ou égal au montant maximum.");
            hasError = true;
        }

        int page = parseIntOrDefault(request.getParameter("page"), 0);
        int size = parseIntOrDefault(request.getParameter("size"), 10);

        PageResult<Operation> result;
        if (hasError) {
            // Retourner une page vide si les filtres sont invalides
            result = new PageResult<>(java.util.Collections.emptyList(), 0, size, 0);
        } else {
            result = operationService.listOperations(
                    accountId, type, dateDebut, dateFin, montantMin, montantMax, page, size
            );
        }

        if (accountId != null) {
            request.setAttribute("account", accountService.findById(accountId));
        }

        request.setAttribute("pageResult", result);
        request.setAttribute("accountId", accountId);
        request.setAttribute("type", type);
        request.setAttribute("dateDebut", request.getParameter("dateDebut"));
        request.setAttribute("dateFin", request.getParameter("dateFin"));
        request.setAttribute("montantMin", request.getParameter("montantMin"));
        request.setAttribute("montantMax", request.getParameter("montantMax"));

        request.getRequestDispatcher(
                "/WEB-INF/views/operations/list.jsp"
        ).forward(request, response);
    }

    private String emptyToNull(String value) {
        return (value == null || value.isBlank()) ? null : value;
    }

    private LocalDate parseDate(String value) {
        try {
            return (value == null || value.isBlank()) ? null : LocalDate.parse(value);
        } catch (Exception e) {
            return null;
        }
    }

    private BigDecimal parseAmountOrNull(String value) {
        try {
            return (value == null || value.isBlank()) ? null : new BigDecimal(value.replace(",", "."));
        } catch (Exception e) {
            return null;
        }
    }

    private int parseIntOrDefault(String value, int defaultValue) {
        try {
            return Integer.parseInt(value);
        } catch (Exception e) {
            return defaultValue;
        }
    }

    /**
     * Afficher le formulaire de dépôt (compte pré-sélectionné via ?accountId=).
     */
    private void showDepositForm(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        Account account = loadAccountOrFail(request, response);

        if (account == null) {
            return;
        }

        request.setAttribute("account", account);

        request.getRequestDispatcher(
                "/WEB-INF/views/operations/deposit.jsp"
        ).forward(request, response);
    }

    /**
     * Afficher le formulaire de retrait.
     */
    private void showWithdrawForm(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        Account account = loadAccountOrFail(request, response);

        if (account == null) {
            return;
        }

        request.setAttribute("account", account);

        request.getRequestDispatcher(
                "/WEB-INF/views/operations/withdraw.jsp"
        ).forward(request, response);
    }

    /**
     * Afficher le formulaire de virement (compte source pré-sélectionné,
     * liste des comptes actifs pour choisir la destination).
     */
    private void showTransferForm(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        Account account = loadAccountOrFail(request, response);

        if (account == null) {
            return;
        }

        request.setAttribute("account", account);
        request.setAttribute("accounts", accountService.findAll());

        request.getRequestDispatcher(
                "/WEB-INF/views/operations/transfer.jsp"
        ).forward(request, response);
    }

    /**
     * Traiter le dépôt soumis.
     */
    private void doDeposit(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        Long accountId = parseLong(request.getParameter("accountId"));
        BigDecimal montant = parseAmount(request.getParameter("montant"));
        String description = request.getParameter("description");
        User user = (User) request.getSession().getAttribute("user");

        try {
            operationService.deposit(accountId, montant, user, description);

            response.sendRedirect(
                    request.getContextPath() + "/accounts/details?id=" + accountId
            );

        } catch (Exception e) {

            request.setAttribute("error", e.getMessage());
            request.setAttribute("account", accountService.findById(accountId));

            request.getRequestDispatcher(
                    "/WEB-INF/views/operations/deposit.jsp"
            ).forward(request, response);
        }
    }

    /**
     * Traiter le retrait soumis.
     */
    private void doWithdraw(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        Long accountId = parseLong(request.getParameter("accountId"));
        BigDecimal montant = parseAmount(request.getParameter("montant"));
        String description = request.getParameter("description");
        User user = (User) request.getSession().getAttribute("user");

        try {
            operationService.withdraw(accountId, montant, user, description);

            response.sendRedirect(
                    request.getContextPath() + "/accounts/details?id=" + accountId
            );

        } catch (Exception e) {

            request.setAttribute("error", e.getMessage());
            request.setAttribute("account", accountService.findById(accountId));

            request.getRequestDispatcher(
                    "/WEB-INF/views/operations/withdraw.jsp"
            ).forward(request, response);
        }
    }

    /**
     * Traiter le virement soumis.
     */
    private void doTransfer(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        Long sourceAccountId = parseLong(request.getParameter("accountId"));
        Long destAccountId = parseLong(request.getParameter("destAccountId"));
        BigDecimal montant = parseAmount(request.getParameter("montant"));
        String description = request.getParameter("description");
        User user = (User) request.getSession().getAttribute("user");

        try {
            operationService.transfer(sourceAccountId, destAccountId, montant, user, description);

            response.sendRedirect(
                    request.getContextPath() + "/accounts/details?id=" + sourceAccountId
            );

        } catch (Exception e) {

            request.setAttribute("error", e.getMessage());
            request.setAttribute("account", accountService.findById(sourceAccountId));
            request.setAttribute("accounts", accountService.findAll());

            request.getRequestDispatcher(
                    "/WEB-INF/views/operations/transfer.jsp"
            ).forward(request, response);
        }
    }

    private Account loadAccountOrFail(HttpServletRequest request, HttpServletResponse response)
            throws IOException {

        Long accountId = parseLong(request.getParameter("accountId"));

        if (accountId == null) {
            response.sendError(HttpServletResponse.SC_BAD_REQUEST, "Compte manquant");
            return null;
        }

        Account account = accountService.findById(accountId);

        if (account == null) {
            response.sendError(HttpServletResponse.SC_NOT_FOUND, "Compte introuvable");
            return null;
        }

        return account;
    }

    private Long parseLong(String value) {
        try {
            return Long.parseLong(value);
        } catch (Exception e) {
            return null;
        }
    }

    private BigDecimal parseAmount(String value) {
        try {
            return new BigDecimal(value.replace(",", "."));
        } catch (Exception e) {
            return BigDecimal.ZERO;
        }
    }

    /**
     * Exporter les opérations filtrées au format CSV (§21).
     */
    private void exportCsv(HttpServletRequest request, HttpServletResponse response)
            throws IOException {

        Long accountId = parseLong(request.getParameter("accountId"));
        String type = emptyToNull(request.getParameter("type"));
        LocalDate dateDebut = parseDate(request.getParameter("dateDebut"));
        LocalDate dateFin = parseDate(request.getParameter("dateFin"));
        BigDecimal montantMin = parseAmountOrNull(request.getParameter("montantMin"));
        BigDecimal montantMax = parseAmountOrNull(request.getParameter("montantMax"));

        List<Operation> operations = operationService.searchAll(
                accountId, type, dateDebut, dateFin, montantMin, montantMax
        );

        response.setContentType("text/csv; charset=UTF-8");
        response.setHeader("Content-Disposition", "attachment; filename=operations.csv");

        // BOM UTF-8 pour qu'Excel affiche correctement les accents.
        response.getWriter().write('\uFEFF');

        PrintWriter writer = response.getWriter();

        writer.println("Date;Reference;Type;Montant;Description");

        for (Operation op : operations) {

            writer.println(
                    op.getDateOperationFormat() + ";"
                            + csvEscape(op.getReference()) + ";"
                            + csvEscape(op.getType()) + ";"
                            + op.getMontant() + ";"
                            + csvEscape(op.getDescription())
            );
        }

        writer.flush();
    }

    /**
     * Échapper une valeur pour le CSV (guillemets si le texte contient ; " ou un retour à la ligne).
     */
    private String csvEscape(String value) {

        if (value == null) {
            return "";
        }

        if (value.contains(";") || value.contains("\"") || value.contains("\n")) {
            return "\"" + value.replace("\"", "\"\"") + "\"";
        }

        return value;
    }
}