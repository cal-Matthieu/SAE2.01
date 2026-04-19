drop table if exists wastetype;

Create table wastetype(
    id Serial primary key, 
    nom text, 
    pointsPerKilo int
    );


Insert into wastetype(nom, pointsPerKilo) values ('nom1',5);
Insert into wastetype(nom, pointsPerKilo) values ('nom2',5);