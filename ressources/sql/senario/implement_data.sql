--Utilisateurs
INSERT INTO users (login, password, role) VALUES
('Alex', 'Alex', 'admin'),
('Matthieu', 'Matthieu', 'user');

-- Points de collecte
INSERT INTO collectionPoint (adresse, capaciteMax) VALUES
('Bethune', 300),
('Lille', 500),
('Paris', 1000);

-- Types de déchets
INSERT INTO wastetype (nom, pointsPerKilo) VALUES
('plastique', 5),
('ferraille', 10),
('débrits', 2);

INSERT INTO deposit (userId, pointId, wasteTypeId, poids) VALUES
(1,1,1,10),-- alex dépose 10kg de plastique au point de bethune
(2,1,2,260); -- Matthieu dépose 260kg de feraille au point de bethune

INSERT INTO deposit (userId, pointId, wasteTypeId, poids, datedepot, collecte) VALUES
(2,3,2,200,'2026-01-01',true); -- Matthieu dépose 200 kg de feraille au point de Paris le 1er janvier 2026