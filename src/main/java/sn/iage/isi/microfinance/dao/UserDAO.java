package sn.iage.isi.microfinance.dao;

import jakarta.persistence.EntityManager;
import sn.iage.isi.microfinance.config.JpaUtil;
import sn.iage.isi.microfinance.model.User;

import java.util.List;

public class UserDAO {

    /**
     * Enregistrer un utilisateur
     */
    public User save(User user) {

        EntityManager em = JpaUtil.getEntityManager();

        try {
            em.getTransaction().begin();

            em.persist(user);

            em.getTransaction().commit();

            return user;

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
     * Rechercher un utilisateur par son identifiant
     */
    public User findById(Long id) {

        EntityManager em = JpaUtil.getEntityManager();

        try {
            return em.find(User.class, id);

        } finally {
            em.close();
        }
    }

    /**
     * Rechercher un utilisateur par son login
     */
    public User findByLogin(String login) {

        EntityManager em = JpaUtil.getEntityManager();

        try {

            List<User> users = em.createQuery(
                            "SELECT u FROM User u WHERE u.login = :login",
                            User.class
                    )
                    .setParameter("login", login)
                    .getResultList();

            return users.isEmpty() ? null : users.get(0);

        } finally {
            em.close();
        }
    }

    /**
     * Récupérer tous les utilisateurs
     */
    public List<User> findAll() {

        EntityManager em = JpaUtil.getEntityManager();

        try {

            return em.createQuery(
                    "SELECT u FROM User u ORDER BY u.nom, u.prenom",
                    User.class
            ).getResultList();

        } finally {
            em.close();
        }
    }

    /**
     * Modifier un utilisateur
     */
    public User update(User user) {

        EntityManager em = JpaUtil.getEntityManager();

        try {

            em.getTransaction().begin();

            User updatedUser = em.merge(user);

            em.getTransaction().commit();

            return updatedUser;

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
     * Supprimer un utilisateur
     */
    public void delete(Long id) {

        EntityManager em = JpaUtil.getEntityManager();

        try {

            em.getTransaction().begin();

            User user = em.find(User.class, id);

            if (user != null) {
                em.remove(user);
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
}