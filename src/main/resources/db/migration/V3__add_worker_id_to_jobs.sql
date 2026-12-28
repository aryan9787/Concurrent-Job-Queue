ALTER TABLE jobs
    ADD COLUMN worker_id BIGINT;

ALTER TABLE jobs
    ADD CONSTRAINT fk_worker
        FOREIGN KEY(worker_id)
            REFERENCES workers(id);