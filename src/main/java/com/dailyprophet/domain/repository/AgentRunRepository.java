package com.dailyprophet.domain.repository;

import com.dailyprophet.domain.model.AgentRun;
import com.dailyprophet.domain.model.RunState;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface AgentRunRepository extends JpaRepository<AgentRun, Long> {

    List<AgentRun> findByGoalIdOrderByStartedAtDesc(Long goalId);

    Page<AgentRun> findByGoal_User_IdOrderByStartedAtDesc(Long userId, Pageable pageable);

    List<AgentRun> findByStateIn(List<RunState> states);

    /**
     * Carica la run con JOIN FETCH su goal → user → interests.
     * Garantisce che le associazioni lazy siano inizializzate in memoria
     * anche dopo la chiusura della sessione (detached-but-initialized).
     */
    @Query("SELECT r FROM AgentRun r " +
           "JOIN FETCH r.goal g " +
           "JOIN FETCH g.user u " +
           "LEFT JOIN FETCH u.interests " +
           "WHERE r.id = :id")
    Optional<AgentRun> findByIdWithContext(@Param("id") Long id);
}
