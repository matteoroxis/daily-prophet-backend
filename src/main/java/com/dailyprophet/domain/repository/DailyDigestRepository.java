package com.dailyprophet.domain.repository;

import com.dailyprophet.domain.model.DailyDigest;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.Optional;

@Repository
public interface DailyDigestRepository extends JpaRepository<DailyDigest, Long> {

    Optional<DailyDigest> findByUserIdAndDigestDate(Long userId, LocalDate digestDate);

    Page<DailyDigest> findByUserIdOrderByDigestDateDesc(Long userId, Pageable pageable);
}
