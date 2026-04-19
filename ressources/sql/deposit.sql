DROP TABLE if exists deposit;

CREATE table deposit(
    id SERIAL,
    userId INT NOT NULL,
    pointId INT NOT NULL,
    wasteTypeId INT NOT NULL,
    poids INT NOT NULL,
    datedepot DATE NOT NULL DEFAULT CURRENT_DATE,
    collecte BOOLEAN NOT NULL DEFAULT FALSE,

    CONSTRAINT pk_id primary key (id),
    CONSTRAINT fk_user foreign key (userId) references users(id) ON DELETE CASCADE,
    CONSTRAINT fk_collectionPoint foreign key (pointId) references collectionpoint(id),
    CONSTRAINT fk_wasteType foreign key (wasteTypeId) references wastetype(id)
);