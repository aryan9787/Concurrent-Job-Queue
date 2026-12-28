-- ==========================================================
-- Version : V2
-- Description : Creates the workers table.
--
-- This table stores all workers responsible for
-- executing jobs from the jobs table.
--
-- A worker periodically sends heartbeats so the
-- scheduler knows whether it is alive.
-- ==========================================================

CREATE TABLE workers (

    -- Unique identifier of every worker.
    -- Generated automatically by PostgreSQL.
                         id BIGSERIAL PRIMARY KEY,

    -- Unique worker name.
    -- Example:
    -- email-worker-1
    -- image-worker-1
    -- pdf-worker-1
                         hostname VARCHAR(100) NOT NULL,

    -- Current lifecycle state of the worker.
    --
    -- ACTIVE
    -- DRAINING
    -- DEAD
                         status VARCHAR(20) NOT NULL,

    -- Last heartbeat received from this worker.
    -- Scheduler checks this timestamp to detect
    -- crashed or unresponsive workers.
                         last_heartbeat TIMESTAMP NOT NULL,

    -- Timestamp when worker was registered.
                         created_at TIMESTAMP NOT NULL,

    -- Timestamp of latest modification.
                         updated_at TIMESTAMP NOT NULL

);