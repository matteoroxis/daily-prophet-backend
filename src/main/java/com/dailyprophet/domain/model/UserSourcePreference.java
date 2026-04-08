package com.dailyprophet.domain.model;

import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;

@Entity
@Table(name = "user_source_preference", uniqueConstraints = {
    @UniqueConstraint(columnNames = {"user_id", "source_id"})
})
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class UserSourcePreference {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "user_id", nullable = false)
    private UserProfile user;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "source_id", nullable = false)
    private FeedSource source;

    @Column(nullable = false, precision = 6, scale = 3)
    @Builder.Default
    private BigDecimal weight = BigDecimal.ONE;

    @Column(nullable = false)
    @Builder.Default
    private Boolean excluded = false;
}
