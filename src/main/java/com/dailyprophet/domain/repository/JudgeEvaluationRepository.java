package com.dailyprophet.domain.repository;

import com.dailyprophet.domain.model.JudgeEvaluation;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface JudgeEvaluationRepository extends JpaRepository<JudgeEvaluation, Long> {

    List<JudgeEvaluation> findByRunIdOrderByIterationNoAsc(Long runId);
}
