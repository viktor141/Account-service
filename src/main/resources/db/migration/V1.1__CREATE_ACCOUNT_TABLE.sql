CREATE TABLE account
(
    id              BIGINT NOT NULL,
    created_at      TIMESTAMP WITHOUT TIME ZONE,
    updated_at      TIMESTAMP WITHOUT TIME ZONE,
    phone_number    VARCHAR(20),
    name            VARCHAR(100),
    surname         VARCHAR(100),
    status          VARCHAR(50),
    email           VARCHAR(254),
    about           VARCHAR(255),
    profile_picture VARCHAR(500),
    date_of_birth   TIMESTAMP WITHOUT TIME ZONE,
    CONSTRAINT pk_account PRIMARY KEY (id)
);