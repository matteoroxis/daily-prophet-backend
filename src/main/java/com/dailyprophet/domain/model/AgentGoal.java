package com.dailyprophet.domain.model;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import java.time.LocalDateTime;
import java.util.Map;

@Entity
@Table(name = "agent_goal")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AgentGoal {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "user_id", nullable = false)
    private UserProfile user;

    @Column(name = "goal_type", nullable = false)
    @Builder.Default
    private String goalType = "MORNING_DIGEST";

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(name = "goal_payload", nullable = false, columnDefinition = "jsonb")
    @Builder.Default
    private Map<String, Object> goalPayload = Map.of();

    @Column(name = "created_at", nullable = false, updatable = false)
    @Builder.Default
    private LocalDateTime createdAt = LocalDateTime.now();
}
