package com.ictis.explorer.domain.user.dto;

import java.util.List;

public record UserRankingResponse(
        List<UserRankingItem> users
) {
    public record UserRankingItem(
            String nickname,
            long amountOfFirst,
            long amountOfReview
    ) {
    }
}
