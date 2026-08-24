# MicroBank Manager — Documentation technique

Projet de fin de module JEE — L3 IAGE, ISI Dakar

## 1. Architecture MVC

Architecture en couches classique, sans framework (Spring interdit par le sujet) :

```
Servlet (controller) → Service (règles métier) → DAO (accès JPA) → PostgreSQL
```

- **Servlets** (`@WebServlet`) : reçoivent les requêtes HTTP, appellent les Services,
  forwardent vers les JSP (jamais de logique métier dans le controller).
- **JSP** (sous `WEB-INF/views/`, donc inaccessibles directement par URL) : affichage
  uniquement, via JSTL (`c:forEach`, `c:if`) et EL (`${...}`).
- **Services** : validations métier, règles (comptes actifs, soldes suffisants, unicité...).
- **DAO** : une classe par entité, chaque méthode ouvre/ferme son propre `EntityManager`.
- **HttpSession** stocke l'utilisateur connecté (`session.setAttribute("user", user)`) ;
  `AuthFilter` (`@WebFilter("/*")`) protège toutes les pages sauf `/login` et les assets.

Exception : les opérations bancaires (dépôt, retrait, virement) ne passent pas par les
DAO pour leur écriture — `OperationService` ouvre directement un `EntityManager` pour
garantir qu'une seule transaction couvre lecture des comptes + modification des soldes +
enregistrement de l'opération, avec rollback en cas d'erreur (voir §4).

## 2. Modèle de données

Quatre entités JPA :

- **Client** : id, nom, prenom, dateNaissance, telephone, email, adresse, numeroPiece,
  dateCreation, statut — `1..*` vers `Account`.
- **Account** : id, numeroCompte (unique), type (COURANT/EPARGNE), solde, dateOuverture,
  statut (ACTIF/BLOQUE/CLOTURE) — `*..1` vers `Client`, `1..*` vers `Operation`.
- **Operation** : id, reference (unique), type (DEPOT/RETRAIT/VIREMENT_EMIS/VIREMENT_RECU),
  montant, dateOperation, description — `*..1` vers `Account`, `*..1` vers `User`.
- **User** : id, nom, prenom, login (unique), motDePasse (hashé SHA-256), role
  (AGENT/ADMIN), actif.

Un virement génère deux lignes `Operation` (une par compte impacté), car l'entité ne
référence qu'un seul compte à la fois.

## 3. Fonctionnalités principales

- Authentification (mot de passe hashé) + session + protection des pages par filtre
- Gestion des clients : CRUD, recherche (nom/prénom/téléphone/pièce), pagination
- Gestion des comptes : ouverture (avec dépôt initial optionnel), blocage, activation,
  clôture, suppression
- Dépôt, retrait, virement — transactionnels, avec rollback
- Historique des opérations : filtres (type, période, montant) + pagination
- Génération de relevé de compte en PDF (OpenPDF), export CSV des opérations filtrées
- Tableau de bord : nb clients, nb comptes, solde total, opérations du jour
- Gestion des utilisateurs (réservée ADMIN) : création, modification, activation/désactivation

## 4. Difficultés rencontrées

- **`LazyInitializationException`** : plusieurs relations JPA sont en `FetchType.LAZY`
  (comportement par défaut sur les `@ManyToOne`/`@OneToMany`). Comme chaque DAO ferme son
  `EntityManager` après l'appel, toute lecture d'une relation lazy depuis une JSP (après
  la fermeture) fait planter l'application. Résolu en ajoutant des requêtes JPQL avec
  `JOIN FETCH` sur les méthodes concernées (`findById`, `findAll`, etc.) plutôt qu'en
  chargeant la relation à la volée.
- **Atomicité du virement** : chaque méthode DAO gérant son propre `EntityManager`/
  transaction, il était impossible de garantir qu'un débit + crédit + double
  enregistrement d'opération se fassent dans une seule transaction avec rollback. Résolu
  en faisant en sorte que `OperationService` gère lui-même l'`EntityManager` pour ces
  trois opérations, en contournant les DAO pour l'écriture.
- **Pagination en JPA** : le sujet imposant `setFirstResult`/`setMaxResults` (interdiction
  de paginer en mémoire Java), chaque recherche paginée nécessite deux requêtes distinctes
  (une pour le contenu de la page, une pour le total), gérées via un DTO générique
  `PageResult<T>`.
