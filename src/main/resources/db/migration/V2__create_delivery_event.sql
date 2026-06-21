-- ─────────────────────────────────────────────────────────────────────────────
-- V2__create_delivery_event.sql
--
-- The outbox table. Every event published by the business layer lands here first.
-- This is the source of truth for the entire delivery pipeline.
--
-- Key design notes:
--
-- VERSION (optimistic locking):
--   When two Dispatcher nodes both try to claim the same PENDING event,
--   the first UPDATE wins and increments VERSION. The second UPDATE sees
--   a different VERSION and affects 0 rows, so it skips that event.
--   This prevents double-delivery without any distributed locks.
--
-- IDEMPOTENCY_KEY (unique constraint):
--   The database unique constraint is the final safety net.
--   The application-level check in OutboxService is the fast path.
--   Both together ensure no duplicate events are ever created.
--
-- METADATA (TEXT):
--   Stored as a JSON string. Avoids a dependency on JSONB in environments
--   that don't support it (e.g. MySQL, older PostgreSQL).
-- ─────────────────────────────────────────────────────────────────────────────

CREATE TABLE DELIVERY_EVENT (
    ID                  VARCHAR(100)    NOT NULL,
    ENDPOINT_ID         VARCHAR(100)    NOT NULL,
    EVENT_TYPE          VARCHAR(255)    NOT NULL,
    PAYLOAD             TEXT            NOT NULL,
    CHANNEL_TYPE        VARCHAR(50)     NOT NULL,   -- enum: WEBHOOK, EMAIL, SMS, PUSH_NOTIFICATION, INTERNAL
    STATUS              VARCHAR(50)     NOT NULL,   -- enum: PENDING, IN_PROGRESS, SUCCESS, FAILED, DEAD, REPLAYING
    RETRY_STATUS        VARCHAR(50)     NOT NULL    DEFAULT 'NONE',  -- enum: NONE, SCHEDULED, RETRYING, RECOVERED, EXHAUSTED
    IDEMPOTENCY_KEY     VARCHAR(255)    NOT NULL,
    ATTEMPT_NUMBER      INT             NOT NULL    DEFAULT 0,
    NEXT_RETRY_AT       TIMESTAMP WITH TIME ZONE,
    METADATA            TEXT,
    VERSION             BIGINT          NOT NULL    DEFAULT 0,
    CREATED_AT          TIMESTAMP WITH TIME ZONE NOT NULL,
    UPDATED_AT          TIMESTAMP WITH TIME ZONE NOT NULL,

    CONSTRAINT PK_DELIVERY_EVENT            PRIMARY KEY (ID),
    CONSTRAINT UQ_DELIVERY_EVENT_IDEM_KEY   UNIQUE      (IDEMPOTENCY_KEY),
    CONSTRAINT FK_DELIVERY_EVENT_ENDPOINT   FOREIGN KEY (ENDPOINT_ID)
        REFERENCES DELIVERY_ENDPOINT (ID)
);

-- Dispatcher poll: fetch PENDING events in FIFO order (hot path)
CREATE INDEX IDX_EVENT_STATUS_CREATED
    ON DELIVERY_EVENT (STATUS, CREATED_AT ASC)
    WHERE STATUS = 'PENDING';

-- Retry scanner: find FAILED events whose next attempt time has arrived
CREATE INDEX IDX_EVENT_RETRY
    ON DELIVERY_EVENT (STATUS, RETRY_STATUS, NEXT_RETRY_AT)
    WHERE STATUS = 'FAILED' AND RETRY_STATUS = 'SCHEDULED';

-- Admin / audit: look up all events for a given endpoint
CREATE INDEX IDX_EVENT_ENDPOINT_ID
    ON DELIVERY_EVENT (ENDPOINT_ID, CREATED_AT DESC);

-- Idempotency check (already covered by UQ but explicit index aids lookups)
CREATE INDEX IDX_EVENT_IDEMPOTENCY_KEY
    ON DELIVERY_EVENT (IDEMPOTENCY_KEY);
