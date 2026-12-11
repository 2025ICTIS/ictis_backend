package com.ictis.explorer.domain.review.repository;

import com.ictis.explorer.domain.review.entity.Review;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;

public interface ReviewRepository extends JpaRepository<Review, Long> {

    List<Review> findByUserIdOrderByPostedTimeDesc(Long userId);

    long countByUserId(Long userId);

    @Query("SELECT r.user.id, COUNT(r) FROM Review r GROUP BY r.user.id")
    List<Object[]> countReviewsByUserId();
}
