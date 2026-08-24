# MicroBank Manager

Application web de gestion d'une institution de microfinance — projet de fin de module
JEE, L3 IAGE, ISI Dakar (M. GAYE Abdoulaye).

Stack : Servlets (`@WebServlet`), JSP/JSTL, HttpSession, JPA/Hibernate, PostgreSQL,
Bootstrap 5. Aucune dépendance Spring (Spring Boot / Spring MVC interdits par le sujet).

## 1. Prérequis

- JDK 21
- Apache Maven (le projet embarque `mvnw.cmd` / `mvnw`, pas besoin d'installer Maven séparément)
- Apache Tomcat 10.1.x (Jakarta EE 10 — Tomcat 9 ou une version EE antérieure à Jakarta
  `jakarta.*` ne fonctionnera pas)
- PostgreSQL 14+ (testé avec PostgreSQL 18)

## 2. Création de la base de données

1. Créer une base PostgreSQL nommée `microbank` :
```sql
   CREATE DATABASE microbank;
```
2. Exécuter le script `database.sql` (à la racine du dépôt) pour créer les tables :
   Ce script crée uniquement le schéma (tables `clients`, `accounts`, `operations`,
   `users` + contraintes et clés étrangères) — aucune donnée n'est incluse, les
   utilisateurs de test sont créés automatiquement au démarrage (voir section 5).

## 3. Configuration de `persistence.xml`

Le fichier se trouve dans `src/main/resources/META-INF/persistence.xml`, unité de
persistance `microbankPU`. Adapter si besoin les propriétés de connexion à ton
environnement local :

```xml
<property name="jakarta.persistence.jdbc.url" value="jdbc:postgresql://localhost:5432/microbank"/>
<property name="jakarta.persistence.jdbc.user" value="postgres"/>
<property name="jakarta.persistence.jdbc.password" value="TON_MOT_DE_PASSE"/>
```

Par défaut, Hibernate est configuré en `hibernate.hbm2ddl.auto=validate` (ou équivalent) —
les tables doivent déjà exister via `database.sql` avant de lancer l'application.

## 4. Lancement de l'application

1. Compiler le projet :
2. Déployer le fichier `.war` généré (`target/microfinance-1.0-SNAPSHOT.war`) sur Tomcat
   10.1.x, ou lancer directement via la configuration Tomcat de l'IDE (IntelliJ IDEA →
   Run/Debug Configuration → Tomcat Server → déployer l'artéfact `:war exploded`).
3. Accéder à l'application : `http://localhost:8080/`

## 5. Compte de test

Au premier démarrage, `ApplicationStartupListener` (`@WebListener`, package `listener`)
exécute automatiquement `DataInitializer.initializeUsers()` via `contextInitialized()` et
crée deux utilisateurs si la table `users` est vide :

| Login | Mot de passe | Rôle |
|---|---|---|
| `admin` | `admin123` | ADMIN |
| `agent` | `agent123` | AGENT |

Aucune action manuelle n'est nécessaire — se connecter directement sur
`http://localhost:8080/` avec l'un de ces deux comptes.

> Le scan des annotations (`@WebListener`, `@WebServlet`, `@WebFilter`) nécessite
> `metadata-complete="false"` dans `web.xml` (déjà configuré dans ce projet).