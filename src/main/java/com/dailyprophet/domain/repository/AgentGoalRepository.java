package com.dailyprophet.domain.repository;

import com.dailyprophet.domain.model.AgentGoal;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface AgentGoalRepository extends JpaRepository<AgentGoal, Long> {
}
