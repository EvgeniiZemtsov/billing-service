CREATE TABLE subscribers (
    id          BIGSERIAL    PRIMARY KEY,
    full_name   VARCHAR(255) NOT NULL,
    phone       VARCHAR(20)  NOT NULL UNIQUE,
    created_at  TIMESTAMPTZ  NOT NULL DEFAULT now()
);

CREATE TABLE accounts (
    id              BIGSERIAL PRIMARY KEY,
    subscriber_id   BIGINT         NOT NULL UNIQUE REFERENCES subscribers (id) ON DELETE RESTRICT,
    balance         NUMERIC(19, 2) NOT NULL DEFAULT 0.00 CHECK (balance >= 0),
    currency        VARCHAR(3)     NOT NULL DEFAULT 'RUB',
    updated_at      TIMESTAMPTZ    NOT NULL DEFAULT now()
);