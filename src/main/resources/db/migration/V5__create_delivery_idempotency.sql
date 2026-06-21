-- ─────────────────────────────────────────────────────────────────────────────
-- V5__create_delivery_idempotency.sql
--
-- Idempotency guard. One row per accepted publish() call.
--
-- Double-guard strategy:
--   1. OutboxService checks existsByIdempotencyKey() BEFORE inserting.
--      → Fast path: no exception, returns original eventId gracefully.
--   2. The UNIQUE constraint here is the last-resort safety net.
--      → If two threads race past the application check, the DB rejects
--        the second insert with a unique constraint violation.
--
-- Retention:
--   CleanupJob deletes rows older than the configured TTL (default 30 days).
--   The TTL must be longer than the maximum window in which a caller
--   would reasonably retry the same operation.
-- ─────────────────────────────────────────────────────────────────────────────

CREATE TABLE DELIVERY_IDEMPOTENCY (
    ID                  VARCHAR(100)    NOT NULL,
    IDEMPOTENCY_KEY     VARCHAR(255)    NOT NULL,
    EVENT_ID            VARCHAR(100)    NOT NULL,
    CREATED_AT          TIMESTAMP WITH TIME ZONE NOT NULL,

    CONSTRAINT PK_DELIVERY_IDEMPOTENCY      PRIMARY KEY (ID),
    CONSTRAINT UQ_IDEMPOTENCY_KEY           UNIQUE (IDEMPOTENCY_KEY)
);

-- Fast duplicate check (most frequent read on this table)
CREATE INDEX IDX_IDEMPOTENCY_KEY
    ON DELIVERY_IDEMPOTENCY (IDEMPOTENCY_KEY);

-- CleanupJob TTL scan
CREATE INDEX IDX_IDEMPOTENCY_CREATED_AT
    ON DELIVERY_IDEMPOTENCY (CREATED_AT ASC);
