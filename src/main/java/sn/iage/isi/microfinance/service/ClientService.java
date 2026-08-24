package sn.iage.isi.microfinance.service;

import sn.iage.isi.microfinance.dao.ClientDAO;
import sn.iage.isi.microfinance.dto.PageResult;
import sn.iage.isi.microfinance.model.Client;

import java.time.LocalDate;
import java.util.List;
import java.util.regex.Pattern;

public class ClientService {

    private final ClientDAO clientDAO;

    private static final Pattern EMAIL_PATTERN =
            Pattern.compile("^[\\w.+-]+@[\\w-]+\\.[a-zA-Z]{2,}$");

    public ClientService() {
        this.clientDAO = new ClientDAO();
    }

    /**
     * Créer un nouveau client.
     */
    public Client createClient(
            String nom,
            String prenom,
            LocalDate dateNaissance,
            String telephone,
            String email,
            String adresse,
            String numeroPiece
    ) {

        if (nom == null || nom.isBlank()) {
            throw new IllegalArgumentException(
                    "Le nom est obligatoire."
            );
        }

        if (prenom == null || prenom.isBlank()) {
            throw new IllegalArgumentException(
                    "Le prénom est obligatoire."
            );
        }

        if (telephone == null || telephone.isBlank()) {
            throw new IllegalArgumentException(
                    "Le téléphone est obligatoire."
            );
        }

        if (email != null && !email.isBlank()
                && !EMAIL_PATTERN.matcher(email).matches()) {
            throw new IllegalArgumentException(
                    "L'email n'est pas valide."
            );
        }

        // Le téléphone doit être unique.
        Client existingByTelephone = clientDAO.findByTelephone(telephone);

        if (existingByTelephone != null) {
            throw new IllegalArgumentException(
                    "Un client avec ce numéro de téléphone existe déjà."
            );
        }

        // L'email doit être unique, s'il est renseigné.
        if (email != null && !email.isBlank()) {

            Client existingByEmail = clientDAO.findByEmail(email);

            if (existingByEmail != null) {
                throw new IllegalArgumentException(
                        "Un client avec cet email existe déjà."
                );
            }
        }

        Client client = new Client();

        client.setNom(nom);
        client.setPrenom(prenom);
        client.setDateNaissance(dateNaissance);
        client.setTelephone(telephone);
        client.setEmail(email);
        client.setAdresse(adresse);
        client.setNumeroPiece(numeroPiece);
        client.setDateCreation(LocalDate.now());
        client.setStatut("ACTIF");

        return clientDAO.save(client);
    }

    /**
     * Rechercher un client par son ID.
     */
    public Client findById(Long id) {

        if (id == null) {
            throw new IllegalArgumentException(
                    "L'identifiant du client est obligatoire."
            );
        }

        return clientDAO.findById(id);
    }

    /**
     * Récupérer tous les clients.
     */
    public List<Client> findAll() {
        return clientDAO.findAll();
    }

    /**
     * Modifier un client existant.
     */
    public Client updateClient(
            Long id,
            String nom,
            String prenom,
            LocalDate dateNaissance,
            String telephone,
            String email,
            String adresse,
            String numeroPiece
    ) {

        Client client = findById(id);

        if (client == null) {
            throw new IllegalArgumentException(
                    "Client introuvable."
            );
        }

        if (nom == null || nom.isBlank()) {
            throw new IllegalArgumentException(
                    "Le nom est obligatoire."
            );
        }

        if (prenom == null || prenom.isBlank()) {
            throw new IllegalArgumentException(
                    "Le prénom est obligatoire."
            );
        }

        if (telephone == null || telephone.isBlank()) {
            throw new IllegalArgumentException(
                    "Le téléphone est obligatoire."
            );
        }

        if (email != null && !email.isBlank()
                && !EMAIL_PATTERN.matcher(email).matches()) {
            throw new IllegalArgumentException(
                    "L'email n'est pas valide."
            );
        }

        // Vérifier l'unicité du téléphone (hors le client courant).
        Client existingByTelephone = clientDAO.findByTelephone(telephone);

        if (existingByTelephone != null
                && !existingByTelephone.getId().equals(id)) {
            throw new IllegalArgumentException(
                    "Un autre client utilise déjà ce numéro de téléphone."
            );
        }

        // Vérifier l'unicité de l'email (hors le client courant).
        if (email != null && !email.isBlank()) {

            Client existingByEmail = clientDAO.findByEmail(email);

            if (existingByEmail != null
                    && !existingByEmail.getId().equals(id)) {
                throw new IllegalArgumentException(
                        "Un autre client utilise déjà cet email."
                );
            }
        }

        client.setNom(nom);
        client.setPrenom(prenom);
        client.setDateNaissance(dateNaissance);
        client.setTelephone(telephone);
        client.setEmail(email);
        client.setAdresse(adresse);
        client.setNumeroPiece(numeroPiece);

        return clientDAO.update(client);
    }

    /**
     * Supprimer un client.
     * Règle ajoutée (non explicitement écrite dans le sujet, mais nécessaire
     * pour préserver l'intégrité des comptes) : un client possédant des
     * comptes ne peut pas être supprimé.
     */
    public void deleteClient(Long id) {

        Client client = findByIdWithAccounts(id);

        if (client == null) {
            throw new IllegalArgumentException(
                    "Client introuvable."
            );
        }

        if (client.getAccounts() != null && !client.getAccounts().isEmpty()) {
            throw new IllegalArgumentException(
                    "Impossible de supprimer un client possédant des comptes."
            );
        }

        clientDAO.delete(id);
    }
    /**
     * Récupérer une page de clients, avec recherche optionnelle (§9-10).
     */
    public PageResult<Client> listClients(String keyword, int page, int size) {

        if (page < 0) {
            page = 0;
        }

        if (size <= 0) {
            size = 10;
        }

        List<Client> content;
        long total;

        if (keyword != null && !keyword.isBlank()) {
            content = clientDAO.search(keyword.trim(), page, size);
            total = clientDAO.countSearch(keyword.trim());
        } else {
            content = clientDAO.findAllPaginated(page, size);
            total = clientDAO.count();
        }

        return new PageResult<>(content, page, size, total);
    }

    /**
     * Récupérer un client avec ses comptes chargés (pour la page détail).
     */
    public Client findByIdWithAccounts(Long id) {

        if (id == null) {
            throw new IllegalArgumentException(
                    "L'identifiant du client est obligatoire."
            );
        }

        return clientDAO.findByIdWithAccounts(id);
    }

    /**
     * Compter le nombre total de clients (dashboard, §22).
     */
    public long countClients() {
        return clientDAO.count();
    }


}