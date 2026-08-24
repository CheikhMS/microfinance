package sn.iage.isi.microfinance;

import org.junit.jupiter.api.Test;
import sn.iage.isi.microfinance.dao.AccountDAO;
import sn.iage.isi.microfinance.dao.OperationDAO;
import sn.iage.isi.microfinance.dao.UserDAO;
import sn.iage.isi.microfinance.model.Account;
import sn.iage.isi.microfinance.model.Client;
import sn.iage.isi.microfinance.model.Operation;
import sn.iage.isi.microfinance.model.User;
import sn.iage.isi.microfinance.dao.ClientDAO;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.*;

public class OperationDAOTest {

    @Test
    void testOperationDAO() {

        ClientDAO clientDAO = new ClientDAO();
        AccountDAO accountDAO = new AccountDAO();
        UserDAO userDAO = new UserDAO();
        OperationDAO operationDAO = new OperationDAO();

        String email = "operation_" + System.currentTimeMillis() + "@example.com";

        // Création du client
        Client client = new Client();
        client.setNom("Test");
        client.setPrenom("Client");
        client.setDateNaissance(LocalDate.of(1995, 1, 1));
        client.setTelephone("770000099");
        client.setEmail(email);
        client.setAdresse("Dakar");
        client.setNumeroPiece("PIECE-" + System.currentTimeMillis());
        client.setDateCreation(LocalDate.now());
        client.setStatut("ACTIF");

        client = clientDAO.save(client);

        // Création du compte
        Account account = new Account();
        account.setNumeroCompte("ACC-" + System.currentTimeMillis());
        account.setType("EPARGNE");
        account.setSolde(BigDecimal.ZERO);
        account.setDateOuverture(LocalDate.now());
        account.setStatut("ACTIF");
        account.setClient(client);

        account = accountDAO.save(account);

        // Création de l'utilisateur
        User user = new User();
        String login = "user_" + System.currentTimeMillis();

        user.setNom("Test");
        user.setPrenom("Admin");
        user.setLogin(login);
        user.setMotDePasse("password");
        user.setRole("ADMIN");
        user.setActif(true);

        user = userDAO.save(user);

        // Création de l'opération
        Operation operation = new Operation();

        String reference = "OP-" + System.currentTimeMillis();

        operation.setReference(reference);
        operation.setType("DEPOT");
        operation.setMontant(new BigDecimal("50000.00"));
        operation.setDateOperation(LocalDateTime.now());
        operation.setDescription("Dépôt de test");
        operation.setAccount(account);
        operation.setUser(user);

        Operation savedOperation = operationDAO.save(operation);

        assertNotNull(savedOperation);
        assertNotNull(savedOperation.getId());

        // Recherche par référence
        Operation foundOperation =
                operationDAO.findByReference(reference);

        assertNotNull(foundOperation);
        assertEquals(reference, foundOperation.getReference());
        assertEquals("DEPOT", foundOperation.getType());
        assertEquals(new BigDecimal("50000.00"),
                foundOperation.getMontant());

        System.out.println("=================================");
        System.out.println("OPERATION DAO fonctionne !");
        System.out.println("ID : " + foundOperation.getId());
        System.out.println("Référence : " + foundOperation.getReference());
        System.out.println("Type : " + foundOperation.getType());
        System.out.println("Montant : " + foundOperation.getMontant());
        System.out.println("=================================");
    }
}