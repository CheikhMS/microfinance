package sn.iage.isi.microfinance;

import org.junit.jupiter.api.Test;
import sn.iage.isi.microfinance.dao.AccountDAO;
import sn.iage.isi.microfinance.dao.ClientDAO;
import sn.iage.isi.microfinance.model.Account;
import sn.iage.isi.microfinance.model.Client;

import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

public class AccountDAOTest {

    @Test
    void testAccountDAO() {

        ClientDAO clientDAO = new ClientDAO();
        AccountDAO accountDAO = new AccountDAO();

        // =========================
        // 1. Création d'un client
        // =========================
        Client client = new Client();

        client.setNom("Diop");
        client.setPrenom("Awa");
        client.setDateNaissance(
                LocalDate.of(1995, 5, 10)
        );
        client.setTelephone("770000002");
        client.setEmail("awa.test@example.com");
        client.setAdresse("Dakar");
        client.setNumeroPiece("CNI002");
        client.setDateCreation(LocalDate.now());
        client.setStatut("ACTIF");

        client = clientDAO.save(client);

        assertNotNull(client.getId());

        // =========================
        // 2. Création du compte
        // =========================
        String numeroCompteTest = "ACC-" + System.currentTimeMillis();

        Account account = new Account();
        account.setNumeroCompte(numeroCompteTest);
        account.setType("EPARGNE");
        account.setSolde(java.math.BigDecimal.ZERO);
        account.setDateOuverture(LocalDate.now());
        account.setStatut("ACTIF");
        account.setClient(client);

        account = accountDAO.save(account);

        assertNotNull(account.getId());

        // =========================
        // 3. Recherche par numéro
        // =========================
        Account foundAccount =
                accountDAO.findByNumeroCompte(numeroCompteTest);

        assertNotNull(foundAccount);
        assertEquals(numeroCompteTest,
                foundAccount.getNumeroCompte());

        // =========================
        // 4. Vérification du client
        // =========================
        assertNotNull(foundAccount.getClient());
        assertEquals(client.getId(),
                foundAccount.getClient().getId());

        // =========================
        // 5. Recherche des comptes
        //    du client
        // =========================
        List<Account> accounts =
                accountDAO.findByClientId(client.getId());

        assertFalse(accounts.isEmpty());

        System.out.println("=================================");
        System.out.println("ACCOUNT DAO fonctionne !");
        System.out.println("ID : " + foundAccount.getId());
        System.out.println("Numéro : " + foundAccount.getNumeroCompte());
        System.out.println("Type : " + foundAccount.getType());
        System.out.println("Solde : " + foundAccount.getSolde());
        System.out.println("Client : " +
                foundAccount.getClient().getNom());
        System.out.println("=================================");
    }
}