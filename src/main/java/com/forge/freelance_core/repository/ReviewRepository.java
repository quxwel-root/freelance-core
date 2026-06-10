package com.forge.freelance_core.repository;

import com.forge.freelance_core.model.Review;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ReviewRepository extends JpaRepository<Review, Long> {
    @Query("SELECT COALESCE(AVG(r.rating), 0.0) FROM Review r WHERE r.reviewed.id = :userId")
    Double getAverageRatingByUserId(@Param("userId") Long userId);

    long countByReviewedId(Long reviewed);
}
