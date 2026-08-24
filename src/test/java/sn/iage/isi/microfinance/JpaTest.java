package sn.iage.isi.microfinance;

import jakarta.persistence.EntityManager;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertNotNull;

public class JpaTest {

    @Test
    void testConnexionJPA() {

        EntityManager em = null;

        try {
            em = sn.iage.isi.microfinance.config.JpaUtil.getEntityManager();

            assertNotNull(em);

            System.out.println("=================================");
            System.out.println("JPA fonctionne correctement !");
            System.out.println("EntityManager créé avec succès.");
            System.out.println("=================================");

        } finally {
            if (em != null && em.isOpen()) {
                em.close();
            }

            sn.iage.isi.microfinance.config.JpaUtil.close();
        }
    }
}