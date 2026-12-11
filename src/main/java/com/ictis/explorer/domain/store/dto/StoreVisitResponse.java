package com.ictis.explorer.domain.store.dto;

import java.time.LocalDateTime;

public record StoreVisitResponse(
        Long storeId,
        String storeName,
        boolean firstVisitor,
        Long firstUserId,
        long totalStamps,
        LocalDateTime visitedAt
) {
}
