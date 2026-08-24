package sn.iage.isi.microfinance.controller;

import jakarta.servlet.RequestDispatcher;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import sn.iage.isi.microfinance.service.AccountService;
import sn.iage.isi.microfinance.service.ClientService;
import sn.iage.isi.microfinance.service.OperationService;

import java.io.IOException;

/**
 * Affiche le tableau de bord après connexion (§22) : nb clients, nb comptes,
 * solde total, opérations du jour. Volontairement simple, sans graphique.
 */
@WebServlet("/dashboard")
public class DashboardServlet extends HttpServlet {

    private final ClientService clientService = new ClientService();
    private final AccountService accountService = new AccountService();
    private final OperationService operationService = new OperationService();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        request.setAttribute("nbClients", clientService.countClients());
        request.setAttribute("nbComptes", accountService.countAccounts());
        request.setAttribute("soldeTotal", accountService.sumSoldes());
        request.setAttribute("operationsDuJour", operationService.countToday());

        RequestDispatcher dispatcher =
                request.getRequestDispatcher("/WEB-INF/views/dashboard.jsp");

        dispatcher.forward(request, response);
    }
}