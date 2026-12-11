package com.ictis.explorer.domain.gpt.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.ictis.explorer.domain.store.entity.Store;

public record GptRecommendationItem(
        String name,
        String address,
        String hours,
        String description,
        Double latitude,
        @JsonProperty("longtitude")
        Double longtitude
) {
    public static GptRecommendationItem from(Store store, String customDescription) {
        return new GptRecommendationItem(
                store.getName(),
                store.getAddress(),
                store.getHours(),
                customDescription != null ? customDescription : store.getDescription(),
                store.getLatitude(),
                store.getLongitude()
        );
    }
}
