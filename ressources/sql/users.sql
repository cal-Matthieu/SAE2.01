drop table if exists users;

create table users(
    id SERIAL,
    login text,
    password text,
    role text,

    CONSTRAINT pk_user primary key (id)
);