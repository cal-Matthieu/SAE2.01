<p align="center">
  <img src="https://img.shields.io/badge/Java-ED8B00?style=for-the-badge&logo=openjdk&logoColor=white" alt="Java"/>
  <img src="https://img.shields.io/badge/PostgreSQL-316192?style=for-the-badge&logo=postgresql&logoColor=white" alt="PostgreSQL"/>
  <img src="https://img.shields.io/badge/Tomcat-F8DC75?style=for-the-badge&logo=apachetomcat&logoColor=black" alt="Tomcat"/>
  <img src="https://img.shields.io/badge/REST%20API-005571?style=for-the-badge&logo=swagger&logoColor=white" alt="REST API"/>
</p>

# ♻️ EcoDrop — API REST de Gestion de Déchets

> **Projet universitaire** — SAE 2.01 · BUT Informatique 2ᵉ année · Université de Lille
>
> API REST complète pour la gestion d'un réseau de points de collecte de déchets, avec système de scoring et leaderboard.

---

## 📋 Table des matières

- [Présentation du projet](#-présentation-du-projet)
- [Architecture technique](#-architecture-technique)
- [Modèle de données](#-modèle-de-données)
- [Endpoints de l'API](#-endpoints-de-lapi)
- [Installation & Déploiement](#-installation--déploiement)
- [Utilisation & Tests](#-utilisation--tests)
- [Compétences développées](#-compétences-développées)

---

## 🎯 Présentation du projet

**EcoDrop** est une API REST qui modélise un système de gestion de déchets écologique. Les utilisateurs peuvent enregistrer des dépôts de déchets dans des points de collecte, et gagner des points en fonction du type et du poids des déchets déposés.

### Fonctionnalités principales

| Fonctionnalité | Description |
|---|---|
| 🔐 **Authentification par token** | Système d'authentification Basic Base64 avec gestion des rôles (`USER` / `ADMIN`) |
| 🗑️ **Gestion des déchets** | CRUD complet sur le référentiel des types de déchets (Plastique, Verre, Carton…) |
| 📍 **Points de collecte** | Suivi en temps réel du taux de remplissage de chaque point, alertes de surcharge |
| 📦 **Dépôts** | Enregistrement des transactions de dépôt avec vérification de capacité |
| 🏆 **Leaderboard** | Classement des utilisateurs par score total (poids × points par kilo) |
| 👮 **Contrôle d'accès** | Endpoints réservés aux administrateurs (vidage de points, suppression de déchets) |

---

## 🏗️ Architecture technique

### Stack

| Technologie | Utilisation |
|---|---|
| **Java 17** | Langage principal |
| **Jakarta Servlet API** | Framework web (annotations `@WebServlet`) |
| **Apache Tomcat 10** | Serveur d'applications |
| **PostgreSQL** | Base de données relationnelle |
| **Jackson** | Sérialisation/désérialisation JSON |
| **Bruno** | Tests et documentation des endpoints API |

### Structure du projet

```
context_ecodrop/
├── login.html                              # Page de connexion (formulaire)
├── deposit.csv                             # Données d'import CSV
├── META-INF/
│   └── context.xml                         # Configuration Tomcat
├── WEB-INF/
│   └── src/
│       ├── controleurs/                    # 🎮 Couche Contrôleur (Servlets REST)
│       │   ├── BaseRestServlet.java        #   Classe de base (helpers JSON/erreurs)
│       │   ├── authent.java                #   Génération de token d'authentification
│       │   ├── VerifToken.java             #   Vérification & décodage des tokens
│       │   ├── DepositAPI.java             #   CRUD Dépôts
│       │   ├── DechetRestAPI.java          #   CRUD Déchets
│       │   ├── CollectionPointRestAPI.java  #   CRUD Points de collecte
│       │   └── UsersAPI.java               #   Gestion utilisateurs & leaderboard
│       ├── dao/                            # 💾 Couche d'accès aux données (DAO)
│       │   ├── DepositDAO.java
│       │   ├── DechetDAO.java
│       │   ├── CollectionPointDAO.java
│       │   └── UsersDAO.java
│       ├── dto/                            # 📦 Objets de transfert (DTO)
│       │   ├── Deposit.java
│       │   ├── Dechet.java
│       │   ├── CollectionPoint.java
│       │   ├── Users.java
│       │   ├── UserScoreDTO.java
│       │   └── StatusPointDTO.java
│       ├── datasource/                     # 🔌 Connexion JDBC
│       │   └── DS.java
│       └── importData/                     # 📥 Import CSV
│           └── importCSV.java
└── ressources/
    ├── config.prop.example                 # Template de configuration BDD
    ├── sql/                                # Scripts SQL (schéma + données de test)
    ├── bruno/                              # Collection Bruno (tests API)
    └── pdf/                                # Sujet de la SAE
```

### Diagramme d'architecture

```mermaid
graph TB
    Client["🌐 Client HTTP<br/>(Bruno / curl / frontend)"]

    subgraph Tomcat["☕ Apache Tomcat 10"]
        direction TB
        Auth["🔐 authent.java<br/>Génération token"]
        Token["🛡️ VerifToken.java<br/>Vérification rôle"]

        subgraph API["📡 Couche REST (Servlets)"]
            Deposit["DepositAPI"]
            Dechet["DechetRestAPI"]
            Points["CollectionPointRestAPI"]
            Users["UsersAPI"]
        end

        subgraph DAO["💾 Couche DAO"]
            DepositDAO["DepositDAO"]
            DechetDAO["DechetDAO"]
            PointDAO["CollectionPointDAO"]
            UsersDAO["UsersDAO"]
        end

        Base["BaseRestServlet<br/>Helpers JSON"]
        DS["DS.java<br/>Connexion JDBC"]
    end

    DB[("🐘 PostgreSQL")]

    Client -->|"HTTP Request"| Auth
    Client -->|"HTTP + Token"| API
    API --> Token
    API --> Base
    API --> DAO
    DAO --> DS
    DS -->|"JDBC"| DB
```

---

## 💾 Modèle de données

![Schéma relationnel de la base de données EcoDrop](rendu/schema.png)

### Tables

| Table | Description |
|---|---|
| `users` | Comptes utilisateurs (`login`, `password`, `role`) |
| `wastetype` | Types de déchets avec points par kilo |
| `collectionpoint` | Points de collecte physiques avec capacité max |
| `deposit` | Table de liaison — enregistre chaque dépôt effectué |

### Requêtes SQL complexes

<details>
<summary>🏆 Leaderboard — Calcul du score utilisateur</summary>

```sql
SELECT
    u.login,
    SUM(d.poids * w.pointsPerKilo) AS totalScore
FROM users u
JOIN deposit d ON u.id = d.userId
JOIN wastetype w ON d.wasteTypeId = w.id
GROUP BY u.id, u.login
ORDER BY totalScore DESC
LIMIT 10;
```
</details>

<details>
<summary>📊 État de remplissage d'un point de collecte</summary>

```sql
SELECT
    p.id, p.adresse, p.capaciteMax,
    COALESCE(SUM(d.poids), 0) AS poidsTotal
FROM collectionpoint p
LEFT JOIN deposit d ON p.id = d.pointId
WHERE p.id = ?
GROUP BY p.id, p.adresse, p.capaciteMax;
```
</details>

---

## 📡 Endpoints de l'API

> Le context path est `/context_ecodrop`. Tous les endpoints ci-dessous sont relatifs à cette base.

### 🔐 Authentification

| Méthode | Endpoint | Auth | Description |
|---|---|---|---|
| `GET` | `/auth/token?login=X&password=Y` | Non | Génère un token Base64 pour l'utilisateur |

### 🗑️ Déchets (`/dechets/*`)

| Méthode | Endpoint | Auth | Description |
|---|---|---|---|
| `GET` | `/dechets/` | Non | Liste tous les types de déchets |
| `GET` | `/dechets/{id}` | Non | Récupère un type de déchet par ID |
| `POST` | `/dechets/` | Utilisateur | Crée un nouveau type de déchet |
| `PUT` | `/dechets/{id}` | Utilisateur | Remplace un déchet existant |
| `DELETE` | `/dechets/{id}` | **Admin** | Supprime un type de déchet |

### 📍 Points de collecte (`/points/*`)

| Méthode | Endpoint | Auth | Description |
|---|---|---|---|
| `GET` | `/points/` | Non | Liste tous les points de collecte |
| `GET` | `/points/{id}` | Non | Détails d'un point spécifique |
| `GET` | `/points/{id}/status` | Non | Taux de remplissage (pourcentage, alerte plein) |
| `GET` | `/points/overloaded` | **Admin** | Liste les points surchargés (>80%) |
| `PUT` | `/points/{id}` | Utilisateur | Mise à jour complète |
| `PATCH` | `/points/{id}` | Utilisateur | Mise à jour partielle |
| `DELETE` | `/points/{id}/clear` | **Admin** | Vide un point de collecte |

### 📦 Dépôts (`/deposit/*`)

| Méthode | Endpoint | Auth | Description |
|---|---|---|---|
| `GET` | `/deposit/` | Non | Historique de tous les dépôts |
| `GET` | `/deposit/{id}` | Non | Détails d'un dépôt spécifique |
| `POST` | `/deposit/` | Utilisateur | Enregistre un nouveau dépôt (**poids > 0**) |
| `PUT` | `/deposit/{id}` | Non | Mise à jour complète |
| `PATCH` | `/deposit/{id}` | Utilisateur | Mise à jour partielle |

### 👤 Utilisateurs (`/users/*`)

| Méthode | Endpoint | Auth | Description |
|---|---|---|---|
| `GET` | `/users/` | Non | Liste tous les utilisateurs |
| `GET` | `/users/leaderboard` | Non | 🏆 Classement des meilleurs scores |
| `PUT` | `/users/{id}` | Non | Mise à jour complète |
| `PATCH` | `/users/{id}` | Utilisateur | Mise à jour partielle |

---

## 🚀 Installation & Déploiement

### Prérequis

- **Java 17+** (JDK)
- **Apache Tomcat 10+**
- **PostgreSQL 14+**
- Bibliothèques (dans le classpath Tomcat) :
  - `jackson-core`, `jackson-databind`, `jackson-annotations`
  - `postgresql-42.x.jar` (driver JDBC)

### 1. Cloner le projet

```bash
git clone https://github.com/cal-Matthieu/SAE2.01.git
cd SAE2.01
```

### 2. Configurer la base de données

```bash
# Créer la base de données
createdb ecodrop

# Initialiser le schéma et les données de test
psql -d ecodrop -f ressources/sql/test.sql
```

### 3. Configurer la connexion JDBC

```bash
# Copier le template de configuration
cp ressources/config.prop.example ressources/config.prop

# Éditer avec vos identifiants
nano ressources/config.prop
```

Renseignez l'URL, le login et le mot de passe de votre base PostgreSQL.

### 4. Compiler et déployer

```bash
# Depuis WEB-INF/classes :
export CLASSPATH=:../../../../lib/*
javac ../src/*/*.java -d .
```

Déployez le dossier du projet dans le répertoire `webapps/` de Tomcat sous le nom `context_ecodrop`, ou configurez un contexte dans Tomcat pointant vers ce répertoire.

### 5. Accéder à l'application

```
http://localhost:8080/context_ecodrop/login.html
```

---

## 🧪 Utilisation & Tests

### Avec curl

```bash
# Obtenir un token d'authentification
curl "http://localhost:8080/context_ecodrop/auth/token?login=ALEX&password=ALEX"

# Lister tous les déchets
curl http://localhost:8080/context_ecodrop/dechets/

# Créer un nouveau dépôt (avec token)
curl -i \
  -H "Content-Type: application/json" \
  -H "Authorization: Basic VOTRE_TOKEN" \
  -d '{"userid":2, "pointid":2, "wastetypeid":2, "poids":13}' \
  -X POST http://localhost:8080/context_ecodrop/deposit/

# Consulter le leaderboard
curl http://localhost:8080/context_ecodrop/users/leaderboard
```

### Avec Bruno

Une collection complète de tests est incluse dans `ressources/bruno/`. Elle couvre :

- ✅ Tous les cas de succès (GET, POST, PUT, PATCH, DELETE)
- ❌ Tous les cas d'erreur (ID inexistant, JSON invalide, token manquant…)
- 🎬 Des scénarios complets (authentification → dépôt → leaderboard)

Pour l'utiliser :
1. Installer [Bruno](https://www.usebruno.com/)
2. Ouvrir la collection `ressources/bruno/EcoDrop API/`
3. Configurer l'environnement `Local` avec votre `base_url` et vos tokens

---

## 🎓 Compétences développées

Ce projet m'a permis de mettre en pratique les compétences suivantes :

| Domaine | Compétences |
|---|---|
| **Développement API** | Conception et implémentation d'une API REST respectant les conventions HTTP (GET, POST, PUT, PATCH, DELETE) |
| **Architecture logicielle** | Mise en place du pattern **DAO** (Data Access Object) pour découpler la logique métier de l'accès aux données |
| **Base de données** | Modélisation relationnelle, requêtes SQL complexes (jointures, agrégations, sous-requêtes), utilisation de PostgreSQL |
| **Sécurité** | Authentification par token (Basic Auth Base64), contrôle d'accès basé sur les rôles (RBAC) |
| **Java EE** | Utilisation de Jakarta Servlet, annotations `@WebServlet`, gestion des requêtes/réponses HTTP |
| **Sérialisation** | Conversion objet ↔ JSON avec Jackson (`ObjectMapper`, `@JsonInclude`) |
| **Tests API** | Couverture exhaustive des endpoints avec Bruno (succès + erreurs) |
| **Gestion de projet** | Travail en équipe, versionnement Git, documentation technique |

---

<p align="center">
  <i>Projet réalisé dans le cadre de la SAE 2.01 — BUT Informatique · Université de Lille</i>
</p>
