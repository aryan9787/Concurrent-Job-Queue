package com.aryan.jobqueue.repository;

import com.aryan.jobqueue.entity.Job;
import com.aryan.jobqueue.entity.Worker;
import com.aryan.jobqueue.enums.JobStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public interface JobRepository extends JpaRepository<Job, Long> {

    List<Job> findByWorkerAndStatus(Worker deadWorker, JobStatus jobStatus);

    List<Job> findByStatus(JobStatus jobStatus);

    // NEW — atomic job claiming using row-level locking.
    // FOR UPDATE SKIP LOCKED ensures two workers can never claim the same job,
    // even if they call this at the exact same millisecond.
    @Query(value = """
        SELECT * FROM jobs
        WHERE status = :status
          AND run_after <= :now
        ORDER BY run_after ASC
        LIMIT 1
        FOR UPDATE SKIP LOCKED
        """, nativeQuery = true)
    Optional<Job> findAndLockNextJob(
            @Param("status") String status,
            @Param("now") LocalDateTime now
    );

    long countByStatus(JobStatus jobStatus);
}