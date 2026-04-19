drop table if exists collectionPoint;

Create table collectionPoint(
    id Serial primary key,
    adresse text,
    capaciteMax int
    );


Insert into collectionPoint(adresse, capaciteMax) values ('adresse1',200);
Insert into collectionPoint(adresse, capaciteMax) values ('adresse2',50);
Insert into collectionPoint(adresse, capaciteMax) values ('adresse3',500);

