package sn.iage.isi.microfinance.service;

import jakarta.persistence.EntityManager;
import sn.iage.isi.microfinance.config.JpaUtil;
import sn.iage.isi.microfinance.dao.OperationDAO;
import sn.iage.isi.microfinance.dto.PageResult;
import sn.iage.isi.microfinance.model.Account;
import sn.iage.isi.microfinance.model.Operation;
import sn.iage.isi.microfinance.model.User;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

public class OperationService {

    private final OperationDAO operationDAO;

    public OperationService() {
        this.operationDAO = new OperationDAO();
    }

    /**
     * Effectuer un dépôt sur un compte.
     * Règles (§15) : montant > 0, compte existant, compte actif.
     * Débit/crédit + enregistrement de l'opération dans une seule transaction (§16).
     */
    public Operation deposit(Long accountId, BigDecimal montant, User user, String description) {

        if (accountId == null) {
            throw new IllegalArgumentException(
                    "Le compte est obligatoire."
            );
        }

        if (montant == null || montant.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException(
                    "Le montant doit être positif."
            );
        }

        if (user == null || user.getId() == null) {
            throw new IllegalArgumentException(
                    "L'agent effectuant l'opération est obligatoire."
            );
        }

        EntityManager em = JpaUtil.getEntityManager();

        try {
            em.getTransaction().begin();

            Account account = em.find(Account.class, accountId);

            if (account == null) {
                throw new IllegalArgumentException(
                        "Compte introuvable."
                );
            }

            if (!"ACTIF".equals(account.getStatut())) {
                throw new IllegalArgumentException(
                        "Le compte n'est pas actif."
                );
            }

            account.setSolde(account.getSolde().add(montant));

            Operation operation = new Operation();

            operation.setReference(generateReference(em));
            operation.setType("DEPOT");
            operation.setMontant(montant);
            operation.setDateOperation(LocalDateTime.now());
            operation.setDescription(description);
            operation.setAccount(account);
            operation.setUser(user);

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
     * Effectuer un retrait sur un compte.
     * Règles (§15) : montant > 0, compte existant, compte actif, solde suffisant.
     * Débit + enregistrement de l'opération dans une seule transaction (§16).
     */
    public Operation withdraw(Long accountId, BigDecimal montant, User user, String description) {

        if (accountId == null) {
            throw new IllegalArgumentException(
                    "Le compte est obligatoire."
            );
        }

        if (montant == null || montant.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException(
                    "Le montant doit être positif."
            );
        }

        if (user == null || user.getId() == null) {
            throw new IllegalArgumentException(
                    "L'agent effectuant l'opération est obligatoire."
            );
        }

        EntityManager em = JpaUtil.getEntityManager();

        try {
            em.getTransaction().begin();

            Account account = em.find(Account.class, accountId);

            if (account == null) {
                throw new IllegalArgumentException(
                        "Compte introuvable."
                );
            }

            if (!"ACTIF".equals(account.getStatut())) {
                throw new IllegalArgumentException(
                        "Le compte n'est pas actif."
                );
            }

            if (account.getSolde().compareTo(montant) < 0) {
                throw new IllegalArgumentException(
                        "Solde insuffisant."
                );
            }

            account.setSolde(account.getSolde().subtract(montant));

            Operation operation = new Operation();

            operation.setReference(generateReference(em));
            operation.setType("RETRAIT");
            operation.setMontant(montant);
            operation.setDateOperation(LocalDateTime.now());
            operation.setDescription(description);
            operation.setAccount(account);
            operation.setUser(user);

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
     * Effectuer un virement d'un compte source vers un compte destination.
     * Règles (§15) : comptes source/destination existants et différents,
     * comptes actifs, montant > 0, solde suffisant.
     * Débit du compte A + crédit du compte B + enregistrement des opérations
     * dans une seule transaction, avec rollback en cas d'erreur (§16).
     * Génère deux enregistrements Operation (un par compte impacté), car
     * l'entité Operation ne référence qu'un seul compte — nécessaire pour que
     * l'historique de chaque compte (§17) affiche correctement le virement.
     */
    public Operation[] transfer(
            Long sourceAccountId,
            Long destAccountId,
            BigDecimal montant,
            User user,
            String description
    ) {

        if (sourceAccountId == null || destAccountId == null) {
            throw new IllegalArgumentException(
                    "Les comptes source et destination sont obligatoires."
            );
        }

        if (sourceAccountId.equals(destAccountId)) {
            throw new IllegalArgumentException(
                    "Les comptes source et destination doivent être différents."
            );
        }

        if (montant == null || montant.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException(
                    "Le montant doit être positif."
            );
        }

        if (user == null || user.getId() == null) {
            throw new IllegalArgumentException(
                    "L'agent effectuant l'opération est obligatoire."
            );
        }

        EntityManager em = JpaUtil.getEntityManager();

        try {
            em.getTransaction().begin();

            Account source = em.find(Account.class, sourceAccountId);
            Account destination = em.find(Account.class, destAccountId);

            if (source == null || destination == null) {
                throw new IllegalArgumentException(
                        "Compte source ou destination introuvable."
                );
            }

            if (!"ACTIF".equals(source.getStatut()) || !"ACTIF".equals(destination.getStatut())) {
                throw new IllegalArgumentException(
                        "Les deux comptes doivent être actifs."
                );
            }

            if (source.getSolde().compareTo(montant) < 0) {
                throw new IllegalArgumentException(
                        "Solde insuffisant sur le compte source."
                );
            }

            source.setSolde(source.getSolde().subtract(montant));
            destination.setSolde(destination.getSolde().add(montant));

            Operation debitOperation = new Operation();

            debitOperation.setReference(generateReference(em));
            debitOperation.setType("VIREMENT_EMIS");
            debitOperation.setMontant(montant);
            debitOperation.setDateOperation(LocalDateTime.now());
            debitOperation.setDescription(
                    "Virement vers " + destination.getNumeroCompte()
                            + (description != null && !description.isBlank() ? " - " + description : "")
            );
            debitOperation.setAccount(source);
            debitOperation.setUser(user);

            em.persist(debitOperation);

            Operation creditOperation = new Operation();

            creditOperation.setReference(generateReference(em));
            creditOperation.setType("VIREMENT_RECU");
            creditOperation.setMontant(montant);
            creditOperation.setDateOperation(LocalDateTime.now());
            creditOperation.setDescription(
                    "Virement depuis " + source.getNumeroCompte()
                            + (description != null && !description.isBlank() ? " - " + description : "")
            );
            creditOperation.setAccount(destination);
            creditOperation.setUser(user);

            em.persist(creditOperation);

            em.getTransaction().commit();

            return new Operation[] { debitOperation, creditOperation };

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
     * Générer une référence unique pour une opération (ex. OP000001).
     * Exécuté dans la transaction en cours pour rester cohérent en cas de rollback.
     */
    private String generateReference(EntityManager em) {

        Long count = em.createQuery(
                "SELECT COUNT(o) FROM Operation o",
                Long.class
        ).getSingleResult();

        return String.format("OP%06d", count + 1);
    }

    /**
     * Rechercher une opération par son ID.
     */
    public Operation findById(Long id) {

        if (id == null) {
            throw new IllegalArgumentException(
                    "L'identifiant de l'opération est obligatoire."
            );
        }

        return operationDAO.findById(id);
    }

    /**
     * Rechercher une opération par sa référence.
     */
    public Operation findByReference(String reference) {

        if (reference == null || reference.isBlank()) {
            throw new IllegalArgumentException(
                    "La référence est obligatoire."
            );
        }

        return operationDAO.findByReference(reference);
    }

    /**
     * Récupérer les opérations d'un compte (historique, §17).
     */
    public List<Operation> findByAccountId(Long accountId) {

        if (accountId == null) {
            throw new IllegalArgumentException(
                    "L'identifiant du compte est obligatoire."
            );
        }

        return operationDAO.findByAccountId(accountId);
    }

    /**
     * Récupérer toutes les opérations.
     */
    public List<Operation> findAll() {
        return operationDAO.findAll();
    }
    /**
     * Récupérer une page d'opérations filtrées (§18-19).
     */
    public PageResult<Operation> listOperations(
            Long accountId,
            String type,
            LocalDate dateDebut,
            LocalDate dateFin,
            BigDecimal montantMin,
            BigDecimal montantMax,
            int page,
            int size
    ) {

        if (page < 0) {
            page = 0;
        }

        if (size <= 0) {
            size = 10;
        }

        List<Operation> content = operationDAO.search(
                accountId, type, dateDebut, dateFin, montantMin, montantMax, page, size
        );

        long total = operationDAO.countSearch(
                accountId, type, dateDebut, dateFin, montantMin, montantMax
        );

        return new PageResult<>(content, page, size, total);
    }

    /**
     * Récupérer toutes les opérations d'un compte sur une période (pour le relevé PDF, §20).
     */
    public List<Operation> findForStatement(Long accountId, LocalDate dateDebut, LocalDate dateFin) {

        if (accountId == null) {
            throw new IllegalArgumentException(
                    "Le compte est obligatoire."
            );
        }

        return operationDAO.findByAccountAndPeriod(accountId, dateDebut, dateFin);
    }

    /**
     * Récupérer toutes les opérations filtrées, sans pagination (export CSV, §21).
     */
    public List<Operation> searchAll(
            Long accountId,
            String type,
            LocalDate dateDebut,
            LocalDate dateFin,
            BigDecimal montantMin,
            BigDecimal montantMax
    ) {

        return operationDAO.searchAll(accountId, type, dateDebut, dateFin, montantMin, montantMax);
    }

    /**
     * Compter les opérations effectuées aujourd'hui (dashboard, §22).
     */
    public long countToday() {
        return operationDAO.countToday();
    }


}