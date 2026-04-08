package com.dailyprophet.domain.repository;

import com.dailyprophet.domain.model.PlanStep;
import com.dailyprophet.domain.model.StepStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface PlanStepRepository extends JpaRepository<PlanStep, Long> {

    List<PlanStep> findByRunIdOrderByStepOrderAsc(Long runId);

    List<PlanStep> findByRunIdAndStatus(Long runId, StepStatus status);
}
