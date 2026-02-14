package com.globo.scheduler.repository;

import com.globo.scheduler.domain.Scheduler;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface SchedulerRepository extends JpaRepository<Scheduler, UUID> {

    /**
     * Find all active jobs without lock (for listing/monitoring)
     */
    @Query("""
        SELECT s FROM Scheduler s
        WHERE s.active = true
    """)
    List<Scheduler> findAllActiveJobs();
}