-- les drops

DROP TABLE IF EXISTS deposit;
DROP TABLE IF EXISTS users;
DROP TABLE IF EXISTS collectionPoint;
DROP TABLE IF EXISTS wastetype;

--------------------------------------------------------------------
-- créer les tables

--Table des utilisateurs
CREATE TABLE users (
    id SERIAL PRIMARY KEY,
    login TEXT NOT NULL UNIQUE,
    password TEXT NOT NULL,
    role TEXT DEFAULT 'USER'
);

--Table des points de collecte
CREATE TABLE collectionPoint (
    id SERIAL PRIMARY KEY,
    adresse TEXT NOT NULL,
    capaciteMax INT NOT NULL
);

--Table des types de déchets
CREATE TABLE wastetype (
    id SERIAL PRIMARY KEY,
    nom TEXT NOT NULL,
    pointsPerKilo INT NOT NULL
);

--Table des dépôts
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

--------------------------------------

