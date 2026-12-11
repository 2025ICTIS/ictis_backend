package com.ictis.explorer.domain.review.dto;

import com.ictis.explorer.domain.review.entity.Review;

import java.time.LocalDateTime;

public record ReviewBoardItem(
        Long id,
        LocalDateTime postedTime,
        String content
) {
    public static ReviewBoardItem from(Review review) {
        return new ReviewBoardItem(
                review.getId(),
                review.getPostedTime(),
                review.getContent()
        );
    }
}
