-- ─────────────────────────────────────────────────────────────────────────────
-- V6__create_delivery_replay_task.sql
--
-- Replay task queue. One row per event submitted via the replay API.
--
-- EXECUTED_AT = NULL  → task is pending, ReplayScannerJob will pick it up.
-- EXECUTED_AT = value → task completed, the event was re-queued for delivery.
--
-- These rows are never deleted. They form a complete audit trail of every
-- operator-triggered replay.
-- ─────────────────────────────────────────────────────────────────────────────

CREATE TABLE DELIVERY_REPLAY_TASK (
    ID              VARCHAR(100)    NOT NULL,
    EVENT_ID        VARCHAR(100)    NOT NULL,
    REASON          VARCHAR(500),
    REQUESTED_AT    TIMESTAMP WITH TIME ZONE NOT NULL,
    EXECUTED_AT     TIMESTAMP WITH TIME ZONE,

    CONSTRAINT PK_DELIVERY_REPLAY_TASK PRIMARY KEY (ID),
    CONSTRAINT FK_REPLAY_TASK_EVENT FOREIGN KEY (EVENT_ID)
        REFERENCES DELIVERY_EVENT (ID)
);

-- ReplayScannerJob: poll for pending tasks (EXECUTED_AT IS NULL)
CREATE INDEX IDX_REPLAY_TASK_PENDING
    ON DELIVERY_REPLAY_TASK (EXECUTED_AT, REQUESTED_AT ASC)
    WHERE EXECUTED_AT IS NULL;

-- Admin: full replay history for a given event
CREATE INDEX IDX_REPLAY_TASK_EVENT_ID
    ON DELIVERY_REPLAY_TASK (EVENT_ID, REQUESTED_AT DESC);
