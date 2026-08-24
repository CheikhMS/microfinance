package sn.iage.isi.microfinance.service;

import sn.iage.isi.microfinance.dao.UserDAO;
import sn.iage.isi.microfinance.model.User;
import sn.iage.isi.microfinance.utils.PasswordUtil;

import java.util.List;

public class UserService {

    private final UserDAO userDAO;

    public UserService() {
        this.userDAO = new UserDAO();
    }

    /**
     * Authentifier un utilisateur à partir de son login et mot de passe en clair.
     * Compare le hash SHA-256 du mot de passe saisi avec celui stocké en base.
     */
    public User authenticate(String login, String password) {

        if (login == null || login.isBlank()) {
            throw new IllegalArgumentException("Le login est obligatoire.");
        }

        if (password == null || password.isBlank()) {
            throw new IllegalArgumentException("Le mot de passe est obligatoire.");
        }

        User user = userDAO.findByLogin(login);

        if (user == null) {
            throw new IllegalArgumentException("Login ou mot de passe incorrect.");
        }

        if (!user.isActif()) {
            throw new IllegalArgumentException("Ce compte est désactivé.");
        }

        String hashedInput = PasswordUtil.hashPassword(password);

        if (!hashedInput.equals(user.getMotDePasse())) {
            throw new IllegalArgumentException("Login ou mot de passe incorrect.");
        }

        return user;
    }

    /**
     * Créer un nouvel utilisateur (réservé ADMIN, §3).
     */
    public User createUser(String nom, String prenom, String login, String password, String role) {

        if (nom == null || nom.isBlank()) {
            throw new IllegalArgumentException("Le nom est obligatoire.");
        }

        if (prenom == null || prenom.isBlank()) {
            throw new IllegalArgumentException("Le prénom est obligatoire.");
        }

        if (login == null || login.isBlank()) {
            throw new IllegalArgumentException("Le login est obligatoire.");
        }

        if (password == null || password.isBlank()) {
            throw new IllegalArgumentException("Le mot de passe est obligatoire.");
        }

        if (role == null || (!role.equals("AGENT") && !role.equals("ADMIN"))) {
            throw new IllegalArgumentException("Le rôle doit être AGENT ou ADMIN.");
        }

        if (userDAO.findByLogin(login) != null) {
            throw new IllegalArgumentException("Ce login est déjà utilisé.");
        }

        User user = User.builder()
                .nom(nom)
                .prenom(prenom)
                .login(login)
                .motDePasse(PasswordUtil.hashPassword(password))
                .role(role)
                .actif(true)
                .build();

        return userDAO.save(user);
    }

    /**
     * Rechercher un utilisateur par son ID.
     */
    public User findById(Long id) {

        if (id == null) {
            throw new IllegalArgumentException("L'identifiant est obligatoire.");
        }

        return userDAO.findById(id);
    }

    /**
     * Récupérer tous les utilisateurs.
     */
    public List<User> findAll() {
        return userDAO.findAll();
    }

    /**
     * Modifier un utilisateur. Le mot de passe n'est changé que si un nouveau est fourni.
     */
    public User updateUser(Long id, String nom, String prenom, String login, String password, String role) {

        User user = findById(id);

        if (user == null) {
            throw new IllegalArgumentException("Utilisateur introuvable.");
        }

        if (nom == null || nom.isBlank()) {
            throw new IllegalArgumentException("Le nom est obligatoire.");
        }

        if (prenom == null || prenom.isBlank()) {
            throw new IllegalArgumentException("Le prénom est obligatoire.");
        }

        if (login == null || login.isBlank()) {
            throw new IllegalArgumentException("Le login est obligatoire.");
        }

        if (role == null || (!role.equals("AGENT") && !role.equals("ADMIN"))) {
            throw new IllegalArgumentException("Le rôle doit être AGENT ou ADMIN.");
        }

        User existing = userDAO.findByLogin(login);

        if (existing != null && !existing.getId().equals(id)) {
            throw new IllegalArgumentException("Ce login est déjà utilisé par un autre utilisateur.");
        }

        user.setNom(nom);
        user.setPrenom(prenom);
        user.setLogin(login);
        user.setRole(role);

        if (password != null && !password.isBlank()) {
            user.setMotDePasse(PasswordUtil.hashPassword(password));
        }

        return userDAO.update(user);
    }

    /**
     * Activer un utilisateur (§3).
     */
    public User activateUser(Long id) {

        User user = findById(id);

        if (user == null) {
            throw new IllegalArgumentException("Utilisateur introuvable.");
        }

        user.setActif(true);

        return userDAO.update(user);
    }

    /**
     * Désactiver un utilisateur (§3).
     */
    public User deactivateUser(Long id) {

        User user = findById(id);

        if (user == null) {
            throw new IllegalArgumentException("Utilisateur introuvable.");
        }

        user.setActif(false);

        return userDAO.update(user);
    }
}