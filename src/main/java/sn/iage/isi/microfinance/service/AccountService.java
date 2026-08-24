package sn.iage.isi.microfinance.service;

import sn.iage.isi.microfinance.dao.AccountDAO;
import sn.iage.isi.microfinance.model.Account;
import sn.iage.isi.microfinance.model.Client;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

public class AccountService {

    private final AccountDAO accountDAO;

    public AccountService() {
        this.accountDAO = new AccountDAO();
    }

    /**
     * Ouvrir un nouveau compte pour un client.
     */
    public Account createAccount(
            Client client,
            String numeroCompte,
            String type
    ) {

        if (client == null || client.getId() == null) {
            throw new IllegalArgumentException(
                    "Le client est obligatoire."
            );
        }

        if (numeroCompte == null || numeroCompte.isBlank()) {
            throw new IllegalArgumentException(
                    "Le numéro de compte est obligatoire."
            );
        }

        if (type == null || type.isBlank()) {
            throw new IllegalArgumentException(
                    "Le type de compte est obligatoire."
            );
        }

        if (!type.equals("COURANT") && !type.equals("EPARGNE")) {
            throw new IllegalArgumentException(
                    "Le type de compte doit être COURANT ou EPARGNE."
            );
        }

        // Le numéro de compte doit être unique.
        Account existingAccount =
                accountDAO.findByNumeroCompte(numeroCompte);

        if (existingAccount != null) {
            throw new IllegalArgumentException(
                    "Ce numéro de compte existe déjà."
            );
        }

        Account account = new Account();

        account.setNumeroCompte(numeroCompte);
        account.setType(type);
        account.setSolde(BigDecimal.ZERO);
        account.setDateOuverture(LocalDate.now());
        account.setStatut("ACTIF");
        account.setClient(client);

        return accountDAO.save(account);
    }

    /**
     * Rechercher un compte par son ID.
     */
    public Account findById(Long id) {

        if (id == null) {
            throw new IllegalArgumentException(
                    "L'identifiant du compte est obligatoire."
            );
        }

        return accountDAO.findById(id);
    }

    /**
     * Rechercher un compte par son numéro.
     */
    public Account findByNumeroCompte(String numeroCompte) {

        if (numeroCompte == null || numeroCompte.isBlank()) {
            throw new IllegalArgumentException(
                    "Le numéro de compte est obligatoire."
            );
        }

        return accountDAO.findByNumeroCompte(numeroCompte);
    }

    /**
     * Récupérer les comptes d'un client.
     */
    public List<Account> findByClientId(Long clientId) {

        if (clientId == null) {
            throw new IllegalArgumentException(
                    "L'identifiant du client est obligatoire."
            );
        }

        return accountDAO.findByClientId(clientId);
    }

    /**
     * Récupérer tous les comptes.
     */
    public List<Account> findAll() {
        return accountDAO.findAll();
    }

    /**
     * Modifier un compte.
     */
    public Account update(Account account) {

        if (account == null || account.getId() == null) {
            throw new IllegalArgumentException(
                    "Le compte est obligatoire."
            );
        }

        if (account.getNumeroCompte() == null
                || account.getNumeroCompte().isBlank()) {
            throw new IllegalArgumentException(
                    "Le numéro de compte est obligatoire."
            );
        }

        if (account.getType() == null
                || account.getType().isBlank()) {
            throw new IllegalArgumentException(
                    "Le type de compte est obligatoire."
            );
        }

        if (!account.getType().equals("COURANT")
                && !account.getType().equals("EPARGNE")) {
            throw new IllegalArgumentException(
                    "Le type de compte doit être COURANT ou EPARGNE."
            );
        }

        if (account.getClient() == null
                || account.getClient().getId() == null) {
            throw new IllegalArgumentException(
                    "Le client est obligatoire."
            );
        }

        // Vérifier que le numéro n'est pas déjà utilisé
        // par un autre compte.
        Account existingAccount =
                accountDAO.findByNumeroCompte(
                        account.getNumeroCompte()
                );

        if (existingAccount != null
                && !existingAccount.getId().equals(account.getId())) {

            throw new IllegalArgumentException(
                    "Ce numéro de compte existe déjà."
            );
        }

        return accountDAO.update(account);
    }
    /**
     * Bloquer un compte.
     */
    public Account blockAccount(Long id) {

        Account account = findById(id);

        if (account == null) {
            throw new IllegalArgumentException(
                    "Compte introuvable."
            );
        }

        account.setStatut("BLOQUE");

        return accountDAO.update(account);
    }

    /**
     * Réactiver un compte.
     */
    public Account activateAccount(Long id) {

        Account account = findById(id);

        if (account == null) {
            throw new IllegalArgumentException(
                    "Compte introuvable."
            );
        }

        account.setStatut("ACTIF");

        return accountDAO.update(account);
    }

    /**
     * Clôturer un compte.
     */
    public Account closeAccount(Long id) {

        Account account = findById(id);

        if (account == null) {
            throw new IllegalArgumentException(
                    "Compte introuvable."
            );
        }

        if (account.getSolde().compareTo(BigDecimal.ZERO) != 0) {
            throw new IllegalArgumentException(
                    "Impossible de clôturer un compte dont le solde n'est pas nul."
            );
        }

        account.setStatut("CLOTURE");

        return accountDAO.update(account);
    }

    /**
     * Supprimer un compte.
     */
    public void deleteAccount(Long id) {

        Account account = findById(id);

        if (account == null) {
            throw new IllegalArgumentException(
                    "Compte introuvable."
            );
        }

        if (account.getSolde().compareTo(BigDecimal.ZERO) != 0) {
            throw new IllegalArgumentException(
                    "Impossible de supprimer un compte dont le solde n'est pas nul."
            );
        }

        accountDAO.delete(id);
    }

    /**
     * Compter le nombre total de comptes (dashboard, §22).
     */
    public long countAccounts() {
        return accountDAO.count();
    }

    /**
     * Calculer la somme des soldes de tous les comptes (dashboard, §22).
     */
    public BigDecimal sumSoldes() {
        return accountDAO.sumSoldes();
    }
}