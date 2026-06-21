-- ─────────────────────────────────────────────────────────────────────────────
-- V4__create_delivery_dlq.sql
--
-- Dead Letter Queue. Receives events that exhausted all retry attempts.
--
-- Each row is a snapshot of the original event at the time it died,
-- plus the final error that killed it.
--
-- REPLAYED_AT:
--   Null means the event is still dead and waiting for operator action.
--   Non-null means an operator triggered a replay. The original event in
--   DELIVERY_EVENT was moved back to PENDING at that time.
--   The DLQ record is NEVER deleted — it is a permanent audit record.
-- ─────────────────────────────────────────────────────────────────────────────

CREATE TABLE DELIVERY_DLQ (
    ID                  VARCHAR(100)    NOT NULL,
    ORIGINAL_EVENT_ID   VARCHAR(100)    NOT NULL,
    ENDPOINT_ID         VARCHAR(100)    NOT NULL,
    EVENT_TYPE          VARCHAR(255)    NOT NULL,
    PAYLOAD             TEXT            NOT NULL,
    CHANNEL_TYPE        VARCHAR(50)     NOT NULL,
    TOTAL_ATTEMPTS      INT             NOT NULL,
    ERROR_MESSAGE       VARCHAR(2000),
    HTTP_STATUS         INT,
    DEAD_AT             TIMESTAMP WITH TIME ZONE NOT NULL,
    REPLAYED_AT         TIMESTAMP WITH TIME ZONE,

    CONSTRAINT PK_DELIVERY_DLQ              PRIMARY KEY (ID),
    CONSTRAINT UQ_DLQ_ORIGINAL_EVENT_ID     UNIQUE (ORIGINAL_EVENT_ID),
    CONSTRAINT FK_DLQ_EVENT FOREIGN KEY (ORIGINAL_EVENT_ID)
        REFERENCES DELIVERY_EVENT (ID)
);

-- ReplayService: find all unresolved DLQ entries
CREATE INDEX IDX_DLQ_REPLAYED_AT
    ON DELIVERY_DLQ (REPLAYED_AT)
    WHERE REPLAYED_AT IS NULL;

-- Admin: all DLQ entries for a given endpoint
CREATE INDEX IDX_DLQ_ENDPOINT_ID
    ON DELIVERY_DLQ (ENDPOINT_ID, DEAD_AT DESC);
