package sn.iage.isi.microfinance.dao;

import jakarta.persistence.EntityManager;
import jakarta.persistence.TypedQuery;
import sn.iage.isi.microfinance.config.JpaUtil;
import sn.iage.isi.microfinance.model.Operation;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;

public class OperationDAO {

    /**
     * Enregistrer une opération
     */
    public Operation save(Operation operation) {

        EntityManager em = JpaUtil.getEntityManager();

        try {
            em.getTransaction().begin();

            em.persist(operation);

            em.getTransaction().commit();

            return operation;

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
     * Rechercher une opération par son ID
     */
    public Operation findById(Long id) {

        EntityManager em = JpaUtil.getEntityManager();

        try {
            return em.find(Operation.class, id);

        } finally {
            em.close();
        }
    }

    /**
     * Rechercher une opération par sa référence
     */
    public Operation findByReference(String reference) {

        EntityManager em = JpaUtil.getEntityManager();

        try {
            return em.createQuery(
                            "SELECT o FROM Operation o " +
                                    "JOIN FETCH o.account " +
                                    "JOIN FETCH o.user " +
                                    "WHERE o.reference = :reference",
                            Operation.class
                    )
                    .setParameter("reference", reference)
                    .getResultStream()
                    .findFirst()
                    .orElse(null);

        } finally {
            em.close();
        }
    }

    /**
     * Récupérer toutes les opérations, avec compte et agent déjà chargés
     * (évite le LazyInitializationException dans list.jsp).
     */
    public List<Operation> findAll() {

        EntityManager em = JpaUtil.getEntityManager();

        try {
            return em.createQuery(
                    "SELECT o FROM Operation o " +
                            "JOIN FETCH o.account " +
                            "JOIN FETCH o.user " +
                            "ORDER BY o.dateOperation DESC",
                    Operation.class
            ).getResultList();

        } finally {
            em.close();
        }
    }

    /**
     * Récupérer les opérations d'un compte
     */
    public List<Operation> findByAccountId(Long accountId) {

        EntityManager em = JpaUtil.getEntityManager();

        try {
            return em.createQuery(
                            "SELECT o FROM Operation o " +
                                    "JOIN FETCH o.account " +
                                    "JOIN FETCH o.user " +
                                    "WHERE o.account.id = :accountId " +
                                    "ORDER BY o.dateOperation DESC",
                            Operation.class
                    )
                    .setParameter("accountId", accountId)
                    .getResultList();

        } finally {
            em.close();
        }
    }

    /**
     * Modifier une opération
     */
    public Operation update(Operation operation) {

        EntityManager em = JpaUtil.getEntityManager();

        try {
            em.getTransaction().begin();

            Operation updatedOperation = em.merge(operation);

            em.getTransaction().commit();

            return updatedOperation;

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
     * Supprimer une opération
     */
    public void delete(Long id) {

        EntityManager em = JpaUtil.getEntityManager();

        try {
            em.getTransaction().begin();

            Operation operation = em.find(Operation.class, id);

            if (operation != null) {
                em.remove(operation);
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
     * Rechercher des opérations avec filtres (compte, type, période, montant) et pagination (§18-19).
     */
    public List<Operation> search(
            Long accountId,
            String type,
            LocalDate dateDebut,
            LocalDate dateFin,
            BigDecimal montantMin,
            BigDecimal montantMax,
            int page,
            int size
    ) {

        EntityManager em = JpaUtil.getEntityManager();

        try {
            StringBuilder jpql = new StringBuilder(
                    "SELECT o FROM Operation o JOIN FETCH o.account JOIN FETCH o.user WHERE 1=1"
            );

            appendFilters(jpql, accountId, type, dateDebut, dateFin, montantMin, montantMax);

            jpql.append(" ORDER BY o.dateOperation DESC");

            TypedQuery<Operation> query = em.createQuery(jpql.toString(), Operation.class);

            bindFilters(query, accountId, type, dateDebut, dateFin, montantMin, montantMax);

            return query
                    .setFirstResult(page * size)
                    .setMaxResults(size)
                    .getResultList();

        } finally {
            em.close();
        }
    }

    /**
     * Compter les opérations correspondant aux mêmes filtres (pour la pagination).
     */
    public long countSearch(
            Long accountId,
            String type,
            LocalDate dateDebut,
            LocalDate dateFin,
            BigDecimal montantMin,
            BigDecimal montantMax
    ) {

        EntityManager em = JpaUtil.getEntityManager();

        try {
            StringBuilder jpql = new StringBuilder(
                    "SELECT COUNT(o) FROM Operation o WHERE 1=1"
            );

            appendFilters(jpql, accountId, type, dateDebut, dateFin, montantMin, montantMax);

            TypedQuery<Long> query = em.createQuery(jpql.toString(), Long.class);

            bindFilters(query, accountId, type, dateDebut, dateFin, montantMin, montantMax);

            return query.getSingleResult();

        } finally {
            em.close();
        }
    }

    private void appendFilters(
            StringBuilder jpql,
            Long accountId,
            String type,
            LocalDate dateDebut,
            LocalDate dateFin,
            BigDecimal montantMin,
            BigDecimal montantMax
    ) {

        if (accountId != null) {
            jpql.append(" AND o.account.id = :accountId");
        }

        if (type != null && !type.isBlank()) {
            jpql.append(" AND o.type = :type");
        }

        if (dateDebut != null) {
            jpql.append(" AND o.dateOperation >= :dateDebut");
        }

        if (dateFin != null) {
            jpql.append(" AND o.dateOperation <= :dateFin");
        }

        if (montantMin != null) {
            jpql.append(" AND o.montant >= :montantMin");
        }

        if (montantMax != null) {
            jpql.append(" AND o.montant <= :montantMax");
        }
    }

    private void bindFilters(
            TypedQuery<?> query,
            Long accountId,
            String type,
            LocalDate dateDebut,
            LocalDate dateFin,
            BigDecimal montantMin,
            BigDecimal montantMax
    ) {

        if (accountId != null) {
            query.setParameter("accountId", accountId);
        }

        if (type != null && !type.isBlank()) {
            query.setParameter("type", type);
        }

        if (dateDebut != null) {
            query.setParameter("dateDebut", dateDebut.atStartOfDay());
        }

        if (dateFin != null) {
            query.setParameter("dateFin", dateFin.atTime(LocalTime.MAX));
        }

        if (montantMin != null) {
            query.setParameter("montantMin", montantMin);
        }

        if (montantMax != null) {
            query.setParameter("montantMax", montantMax);
        }
    }

    /**
     * Récupérer toutes les opérations d'un compte sur une période, sans pagination
     * (utilisé pour le relevé PDF, §20 — on a besoin de la totalité de la période).
     */
    public List<Operation> findByAccountAndPeriod(
            Long accountId,
            LocalDate dateDebut,
            LocalDate dateFin
    ) {

        EntityManager em = JpaUtil.getEntityManager();

        try {
            StringBuilder jpql = new StringBuilder(
                    "SELECT o FROM Operation o JOIN FETCH o.account JOIN FETCH o.user " +
                            "WHERE o.account.id = :accountId"
            );

            if (dateDebut != null) {
                jpql.append(" AND o.dateOperation >= :dateDebut");
            }

            if (dateFin != null) {
                jpql.append(" AND o.dateOperation <= :dateFin");
            }

            jpql.append(" ORDER BY o.dateOperation ASC");

            TypedQuery<Operation> query = em.createQuery(jpql.toString(), Operation.class);
            query.setParameter("accountId", accountId);

            if (dateDebut != null) {
                query.setParameter("dateDebut", dateDebut.atStartOfDay());
            }

            if (dateFin != null) {
                query.setParameter("dateFin", dateFin.atTime(LocalTime.MAX));
            }

            return query.getResultList();

        } finally {
            em.close();
        }
    }

    /**
     * Rechercher toutes les opérations correspondant aux filtres, sans pagination
     * (utilisé pour l'export CSV, §21 — on exporte tout ce qui correspond au filtre).
     */
    public List<Operation> searchAll(
            Long accountId,
            String type,
            LocalDate dateDebut,
            LocalDate dateFin,
            BigDecimal montantMin,
            BigDecimal montantMax
    ) {

        EntityManager em = JpaUtil.getEntityManager();

        try {
            StringBuilder jpql = new StringBuilder(
                    "SELECT o FROM Operation o JOIN FETCH o.account JOIN FETCH o.user WHERE 1=1"
            );

            appendFilters(jpql, accountId, type, dateDebut, dateFin, montantMin, montantMax);

            jpql.append(" ORDER BY o.dateOperation DESC");

            TypedQuery<Operation> query = em.createQuery(jpql.toString(), Operation.class);

            bindFilters(query, accountId, type, dateDebut, dateFin, montantMin, montantMax);

            return query.getResultList();

        } finally {
            em.close();
        }
    }

    /**
     * Compter les opérations effectuées aujourd'hui (dashboard, §22).
     */
    public long countToday() {

        EntityManager em = JpaUtil.getEntityManager();

        try {
            LocalDateTime debut = LocalDate.now().atStartOfDay();
            LocalDateTime fin = LocalDate.now().atTime(LocalTime.MAX);

            return em.createQuery(
                            "SELECT COUNT(o) FROM Operation o " +
                                    "WHERE o.dateOperation >= :debut AND o.dateOperation <= :fin",
                            Long.class
                    )
                    .setParameter("debut", debut)
                    .setParameter("fin", fin)
                    .getSingleResult();

        } finally {
            em.close();
        }
    }


}