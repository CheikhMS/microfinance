package sn.iage.isi.microfinance.dao;

import jakarta.persistence.EntityManager;
import sn.iage.isi.microfinance.config.JpaUtil;
import sn.iage.isi.microfinance.model.Account;

import java.math.BigDecimal;
import java.util.List;

public class AccountDAO {

    public Account save(Account account) {
        EntityManager em = JpaUtil.getEntityManager();

        try {
            em.getTransaction().begin();

            em.persist(account);

            em.getTransaction().commit();

            return account;

        } catch (Exception e) {

            if (em.getTransaction().isActive()) {
                em.getTransaction().rollback();
            }

            throw e;

        } finally {
            em.close();
        }
    }

    public Account findById(Long id) {
        EntityManager em = JpaUtil.getEntityManager();

        try {
            return em.createQuery(
                            "SELECT a FROM Account a " +
                                    "JOIN FETCH a.client " +
                                    "WHERE a.id = :id",
                            Account.class
                    )
                    .setParameter("id", id)
                    .getResultStream()
                    .findFirst()
                    .orElse(null);

        } finally {
            em.close();
        }
    }

    public Account findByNumeroCompte(String numeroCompte) {
        EntityManager em = JpaUtil.getEntityManager();

        try {
            return em.createQuery(
                            "SELECT a FROM Account a JOIN FETCH a.client WHERE a.numeroCompte = :numeroCompte",
                            Account.class
                    )
                    .setParameter("numeroCompte", numeroCompte)
                    .getResultStream()
                    .findFirst()
                    .orElse(null);

        } finally {
            em.close();
        }
    }

    public List<Account> findAll() {
        EntityManager em = JpaUtil.getEntityManager();

        try {
            return em.createQuery(
                    "SELECT a FROM Account a " +
                            "JOIN FETCH a.client " +
                            "ORDER BY a.id DESC",
                    Account.class
            ).getResultList();

        } finally {
            em.close();
        }
    }

    public List<Account> findByClientId(Long clientId) {
        EntityManager em = JpaUtil.getEntityManager();

        try {
            return em.createQuery(
                            "SELECT a FROM Account a " +
                                    "JOIN FETCH a.client " +
                                    "WHERE a.client.id = :clientId " +
                                    "ORDER BY a.id DESC",
                            Account.class
                    )
                    .setParameter("clientId", clientId)
                    .getResultList();

        } finally {
            em.close();
        }
    }

    public Account update(Account account) {
        EntityManager em = JpaUtil.getEntityManager();

        try {
            em.getTransaction().begin();

            Account updatedAccount = em.merge(account);

            em.getTransaction().commit();

            return updatedAccount;

        } catch (Exception e) {

            if (em.getTransaction().isActive()) {
                em.getTransaction().rollback();
            }

            throw e;

        } finally {
            em.close();
        }
    }

    public void delete(Long id) {
        EntityManager em = JpaUtil.getEntityManager();

        try {
            em.getTransaction().begin();

            Account account = em.find(Account.class, id);

            if (account != null) {
                em.remove(account);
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
     * Compter le nombre total de comptes (dashboard, §22).
     */
    public long count() {

        EntityManager em = JpaUtil.getEntityManager();

        try {
            return em.createQuery("SELECT COUNT(a) FROM Account a", Long.class)
                    .getSingleResult();

        } finally {
            em.close();
        }
    }

    /**
     * Calculer la somme des soldes de tous les comptes (dashboard, §22).
     */
    public BigDecimal sumSoldes() {

        EntityManager em = JpaUtil.getEntityManager();

        try {
            BigDecimal sum = em.createQuery(
                    "SELECT SUM(a.solde) FROM Account a",
                    BigDecimal.class
            ).getSingleResult();

            return sum != null ? sum : BigDecimal.ZERO;

        } finally {
            em.close();
        }
    }


}