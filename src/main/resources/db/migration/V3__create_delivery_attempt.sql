-- ─────────────────────────────────────────────────────────────────────────────
-- V3__create_delivery_attempt.sql
--
-- Immutable audit log. One row per delivery attempt, written once, never updated.
-- Gives operators a full history of every HTTP call made for every event.
--
-- Why a separate table from DELIVERY_EVENT?
--   DELIVERY_EVENT is updated on each attempt (status, attemptCount, nextRetryAt).
--   Storing attempt history in the same row would require an array column or JSON,
--   making queries harder. A separate append-only table is simpler and queryable.
-- ─────────────────────────────────────────────────────────────────────────────

CREATE TABLE DELIVERY_ATTEMPT (
    ID              VARCHAR(100)    NOT NULL,
    EVENT_ID        VARCHAR(100)    NOT NULL,
    ENDPOINT_ID     VARCHAR(100)    NOT NULL,
    ATTEMPT_NUMBER  INT             NOT NULL,
    STATUS          VARCHAR(50)     NOT NULL,   -- enum: SUCCESS, FAILED
    HTTP_STATUS     INT,                        -- null for non-HTTP channels
    ERROR_MESSAGE   VARCHAR(2000),
    DURATION_MS     BIGINT,
    CREATED_AT      TIMESTAMP WITH TIME ZONE NOT NULL,

    CONSTRAINT PK_DELIVERY_ATTEMPT PRIMARY KEY (ID),
    CONSTRAINT FK_ATTEMPT_EVENT FOREIGN KEY (EVENT_ID)
        REFERENCES DELIVERY_EVENT (ID)
);

-- AuditService: full history for one event in attempt order (most common read)
CREATE INDEX IDX_ATTEMPT_EVENT_ID
    ON DELIVERY_ATTEMPT (EVENT_ID, ATTEMPT_NUMBER ASC);

-- AuditService: history for one endpoint (diagnostic tooling)
CREATE INDEX IDX_ATTEMPT_ENDPOINT_ID
    ON DELIVERY_ATTEMPT (ENDPOINT_ID, CREATED_AT ASC);
