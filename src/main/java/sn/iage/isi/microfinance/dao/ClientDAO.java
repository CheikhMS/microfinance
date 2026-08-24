package sn.iage.isi.microfinance.dao;

import jakarta.persistence.EntityManager;
import sn.iage.isi.microfinance.config.JpaUtil;
import sn.iage.isi.microfinance.model.Client;

import java.util.List;

public class ClientDAO {

    /**
     * Enregistrer un client
     */
    public Client save(Client client) {

        EntityManager em = JpaUtil.getEntityManager();

        try {
            em.getTransaction().begin();

            em.persist(client);

            em.getTransaction().commit();

            return client;

        } catch (Exception e) {

            if (em.getTransaction().isActive()) {
                em.getTransaction().rollback();
            }

            throw e;

        } finally {
            em.close();
        }
    }

    /**
     * Rechercher un client par son ID
     */
    public Client findById(Long id) {

        EntityManager em = JpaUtil.getEntityManager();

        try {
            return em.find(Client.class, id);

        } finally {
            em.close();
        }
    }

    /**
     * Récupérer tous les clients
     */
    public List<Client> findAll() {

        EntityManager em = JpaUtil.getEntityManager();

        try {
            return em.createQuery(
                    "SELECT c FROM Client c ORDER BY c.id",
                    Client.class
            ).getResultList();

        } finally {
            em.close();
        }
    }

    /**
     * Rechercher un client par son email
     */
    public Client findByEmail(String email) {

        EntityManager em = JpaUtil.getEntityManager();

        try {

            List<Client> clients = em.createQuery(
                            "SELECT c FROM Client c WHERE c.email = :email",
                            Client.class
                    )
                    .setParameter("email", email)
                    .getResultList();

            return clients.isEmpty() ? null : clients.get(0);

        } finally {
            em.close();
        }
    }

    /**
     * Rechercher un client par son numéro de téléphone
     */
    public Client findByTelephone(String telephone) {

        EntityManager em = JpaUtil.getEntityManager();

        try {

            List<Client> clients = em.createQuery(
                            "SELECT c FROM Client c WHERE c.telephone = :telephone",
                            Client.class
                    )
                    .setParameter("telephone", telephone)
                    .getResultList();

            return clients.isEmpty() ? null : clients.get(0);

        } finally {
            em.close();
        }
    }

    /**
     * Modifier un client
     */
    public Client update(Client client) {

        EntityManager em = JpaUtil.getEntityManager();

        try {

            em.getTransaction().begin();

            Client updatedClient = em.merge(client);

            em.getTransaction().commit();

            return updatedClient;

        } catch (Exception e) {

            if (em.getTransaction().isActive()) {
                em.getTransaction().rollback();
            }

            throw e;

        } finally {
            em.close();
        }
    }

    /**
     * Supprimer un client
     */
    public void delete(Long id) {

        EntityManager em = JpaUtil.getEntityManager();

        try {

            em.getTransaction().begin();

            Client client = em.find(Client.class, id);

            if (client != null) {
                em.remove(client);
            }

            em.getTransaction().commit();

        } catch (Exception e) {

            if (em.getTransaction().isActive()) {
                em.getTransaction().rollback();
            }

            throw e;

        } finally {
            em.close();
        }
    }
    /**
     * Rechercher un client par ID avec ses comptes déjà chargés
     * (évite le LazyInitializationException dans la JSP détail).
     */
    public Client findByIdWithAccounts(Long id) {

        EntityManager em = JpaUtil.getEntityManager();

        try {
            return em.createQuery(
                            "SELECT c FROM Client c LEFT JOIN FETCH c.accounts WHERE c.id = :id",
                            Client.class
                    )
                    .setParameter("id", id)
                    .getResultStream()
                    .findFirst()
                    .orElse(null);

        } finally {
            em.close();
        }
    }

    /**
     * Récupérer une page de clients, sans filtre (§10).
     */
    public List<Client> findAllPaginated(int page, int size) {

        EntityManager em = JpaUtil.getEntityManager();

        try {
            return em.createQuery(
                            "SELECT c FROM Client c ORDER BY c.id",
                            Client.class
                    )
                    .setFirstResult(page * size)
                    .setMaxResults(size)
                    .getResultList();

        } finally {
            em.close();
        }
    }

    /**
     * Compter le nombre total de clients.
     */
    public long count() {

        EntityManager em = JpaUtil.getEntityManager();

        try {
            return em.createQuery("SELECT COUNT(c) FROM Client c", Long.class)
                    .getSingleResult();

        } finally {
            em.close();
        }
    }

    /**
     * Rechercher une page de clients par nom, prénom, téléphone ou numéro de pièce (§9).
     */
    public List<Client> search(String keyword, int page, int size) {

        EntityManager em = JpaUtil.getEntityManager();

        try {
            String jpql = "SELECT c FROM Client c WHERE " +
                    "LOWER(c.nom) LIKE :kw OR LOWER(c.prenom) LIKE :kw OR " +
                    "c.telephone LIKE :kw OR c.numeroPiece LIKE :kw " +
                    "ORDER BY c.id";

            return em.createQuery(jpql, Client.class)
                    .setParameter("kw", "%" + keyword.toLowerCase() + "%")
                    .setFirstResult(page * size)
                    .setMaxResults(size)
                    .getResultList();

        } finally {
            em.close();
        }
    }

    /**
     * Compter les résultats correspondant à une recherche (pour la pagination).
     */
    public long countSearch(String keyword) {

        EntityManager em = JpaUtil.getEntityManager();

        try {
            String jpql = "SELECT COUNT(c) FROM Client c WHERE " +
                    "LOWER(c.nom) LIKE :kw OR LOWER(c.prenom) LIKE :kw OR " +
                    "c.telephone LIKE :kw OR c.numeroPiece LIKE :kw";

            return em.createQuery(jpql, Long.class)
                    .setParameter("kw", "%" + keyword.toLowerCase() + "%")
                    .getSingleResult();

        } finally {
            em.close();
        }
    }
}