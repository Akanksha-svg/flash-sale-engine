CREATE TABLE product_drops (
    id              UUID PRIMARY KEY,
    sku             VARCHAR(64)  NOT NULL UNIQUE,
    name            VARCHAR(255) NOT NULL,
    price_cents     BIGINT       NOT NULL CHECK (price_cents > 0),
    available_stock INT          NOT NULL CHECK (available_stock >= 0),
    created_at      TIMESTAMPTZ  NOT NULL DEFAULT NOW()
);

CREATE TABLE orders (
    id              UUID PRIMARY KEY,
    drop_id         UUID        NOT NULL REFERENCES product_drops(id),
    customer_email  VARCHAR(255) NOT NULL,
    quantity        INT         NOT NULL CHECK (quantity > 0),
    total_cents     BIGINT      NOT NULL CHECK (total_cents > 0),
    status          VARCHAR(32) NOT NULL,
    idempotency_key VARCHAR(128) NOT NULL UNIQUE,
    created_at      TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

-- Seed one limited-edition drop for immediate testing
INSERT INTO product_drops (id, sku, name, price_cents, available_stock)
VALUES ('11111111-1111-1111-1111-111111111111', 'SNEAKER-LTD-01', 'Chrono Runner 01', 18000, 10);
