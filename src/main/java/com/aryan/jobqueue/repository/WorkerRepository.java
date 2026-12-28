package com.aryan.jobqueue.repository;

import com.aryan.jobqueue.entity.Worker;
import com.aryan.jobqueue.enums.WorkerStatus;
import jakarta.transaction.Transactional;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface WorkerRepository extends JpaRepository<Worker, Long> {

    List<Worker> findByLastHeartbeatBefore(LocalDateTime localDateTime);

    long countByStatus(WorkerStatus status);

    // In WorkerRepository — just fetch the IDs, no subquery LIMIT needed
    @Query("SELECT w.id FROM Worker w WHERE w.status = :status ORDER BY w.id ASC")
    List<Long> findIdsByStatus(@Param("status") WorkerStatus status, Pageable pageable);

    @Modifying(clearAutomatically = true)
    @Query("UPDATE Worker w SET w.status = :newStatus WHERE w.id IN :ids")
    int updateStatusByIds(@Param("ids") List<Long> ids, @Param("newStatus") WorkerStatus newStatus);
}