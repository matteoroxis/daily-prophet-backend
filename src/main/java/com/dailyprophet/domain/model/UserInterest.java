package com.dailyprophet.domain.model;

import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;

@Entity
@Table(name = "user_interest", uniqueConstraints = {
    @UniqueConstraint(columnNames = {"user_id", "topic_name"})
})
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class UserInterest {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "user_id", nullable = false)
    private UserProfile user;

    @Column(name = "topic_name", nullable = false)
    private String topicName;

    @Column(nullable = false, precision = 6, scale = 3)
    @Builder.Default
    private BigDecimal weight = BigDecimal.ONE;
}
