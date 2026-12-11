package com.ictis.explorer.domain.store.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.ictis.explorer.domain.review.dto.ReviewBoardItem;
import com.ictis.explorer.domain.store.entity.Store;
import com.ictis.explorer.domain.store.entity.StoreFavorite;

import java.util.List;

public record StoreListResponse(
        List<StoreItem> storeList
) {
    public record StoreItem(
            Long id,
            String name,
            String address,
            String hours,
            String description,
            Double latitude,
            @JsonProperty("longtitude")
            Double longtitude,
            Long firstUserId,
            List<ReviewBoardItem> board,
            List<FavoriteItem> favorite
    ) {
        public static StoreItem from(Store store) {
            List<ReviewBoardItem> boardItems = store.getReviews().stream()
                    .map(ReviewBoardItem::from)
                    .toList();
            List<FavoriteItem> favoriteItems = store.getFavorites().stream()
                    .map(FavoriteItem::from)
                    .toList();
            return new StoreItem(
                    store.getId(),
                    store.getName(),
                    store.getAddress(),
                    store.getHours(),
                    store.getDescription(),
                    store.getLatitude(),
                    store.getLongitude(),
                    store.getFirstUserId(),
                    boardItems,
                    favoriteItems
            );
        }
    }

    public record FavoriteItem(
            Long id,
            Long userId
    ) {
        public static FavoriteItem from(StoreFavorite favorite) {
            return new FavoriteItem(favorite.getId(), favorite.getUser().getId());
        }
    }
}
