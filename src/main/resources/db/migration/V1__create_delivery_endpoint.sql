-- ─────────────────────────────────────────────────────────────────────────────
-- V1__create_delivery_endpoint.sql
--
-- Registered delivery destinations.
-- Each endpoint belongs to one customer and targets one delivery channel.
--
-- Why first?
--   DELIVERY_EVENT references ENDPOINT_ID.
--   The endpoint table must exist before the event table is created.
-- ─────────────────────────────────────────────────────────────────────────────

CREATE TABLE DELIVERY_ENDPOINT (
    ID                  VARCHAR(100)    NOT NULL,
    CUSTOMER_ID         VARCHAR(100)    NOT NULL,
    NAME                VARCHAR(255)    NOT NULL,
    CHANNEL_TYPE        VARCHAR(50)     NOT NULL,   -- enum: WEBHOOK, EMAIL, SMS, PUSH_NOTIFICATION, INTERNAL
    TARGET_ADDRESS      VARCHAR(2000)   NOT NULL,   -- URL, email, phone, FCM token, etc.
    SECRET              VARCHAR(500),               -- HMAC signing key; encrypted at rest in production
    SIGNATURE_ALGORITHM VARCHAR(50),                -- enum: HMAC_SHA256, HMAC_SHA512
    ENABLED             BOOLEAN         NOT NULL    DEFAULT TRUE,
    CREATED_AT          TIMESTAMP WITH TIME ZONE NOT NULL,
    UPDATED_AT          TIMESTAMP WITH TIME ZONE NOT NULL,

    CONSTRAINT PK_DELIVERY_ENDPOINT PRIMARY KEY (ID)
);

-- Look up a single active endpoint by ID (Dispatcher hot path)
CREATE INDEX IDX_ENDPOINT_ID_ENABLED
    ON DELIVERY_ENDPOINT (ID, ENABLED);

-- List all endpoints for a customer (admin API)
CREATE INDEX IDX_ENDPOINT_CUSTOMER_ID
    ON DELIVERY_ENDPOINT (CUSTOMER_ID);
