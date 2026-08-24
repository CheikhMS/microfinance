package sn.iage.isi.microfinance.config;

import jakarta.persistence.EntityManager;
import sn.iage.isi.microfinance.model.User;
import sn.iage.isi.microfinance.utils.PasswordUtil;

/**
 * Initialise les données de test pour l'application.
 * Crée un admin et un agent avec leurs mots de passe hashés.
 */
public class DataInitializer {

    /**
     * Initialise les utilisateurs de test si la table users est vide.
     */
    public static void initializeUsers() {
        EntityManager em = JpaUtil.getEntityManager();

        try {
            // Vérifier si des utilisateurs existent déjà
            Long count = em.createQuery("SELECT COUNT(u) FROM User u", Long.class).getSingleResult();

            if (count > 0) {
                System.out.println("Les utilisateurs existent déjà, pas d'initialisation nécessaire.");
                return;
            }

            em.getTransaction().begin();

            // Créer l'admin
            User admin = User.builder()
                    .nom("Admin")
                    .prenom("Système")
                    .login("admin")
                    .motDePasse(PasswordUtil.hashPassword("admin123"))
                    .role("ADMIN")
                    .actif(true)
                    .build();

            em.persist(admin);

            // Créer l'agent
            User agent = User.builder()
                    .nom("Agent")
                    .prenom("Test")
                    .login("agent")
                    .motDePasse(PasswordUtil.hashPassword("agent123"))
                    .role("AGENT")
                    .actif(true)
                    .build();

            em.persist(agent);

            em.getTransaction().commit();

            System.out.println("Utilisateurs de test créés avec succès : admin/admin123 et agent/agent123");

        } catch (Exception e) {
            if (em.getTransaction().isActive()) {
                em.getTransaction().rollback();
            }
            System.err.println("Erreur lors de l'initialisation des utilisateurs : " + e.getMessage());
        } finally {
            em.close();
        }
    }
}
