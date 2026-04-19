# Projet ECODROP - Documentation Technique

---
## SOMMAIRE
1. [Schéma de la Base de Données](#1-schéma-de-la-base-de-données)
2. [Requêtes SQL Complexes](#2-requêtes-sql-complexes)
3. [Documentation de l'API](#3-documentation-de-lapi)

----
## 1. Schéma de la Base de Données
La base de données suit un modèle relationnel permettant de lier les utilisateurs aux points de collecte via des dépôts de déchets spécifiques.

### Diagramme Relationnel
![schema relationnel](schema.png)

### Description des Tables
#### Table `users`
| Colonne | Type | Description |
| :--- | :--- | :--- |
| **id** (PK) | SERIAL | Identifiant unique de l'utilisateur. |
| **login** | TEXT | Identifiant de connexion (Unique). |
| **password** | TEXT | Mot de passe (haché). |
| **role** | TEXT | Rôle de l'utilisateur (`USER`, `ADMIN`). Par défaut : `USER`. |

#### Table `wastetype`
| Colonne | Type | Description |
| :--- | :--- | :--- |
| **id** (PK) | SERIAL | Identifiant unique du type de déchet. |
| **nom** | TEXT | Nom (ex: Plastique, Verre, Carton). |
| **pointsperkilo**| INT | Nombre de points attribués par kilogramme. |

#### Table `collectionpoint`
| Colonne | Type | Description |
| :--- | :--- | :--- |
| **id** (PK) | SERIAL | Identifiant unique du point de collecte. |
| **adresse** | TEXT | Adresse physique du point. |
| **capacitemax** | INT | Capacité totale de stockage en kg. |

#### Table `deposit`
| Colonne | Type | Description |
| :--- | :--- | :--- |
| **id** (PK) | SERIAL | Identifiant unique du dépôt. |
| **userid** (FK) | INT | Référence à l'utilisateur (`users.id`). |
| **pointid** (FK) | INT | Référence au point de collecte (`collectionpoint.id`). |
| **wastetypeid** (FK)| INT | Référence au type de déchet (`wastetype.id`). |
| **poids** | INT | Poids déposé en kg. |
| **datedepot** | DATE | Date de l'enregistrement (Par défaut : `CURRENT_DATE`). |
| **collecte** | BOOLEAN| État du dépôt (vrai si ramassé par un admin). |
---

## 2. Requêtes SQL Complexes

Voici les requêtes principales utilisées dans la logique métier de l'application.

### A. Leaderboard des utilisateurs (Calcul de score)
**Objectif :** Calculer le score total de chaque utilisateur en multipliant le poids déposé par les points du type de déchet correspondant.
```sql
SELECT 
    u.login, 
    SUM(d.poids * w.pointsperkilo) AS totalScore
FROM users u
JOIN deposit d ON u.id = d.userid
JOIN wastetype w ON d.wastetypeid = w.id
GROUP BY u.id, u.login
ORDER BY totalScore DESC
LIMIT 10;
```

### B. État de remplissage d'un point de collecte
**Objectif :** Obtenir la capacité maximale et le poids total actuellement stocké dans un point donné.

```sql
SELECT 
    p.id, 
    p.adresse, 
    p.capacitemax,
    COALESCE(SUM(d.poids), 0) AS poidsTotal
FROM collectionpoint p
LEFT JOIN deposit d ON p.id = d.pointid
WHERE p.id = ?
GROUP BY p.id, p.adresse, p.capacitemax;
```

### C. Détails étendus d'un dépôt
**Objectif :** Récupérer les informations d'un dépôt en incluant les noms (déchet et adresse) plutôt que de simples IDs.

```sql
SELECT 
    d.id, d.poids, d.datedepot, d.collecte,
    w.nom AS waste_name, 
    p.adresse AS point_address
FROM deposit d
JOIN wastetype w ON d.wastetypeid = w.id
JOIN collectionpoint p ON d.pointid = p.id 
WHERE d.id = ?;
```

---
## DOCUMENTATION API


## 🗑Gestion des Déchets (`/dechets/*`)

Gère le référentiel des types de déchets (Plastique, Verre, etc.) et les points associés.

| Méthode | Endpoint | Auth | Description |
| :--- | :--- | :--- | :--- |
| `GET` | `/dechets/` | Non | Récupère la liste de tous les types de déchets. |
| `GET` | `/dechets/{id}` | Non | Récupère un déchet spécifique par son ID. |
| `POST` | `/dechets/` | Utilisateur | Crée un nouveau type de déchet (**nom obligatoire**). |
| `PUT` | `/dechets/{id}` | Utilisateur | Met à jour entièrement un déchet existant. |
| `DELETE` | `/dechets/{id}` | **Admin** | Supprime un type de déchet de la base. |

---

## Points de Collecte (`/points/*`)

Gère les emplacements physiques de collecte et leur état de remplissage.

| Méthode | Endpoint | Auth | Description |
| :--- | :--- | :--- | :--- |
| `GET` | `/points/` | Non | Liste tous les points de collecte. |
| `GET` | `/points/overloaded` | **Admin** | Liste les points ayant dépassé leur capacité maximale. |
| `GET` | `/points/{id}` | Non | Détails d'un point de collecte spécifique. |
| `GET` | `/points/{id}/status` | Non | Récupère l'état de remplissage (poids total actuel). |
| `PUT` | `/points/{id}` | Utilisateur | Mise à jour complète (Adresse et Capacité). |
| `PATCH` | `/points/{id}` | Utilisateur | Mise à jour partielle (Adresse ou Capacité uniquement). |
| `DELETE` | `/points/{id}/clear` | **Admin** | Vide/Supprime les données d'un point de collecte. |

---

## Utilisateurs & Classement (`/users/*`)

Gère les comptes utilisateurs et les statistiques globales.

| Méthode | Endpoint | Auth | Description |
| :--- | :--- | :--- | :--- |
| `GET` | `/users/` | Non | Liste tous les utilisateurs enregistrés. |
| `GET` | `/users/leaderboard` | Non | Récupère le classement des meilleurs scores (points cumulés). |
| `PUT` | `/users/{id}` | Non | Mise à jour complète d'un compte utilisateur. |
| `PATCH` | `/users/{id}` | Utilisateur | Mise à jour partielle (`login`, `password`, `role`). |

---

## Gestion des Dépôts (`/deposit/*`)

Enregistre les transactions de dépôts effectuées par les utilisateurs.

| Méthode | Endpoint | Auth | Description |
| :--- | :--- | :--- | :--- |
| `GET` | `/deposit/` | Non | Liste l'historique de tous les dépôts. |
| `GET` | `/deposit/{id}` | Non | Détails complets d'un dépôt (poids, date, utilisateur). |
| `POST` | `/deposit/` | Utilisateur | Enregistre un nouveau dépôt (**poids > 0 requis**). |
| `PUT` | `/deposit/{id}` | Non | Mise à jour complète d'une fiche dépôt. |
| `PATCH` | `/deposit/{id}` | Utilisateur | Mise à jour partielle (ex: changer le statut `collecte`). |
















