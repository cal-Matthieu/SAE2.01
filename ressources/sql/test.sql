-- ==========================================================
-- 1. SUPPRESSION DES TABLES (Ordre inverse des dépendances)
-- ==========================================================
DROP TABLE IF EXISTS deposit;
DROP TABLE IF EXISTS users;
DROP TABLE IF EXISTS collectionPoint;
DROP TABLE IF EXISTS wastetype;

-- ==========================================================
-- 2. CRÉATION DES TABLES
-- ==========================================================

-- Table des utilisateurs
CREATE TABLE users (
    id SERIAL PRIMARY KEY,
    login TEXT NOT NULL UNIQUE,
    password TEXT NOT NULL,
    role TEXT DEFAULT 'USER'
);

-- Table des points de collecte
CREATE TABLE collectionPoint (
    id SERIAL PRIMARY KEY,
    adresse TEXT NOT NULL,
    capaciteMax INT NOT NULL
);

-- Table des types de déchets
CREATE TABLE wastetype (
    id SERIAL PRIMARY KEY,
    nom TEXT NOT NULL,
    pointsPerKilo INT NOT NULL
);

-- Table des dépôts (Table de liaison avec clés étrangères)
CREATE TABLE deposit (
    id SERIAL PRIMARY KEY,
    userId INT NOT NULL,
    pointId INT NOT NULL,
    wasteTypeId INT NOT NULL,
    poids INT NOT NULL,
    datedepot DATE NOT NULL DEFAULT CURRENT_DATE,
    collecte BOOLEAN NOT NULL DEFAULT FALSE,

    CONSTRAINT fk_user FOREIGN KEY (userId) REFERENCES users(id) ON DELETE CASCADE,
    CONSTRAINT fk_collectionPoint FOREIGN KEY (pointId) REFERENCES collectionPoint(id),
    CONSTRAINT fk_wasteType FOREIGN KEY (wasteTypeId) REFERENCES wastetype(id)
);

-- ==========================================================
-- 3. INSERTION DES DONNÉES DE TEST
-- ==========================================================

-- Utilisateurs
INSERT INTO users (login, password, role) VALUES
('admin_jean', 'hash123', 'admin'),
('user_alice', 'hashABC', 'user'),
('user_bob', 'hashXYZ', 'user'),
('ALEX', 'ALEX', 'admin');

-- Points de collecte
INSERT INTO collectionPoint (adresse, capaciteMax) VALUES
('12 Rue de la Paix, Paris', 200),
('5 Avenue des Fleurs, Lyon', 50),
('88 Boulevard Haussmann, Paris', 500);

-- Types de déchets
INSERT INTO wastetype (nom, pointsPerKilo) VALUES
('Plastique', 10),
('Verre', 5),
('Carton', 8),
('Métal', 15);

-- Dépôts (Exemples de transactions)
-- Note : On utilise les IDs 1, 2, 3 générés automatiquement au-dessus
INSERT INTO deposit (userId, pointId, wasteTypeId, poids) VALUES
(2, 1, 1, 5),  -- Alice dépose 5kg de Plastique à Paris
(2, 1, 2, 10), -- Alice dépose 10kg de Verre à Paris
(3, 2, 3, 2);  -- Bob dépose 2kg de Carton à Lyon

-- ==========================================================
-- 4. REQUÊTE DE VÉRIFICATION (Optionnel)
-- ==========================================================
SELECT
    u.login AS "Utilisateur",
    w.nom AS "Déchet",
    d.poids AS "KG",
    (d.poids * w.pointsPerKilo) AS "Points Gagnés",
    cp.adresse AS "Lieu"
FROM deposit d
JOIN users u ON d.userId = u.id
JOIN wastetype w ON d.wasteTypeId = w.id
JOIN collectionPoint cp ON d.pointId = cp.id;