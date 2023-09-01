CREATE TABLE api_db.account
(
    id              bigint                         NOT NULL,
    created_at      timestamp(6) without time zone NOT NULL,
    updated_at      timestamp(6) without time zone NOT NULL,
    optlock         bigint                         NOT NULL DEFAULT 0,
    about           character varying(2048),
    date_of_birth   timestamp(6) without time zone,
    email           character varying(255) UNIQUE,
    name            character varying(255),
    phone_number    character varying(255) UNIQUE,
    profile_picture character varying(2048),
    status          character varying(255)         NOT NULL,
    surname         character varying(255)
);


ALTER TABLE api_db.account
    OWNER TO postgres;