-- ==========================================================
-- Version : V1
-- Description : Creates the jobs table for the Job Queue System.
--
-- This table stores every job submitted by the client.
-- A worker will fetch jobs from this table, execute them,
-- update their status, and retry them if required.
-- ==========================================================

CREATE TABLE jobs (

    -- Unique identifier of every job.
    -- BIGSERIAL automatically generates values like 1,2,3...
                      id BIGSERIAL PRIMARY KEY,

    -- Type of work to execute.
    -- Examples:
    -- EMAIL
    -- IMAGE
    -- DOCUMENT
    -- PDF
    -- Worker uses this field to decide which handler should process the job.
                      type VARCHAR(50) NOT NULL,

    -- Stores the actual data required to execute the job.
    -- We store JSON as TEXT because every job type can have
    -- different input parameters.
    --
    -- Example:
    -- {
    --   "to":"abc@gmail.com",
    --   "subject":"Welcome",
    --   "body":"Hello"
    -- }
                      payload TEXT NOT NULL,

    -- Current state of the job.
    --
    -- PENDING   -> Waiting for execution
    -- RUNNING   -> Currently executing
    -- COMPLETED -> Successfully executed
    -- FAILED    -> Execution failed but retry is possible
    -- DEAD      -> Retry limit exceeded
                      status VARCHAR(20) NOT NULL,

    -- Number of times this job has already been attempted.
    -- Incremented after every failed execution.
                      attempts INTEGER NOT NULL,

    -- Maximum retries allowed.
    -- Once attempts >= max_attempts,
    -- the worker will stop retrying the job.
                      max_attempts INTEGER NOT NULL,

    -- Job should execute only when:
    --
    -- Current Time >= run_after
    --
    -- Used for delayed execution.
    -- In our project, we'll also use this column
    -- to determine which eligible job should execute next.
                      run_after TIMESTAMP,

    -- Stores the lease expiry of the worker currently
    -- processing this job.
    --
    -- If a worker crashes and this time expires,
    -- another worker can safely claim the same job.
                      lease_expires_at TIMESTAMP,

    -- Timestamp when the job was inserted.
    -- Useful for auditing and debugging.
                      created_at TIMESTAMP NOT NULL,

    -- Timestamp of the latest modification.
    -- Updated whenever job status changes.
                      updated_at TIMESTAMP NOT NULL

);