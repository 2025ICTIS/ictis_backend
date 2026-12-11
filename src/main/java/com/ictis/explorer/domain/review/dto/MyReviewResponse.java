package com.ictis.explorer.domain.review.dto;

import java.util.List;

public record MyReviewResponse(
        List<ReviewBoardItem> board
) {
}
