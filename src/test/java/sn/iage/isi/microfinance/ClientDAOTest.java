package sn.iage.isi.microfinance;

import org.junit.jupiter.api.Test;
import sn.iage.isi.microfinance.dao.ClientDAO;
import sn.iage.isi.microfinance.model.Client;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.*;

public class ClientDAOTest {

    @Test
    void testSaveAndFindByEmail() {

        ClientDAO clientDAO = new ClientDAO();

        Client client = new Client();

        client.setNom("Diop");
        client.setPrenom("Amadou");
        client.setDateNaissance(
                LocalDate.of(1995, 5, 15)
        );
        client.setTelephone("770000001");
        client.setEmail("amadou.test@example.com");
        client.setAdresse("Dakar");
        client.setNumeroPiece("CNI-TEST-001");
        client.setDateCreation(LocalDate.now());
        client.setStatut("ACTIF");

        Client savedClient = clientDAO.save(client);

        assertNotNull(savedClient);
        assertNotNull(savedClient.getId());

        Client foundClient =
                clientDAO.findByEmail("amadou.test@example.com");

        assertNotNull(foundClient);

        assertEquals(
                "amadou.test@example.com",
                foundClient.getEmail()
        );

        assertEquals(
                "Diop",
                foundClient.getNom()
        );

        assertEquals(
                "Amadou",
                foundClient.getPrenom()
        );

        System.out.println("=================================");
        System.out.println("CLIENT DAO fonctionne !");
        System.out.println("ID : " + foundClient.getId());
        System.out.println("Nom : " + foundClient.getNom());
        System.out.println("Prénom : " + foundClient.getPrenom());
        System.out.println("Téléphone : " + foundClient.getTelephone());
        System.out.println("Email : " + foundClient.getEmail());
        System.out.println("Statut : " + foundClient.getStatut());
        System.out.println("=================================");
    }
}