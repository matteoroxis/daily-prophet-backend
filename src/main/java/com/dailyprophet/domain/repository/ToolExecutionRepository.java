package com.dailyprophet.domain.repository;

import com.dailyprophet.domain.model.ToolExecution;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ToolExecutionRepository extends JpaRepository<ToolExecution, Long> {

    List<ToolExecution> findByRunIdOrderByStartedAtAsc(Long runId);
}
